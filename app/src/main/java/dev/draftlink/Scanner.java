package dev.draftlink;

import android.app.Activity;
import android.content.Intent;
import android.hardware.Camera;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;

@SuppressWarnings("deprecation")
public class Scanner extends Activity implements SurfaceHolder.Callback, Camera.PreviewCallback {
    private Camera camera;
    private SurfaceView preview;
    private boolean resumed;

    public void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root=new FrameLayout(this);
        preview=new SurfaceView(this);
        preview.getHolder().addCallback(this);
        root.addView(preview);
        TextView hint=new TextView(this);
        hint.setText(Language.t("Centra el QR de RemoteQueue en la cámara"));
        hint.setGravity(Gravity.CENTER);
        hint.setBackgroundColor(0xcc0a1322);
        hint.setPadding(12,70,12,48);
        hint.setTextSize(17);
        root.addView(hint,new FrameLayout.LayoutParams(-1,-2,Gravity.TOP));
        setContentView(root);
    }
    public void onResume(){super.onResume();resumed=true;open();}
    public void onPause(){resumed=false;close();super.onPause();}
    public void surfaceCreated(SurfaceHolder holder){open();}
    public void surfaceDestroyed(SurfaceHolder holder){close();}
    public void surfaceChanged(SurfaceHolder h,int f,int w,int height){}
    private void close(){
        if(camera!=null){camera.setPreviewCallback(null);camera.release();camera=null;}
    }
    private void open(){
        if(!resumed || camera!=null || !preview.getHolder().getSurface().isValid()) return;
        try {
            camera=Camera.open();
            Camera.Parameters params=camera.getParameters();
            if(params.getSupportedFocusModes().contains("continuous-picture"))
                params.setFocusMode("continuous-picture");
            camera.setParameters(params);
            camera.setDisplayOrientation(90);
            camera.setPreviewDisplay(preview.getHolder());
            camera.startPreview();
            camera.setOneShotPreviewCallback(this);
        } catch(Exception e){close();finish();}
    }
    public void onPreviewFrame(byte[] frame,Camera c){
        if(c!=camera) return;
        Camera.Size s=c.getParameters().getPreviewSize();
        try {
            LuminanceSource source=new PlanarYUVLuminanceSource(frame,s.width,s.height,0,0,s.width,s.height,false);
            String code=new QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(source))).getText();
            if(code.matches("[0-9.]+ [0-9A-F]{64} [0-9a-f]{48}")){
                setResult(RESULT_OK,new Intent().putExtra("code",code));
                finish();
                return;
            }
        } catch(ReaderException ignored){}
        preview.postDelayed(()->{if(camera==c) c.setOneShotPreviewCallback(this);},180);
    }
}
