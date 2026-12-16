package dev.draftlink;

import java.io.*;
import java.net.*;
import java.security.*;
import java.security.cert.*;
import javax.net.ssl.*;
import org.json.JSONObject;

final class Bridge {
    private final URL endpoint;
    private final String token;
    private final SSLSocketFactory sockets;

    Bridge(String code) throws Exception {
        String[] parts = code.trim().split("\\s+");
        if (parts.length != 3 || !parts[0].matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}")
                || !InetAddress.getByName(parts[0]).isSiteLocalAddress()
                || !parts[1].matches("[A-F0-9]{64}") || !parts[2].matches("[a-f0-9]{48}"))
            throw new IllegalArgumentException();
        endpoint = new URL("https://" + parts[0] + ":8787/");
        token = parts[2];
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

    JSONObject send(String action, Object a, Object b) throws Exception {
        HttpsURLConnection http = (HttpsURLConnection) endpoint.openConnection(Proxy.NO_PROXY);
        try {
            http.setSSLSocketFactory(sockets);
            http.setInstanceFollowRedirects(false);
            http.setConnectTimeout(3500);
            http.setReadTimeout(6500);
            http.setRequestMethod("POST");
            http.setDoOutput(true);
            http.setRequestProperty("Authorization", "Bearer " + token);
            http.setRequestProperty("Content-Type", "application/json");
            JSONObject body = new JSONObject().put("action", action).put("a", a).put("b", b);
            try (OutputStream out = http.getOutputStream()) {
                out.write(body.toString().getBytes("UTF-8"));
            }
            InputStream stream = http.getResponseCode() == 200 ? http.getInputStream() : http.getErrorStream();
            try (BufferedReader in = new BufferedReader(new InputStreamReader(stream, "UTF-8"))) {
                return new JSONObject(in.readLine());
            }
        } finally { http.disconnect(); }
    }
}
