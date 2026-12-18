package dev.draftlink;

import android.content.Context;
import android.graphics.*;
import android.view.View;

final class MenuAccent extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int color;
    private final boolean diamond;
    MenuAccent(Context context,int color,boolean diamond){
        super(context);this.color=color;this.diamond=diamond;
    }
    @Override protected void onDraw(Canvas canvas){
        float w=getWidth(),h=getHeight(),x=w/2,y=h/2;
        if(w<=0 || h<=0)return;
        if(diamond){
            float r=Math.min(w,h)*.32f;
            paint.setShader(new RadialGradient(x,y,r*1.6f,0x8864e0e5,0x0064e0e5,Shader.TileMode.CLAMP));
            canvas.drawCircle(x,y,r*1.6f,paint);paint.setShader(null);
            Path p=new Path();p.moveTo(x,y-r);p.lineTo(x+r,y);p.lineTo(x,y+r);p.lineTo(x-r,y);p.close();
            paint.setColor(Rift.GOLD);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(r*.16f);
            canvas.drawPath(p,paint);
            paint.setColor(color);paint.setStyle(Paint.Style.FILL);
            p.reset();p.moveTo(x,y-r*.52f);p.lineTo(x+r*.52f,y);p.lineTo(x,y+r*.52f);p.lineTo(x-r*.52f,y);p.close();
            canvas.drawPath(p,paint);
        }else{
            canvas.save();canvas.scale(1,h*.5f/w,x,y);
            paint.setShader(new RadialGradient(x,y,w*.48f,color, color&0x00ffffff,Shader.TileMode.CLAMP));
            canvas.drawCircle(x,y,w*.48f,paint);paint.setShader(null);canvas.restore();
            paint.setShader(new LinearGradient(0,0,w,0,
                new int[]{color&0x00ffffff,color,color&0x00ffffff},null,Shader.TileMode.CLAMP));
            canvas.drawRect(0,y-Math.max(1,h*.08f),w,y+Math.max(1,h*.08f),paint);
            paint.setShader(null);
        }
    }
}
