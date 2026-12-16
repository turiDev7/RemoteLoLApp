package dev.draftlink;

import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.content.Context;
import java.io.*;
import java.util.Random;

final class Rift extends Drawable {
    static final int GOLD=0xffd9b879, IVORY=0xfff0e6d2, BLUE=0xff64e0e5, INK=0xff04111c;
    static GradientDrawable frame(int color,int border,int width){
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(color);
        bg.setStroke(width,border);
        return bg;
    }
    static void skin(android.app.Dialog dialog){
        Window w=dialog.getWindow();
        if(w!=null){
            w.setBackgroundDrawable(frame(INK,0xffac894d,3));
            w.setDimAmount(.8f);
        }
    }
    private static final android.util.LruCache<String,Bitmap> icons=new android.util.LruCache<String,Bitmap>(8192){
        protected int sizeOf(String key,Bitmap bmp){return Math.max(1,bmp.getByteCount()/1024);}
    };
    static Bitmap icon(Context context,String type,int id){
        if(id<=0)return null;
        String key=type+id;
        Bitmap cached=icons.get(key);
        if(cached!=null)return cached;
        try(InputStream in=context.getAssets().open("art/"+type+id+".png")){
            Bitmap bitmap=BitmapFactory.decodeStream(in);
            if(bitmap!=null)icons.put(key,bitmap);
            return bitmap;
        }catch(IOException e){return null;}
    }
    static TextView text(Context c,String title,int size,int color){
        TextView t=new TextView(c);
        t.setText(Language.t(title));t.setTextColor(color);t.setTextSize(size);
        t.setTypeface(Typeface.SERIF,Typeface.BOLD);
        return t;
    }
    static ImageView image(Context c,String type,int id){
        ImageView v=new ImageView(c);
        v.setImageBitmap(icon(c,type,id));
        v.setPadding(3,3,3,3);
        v.setBackground(frame(INK,0xff97773e,2));
        return v;
    }
    public void draw(Canvas canvas){
        int width=getBounds().width(),height=getBounds().height();
        if(width==0||height==0)return;
        canvas.save();
        canvas.scale(width/400f,height/840f);
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0,0,0,840,new int[]{0xff010a13,0xff07334b,0xff377580,0xff284f4b,0xff06101e},new float[]{0,.32f,.54f,.79f,1},Shader.TileMode.CLAMP));
        canvas.drawRect(0,0,400,840,p);
        p.setShader(new RadialGradient(232,440,185,0x7094ddd2,0x00123e52,Shader.TileMode.CLAMP));
        canvas.drawCircle(232,440,185,p);
        p.setShader(null);
        Random random=new Random(63);
        for(int layer=0;layer<4;layer++){
            p.setColor(new int[]{0xff275867,0xff163d4b,0xff0f3338,0xff09262b}[layer]);
            Path ridge=new Path();ridge.moveTo(0,840);
            for(int x=0;x<=420;x+=20){
                float y=375+layer*72+(180-Math.abs(x-212))*.62f+random.nextInt(68);
                ridge.lineTo(x,y);
            }
            ridge.lineTo(420,840);ridge.close();canvas.drawPath(ridge,p);
        }
        for(int i=0;i<130;i++){
            int x=random.nextInt(420)-10;
            float base=620+i*2-Math.abs(200-x)*.37f;
            float h=(18+random.nextInt(44))*(.6f+i/70f);
            p.setColor(i<56?0xff0a2b2e:i<96?0xff061f23:0xff04171c);
            for(int k=0;k<4;k++){
                float top=base-h+k*h*.18f,spread=h*(.08f+k*.034f);
                Path tree=new Path();tree.moveTo(x,top);tree.lineTo(x-spread,top+h*.46f);
                tree.lineTo(x+spread,top+h*.46f);tree.close();canvas.drawPath(tree,p);
            }
        }
        p.setShader(new LinearGradient(0,0,0,840,new int[]{0x99010a13,0x44010a13,0x33010a13,0xff010a13},null,Shader.TileMode.CLAMP));
        canvas.drawRect(0,0,400,840,p);
        canvas.restore();
    }
    public void setAlpha(int alpha){}
    public void setColorFilter(ColorFilter filter){}
    public int getOpacity(){return PixelFormat.OPAQUE;}
}
