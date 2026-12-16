package dev.draftlink;

import java.io.*;
import java.net.*;
import java.security.*;
import java.security.cert.*;
import javax.net.ssl.*;
import org.json.JSONObject;

final class Bridge {
    private final URL endpoint;
    private String token;
    private final String fingerprint;
    private final SSLSocketFactory sockets;

    Bridge(String code) throws Exception {
        String[] parts = code.trim().split("\\s+");
        if (parts.length != 3 || !parts[0].matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}")
                || !InetAddress.getByName(parts[0]).isSiteLocalAddress()
                || !parts[1].matches("[A-F0-9]{64}") || !parts[2].matches("[a-f0-9]{48}|[a-f0-9]{64}"))
            throw new IllegalArgumentException();
        endpoint = new URL("https://" + parts[0] + ":8787/");
        token = parts[2];
        fingerprint=parts[1];
        final String pin = parts[1];
        SSLContext tls = SSLContext.getInstance("TLS");
        tls.init(null, new TrustManager[]{new X509TrustManager() {
            public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
            public void checkClientTrusted(X509Certificate[] c, String t) throws CertificateException {
                throw new CertificateException();
            }
            public void checkServerTrusted(X509Certificate[] c, String t) throws CertificateException {
                c[0].checkValidity();
                try {
                    byte[] hash = MessageDigest.getInstance("SHA-256").digest(c[0].getEncoded());
                    StringBuilder actual = new StringBuilder();
                    for (byte b : hash) actual.append(String.format("%02X", b));
                    if (!pin.contentEquals(actual)) throw new CertificateException();
                } catch (NoSuchAlgorithmException e) { throw new CertificateException(e); }
            }
        }}, null);
        sockets = tls.getSocketFactory();
    }

    String savedCode(){return endpoint.getHost()+" "+fingerprint+" "+token;}

    static Bridge reconnect(String code)throws Exception{
        String[] parts=code.split(" ");
        try(DatagramSocket socket=new DatagramSocket()){
            socket.setBroadcast(true);socket.setSoTimeout(700);
            byte[] hello="DRAFTLINK/3".getBytes("UTF-8");
            for(int i=0;i<3;i++){
                socket.send(new DatagramPacket(hello,hello.length,InetAddress.getByName("255.255.255.255"),8788));
                try {
                    DatagramPacket packet=new DatagramPacket(new byte[180],180);socket.receive(packet);
                    String[] reply=new String(packet.getData(),0,packet.getLength(),"UTF-8").split(" ");
                    if(reply.length==3 && reply[0].equals("DL3") && reply[2].equals(parts[1])){
                        Bridge candidate=new Bridge(reply[1]+" "+parts[1]+" "+parts[2]);
                        if(candidate.send("ping",null,null).optBoolean("ok"))return candidate;
                    }
                }catch(SocketTimeoutException ignored){}
            }
        }catch(IOException ignored){}
        Bridge candidate=new Bridge(code);
        if(!candidate.send("ping",null,null).optBoolean("ok"))throw new IOException("Vínculo caducado");
        return candidate;
    }

    Bridge claim() throws Exception {
        token = send("claim",null,null).getString("token");
        return this;
    }

    Bridge pair(String fingerprint, String pin) throws Exception {
        PinExchange exchange = new PinExchange(pin, fingerprint);
        JSONObject challenge = send("pair",new JSONObject().put("A",exchange.start()),null);
        String proof = exchange.prove(challenge.getString("salt"),challenge.getString("B"));
        JSONObject reply = send("pair",new JSONObject().put("id",challenge.getString("id")).put("proof",proof),null);
        token = reply.getString("token");
        return this;
    }

    static Bridge discover(String pin) throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            socket.setSoTimeout(900);
            byte[] hello = "DRAFTLINK/2".getBytes("UTF-8");
            java.util.Set<String> seen = new java.util.HashSet<>();
            for (int i=0;i<4;i++) {
                socket.send(new DatagramPacket(hello,hello.length,InetAddress.getByName("255.255.255.255"),8788));
                DatagramPacket packet = new DatagramPacket(new byte[150],150);
                try { socket.receive(packet); } catch (SocketTimeoutException ex) { continue; }
                String[] parts = new String(packet.getData(),0,packet.getLength(),"UTF-8").split(" ");
                if (parts.length!=3 || !parts[0].equals("DL2") || !seen.add(parts[2])) continue;
                try {
                    return new Bridge(parts[1]+" "+parts[2]+" 000000000000000000000000000000000000000000000000")
                            .pair(parts[2],pin);
                } catch (Exception ignored) {}
            }
            throw new IOException("PIN");
        }
    }

    synchronized JSONObject send(String action, Object a, Object b) throws Exception {
        // The PC bridge handles one request at a time. A busy response means the
        // command was not executed, so it is safe to retry it.
        for(int attempt=0;;attempt++){
            JSONObject result=sendOnce(action,a,b);
            if(!"Ocupado".equals(result.optString("error")) || attempt>=3)return result;
            Thread.sleep(150L << attempt);
        }
    }

    private JSONObject sendOnce(String action, Object a, Object b) throws Exception {
        HttpsURLConnection http = (HttpsURLConnection) endpoint.openConnection(Proxy.NO_PROXY);
        try {
            http.setSSLSocketFactory(sockets);
            http.setHostnameVerifier((host,session)->true); // Certificate identity is verified by its pinned SHA-256.
            http.setInstanceFollowRedirects(false);
            http.setConnectTimeout(3500);
            http.setReadTimeout(action.startsWith("val")?22000:6500);
            http.setRequestMethod("POST");
            http.setDoOutput(true);
            http.setRequestProperty("Authorization", "Bearer " + token);
            http.setRequestProperty("Content-Type", "application/json");
            JSONObject body = new JSONObject().put("action", action).put("a", a).put("b", b);
            try (OutputStream out = http.getOutputStream()) {
                out.write(body.toString().getBytes("UTF-8"));
            }
            InputStream stream = http.getResponseCode() == 200 ? http.getInputStream() : http.getErrorStream();
            if(stream==null)throw new IOException("Respuesta vacía");
            try (Reader in = new InputStreamReader(stream, "UTF-8")) {
                StringBuilder data=new StringBuilder();
                char[] buffer=new char[8192];int count;
                while((count=in.read(buffer))!=-1){
                    if(data.length()+count>8000000)throw new IOException("Respuesta demasiado larga");
                    data.append(buffer,0,count);
                }
                return new JSONObject(data.toString());
            }
        } finally { http.disconnect(); }
    }
}
