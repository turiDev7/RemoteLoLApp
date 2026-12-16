package dev.draftlink;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;

final class SecureImages {
    private static final int MAX_BYTES=12*1024*1024;
    static Bitmap load(String address,int sample)throws IOException {
        URL url=new URL(address);
        String host=url.getHost();
        if(!"https".equals(url.getProtocol()) || url.getUserInfo()!=null || url.getPort()!=-1 ||
            !("raw.communitydragon.org".equals(host) || "ddragon.leagueoflegends.com".equals(host) ||
              "media.valorant-api.com".equals(host)))throw new IOException("Destino no permitido");
        HttpsURLConnection connection=(HttpsURLConnection)url.openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(3500);
        connection.setReadTimeout(4000);
        try {
            if(connection.getResponseCode()!=200 || connection.getContentLengthLong()>MAX_BYTES)
                throw new IOException("Imagen no disponible");
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            try(InputStream in=connection.getInputStream()){
                byte[] buffer=new byte[8192];int count;
                while((count=in.read(buffer))!=-1){
                    if(bytes.size()+count>MAX_BYTES)throw new IOException("Imagen demasiado grande");
                    bytes.write(buffer,0,count);
                }
            }
            byte[] data=bytes.toByteArray();
            BitmapFactory.Options bounds=new BitmapFactory.Options();
            bounds.inJustDecodeBounds=true;
            BitmapFactory.decodeByteArray(data,0,data.length,bounds);
            if(bounds.outWidth<=0 || bounds.outHeight<=0 || bounds.outWidth>8192 || bounds.outHeight>8192 ||
                (long)bounds.outWidth*bounds.outHeight>32000000L)throw new IOException("Dimensiones inválidas");
            BitmapFactory.Options options=new BitmapFactory.Options();
            options.inSampleSize=Math.max(1,sample);
            return BitmapFactory.decodeByteArray(data,0,data.length,options);
        } finally {connection.disconnect();}
    }
}
