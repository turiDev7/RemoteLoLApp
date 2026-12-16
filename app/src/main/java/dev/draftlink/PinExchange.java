package dev.draftlink;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Arrays;

final class PinExchange {
    private static final BigInteger N = new BigInteger("AC6BDB41324A9A9BF166DE5E1389582FAF72B6651987EE07FC3192943DB56050A37329CBB4A099ED8193E0757767A13DD52312AB4B03310DCD7F48A9DA04FD50E8083969EDB767B0CF6095179A163AB3661A05FBD5FAAAE82918A9962F0B93B855F97993EC975EEAA80D740ADBF4FF747359D041D5C33EA71D281E446B14773BCA97B43A23FB801676BD207A436C6481F1D2B9078717461A5B9D32E688F87748544523B524B0D57D5EA77A2775D2ECFA032CFBDBF52FB3786160279004E57AE6AF874E7303CE53299CCC041C7BC308D82A5698F3A8D0C38271AE35F8E9DBFBB694B5C803D89F7AE435DE236D525F54759B65E372FCD68EF20FA7111F9E4AFF73",16);
    private static final BigInteger G = BigInteger.valueOf(2);
    private final BigInteger a = new BigInteger(256,new SecureRandom());
    private final BigInteger A = G.modPow(a,N);
    private final String pin, fingerprint;

    PinExchange(String pin,String fingerprint) {
        this.pin=pin;
        this.fingerprint=fingerprint;
    }
    private static byte[] pad(BigInteger n) {
        byte[] raw=n.toByteArray(), out=new byte[256];
        int len=Math.min(raw.length,256);
        System.arraycopy(raw,raw.length-len,out,256-len,len);
        return out;
    }
    private static byte[] hash(byte[]... parts) throws Exception {
        MessageDigest sha=MessageDigest.getInstance("SHA-256");
        for (byte[] part:parts) sha.update(part);
        return sha.digest();
    }
    private static byte[] ascii(String s) { return s.getBytes(StandardCharsets.US_ASCII); }
    private static String hex(byte[] data) {
        StringBuilder out=new StringBuilder();
        for(byte b:data) out.append(Integer.toHexString(256+(b&255)).substring(1));
        return out.toString();
    }
    String start() { return hex(pad(A)); }
    String prove(String salt,String publicKey) throws Exception {
        if(!salt.matches("[a-f0-9]{32}") || !publicKey.matches("[a-f0-9]{512}")) throw new SecurityException();
        BigInteger B=new BigInteger(publicKey,16);
        if(B.signum()==0 || B.compareTo(N)>=0) throw new SecurityException();
        BigInteger k=new BigInteger(1,hash(pad(N),pad(G)));
        BigInteger u=new BigInteger(1,hash(pad(A),pad(B)));
        byte[] bytes=Arrays.copyOfRange(pad(new BigInteger(salt,16)),240,256);
        BigInteger x=new BigInteger(1,hash(bytes,hash(ascii("DraftLink:"+pin))));
        BigInteger base=B.subtract(k.multiply(G.modPow(x,N))).mod(N);
        if(base.signum()==0 || u.signum()==0) throw new SecurityException();
        byte[] key=hash(pad(base.modPow(a.add(u.multiply(x)),N)));
        return hex(hash(pad(A),pad(B),key,ascii(fingerprint)));
    }
}
