package dev.draftlink;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

final class ValorantStyle {
    static final int BASE=0xff11151b, PANEL=0xff20252d, LINE=0xff3d434e,
        RED=0xffff5260, DARK_RED=0xff48242d, WHITE=0xfff3f4f6, MUTED=0xffaeb6c1;
    static GradientDrawable frame(int fill,int border,float radius){
        GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(radius);
        d.setStroke(2,border);return d;
    }
    static final class Backdrop extends android.graphics.drawable.Drawable {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        @Override public void draw(Canvas c){
            Rect b=getBounds();float w=b.width(),h=b.height();
            p.setShader(new LinearGradient(0,0,w,h,BASE,0xff191820,Shader.TileMode.CLAMP));
            c.drawRect(b,p);p.setShader(null);
            p.setColor(0xff291c25);
            poly(c,p,w,h,new float[]{.60f,0, .78f,0, 1,.15f, 1,.22f});
            p.setColor(0xff39212a);
            poly(c,p,w,h,new float[]{.86f,0, 1,0, 1,.045f, .73f,.27f});
            p.setColor(0xff321e28);
            poly(c,p,w,h,new float[]{0,.80f, .28f,1, 0,1});
            poly(c,p,w,h,new float[]{1,.72f, 1,.81f, .74f,1, .61f,1});
        }
        static void poly(Canvas c,Paint p,float w,float h,float[] a){
            Path path=new Path();path.moveTo(a[0]*w,a[1]*h);
            for(int i=2;i<a.length;i+=2)path.lineTo(a[i]*w,a[i+1]*h);
            path.close();c.drawPath(path,p);
        }
        public void setAlpha(int a){} public void setColorFilter(ColorFilter f){}
        public int getOpacity(){return android.graphics.PixelFormat.OPAQUE;}
    }
    static final class Radar extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Radar(Context c){super(c);}
        @Override protected void onDraw(Canvas c){
            float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)*.86f;
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);
            p.setColor(0xff59303a);
            for(float n:new float[]{.60f,.80f,1f})c.drawCircle(x,y,r*n,p);
            p.setStrokeWidth(4);p.setStrokeCap(Paint.Cap.ROUND);p.setColor(RED);
            RectF arc=new RectF(x-r,y-r,x+r,y+r);
            c.drawArc(arc,205,58,false,p);c.drawArc(arc,25,48,false,p);
            p.setStrokeWidth(2);
            for(int i=0;i<4;i++){
                double a=i*Math.PI/2;
                c.drawLine(x+(float)Math.cos(a)*r*1.04f,y+(float)Math.sin(a)*r*1.04f,
                    x+(float)Math.cos(a)*r*1.12f,y+(float)Math.sin(a)*r*1.12f,p);
            }
        }
    }
}
