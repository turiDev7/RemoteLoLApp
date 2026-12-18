package dev.draftlink;

import android.content.Context;
import android.graphics.*;
import android.view.View;

final class LobbyPrivacyToggle extends View {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean open;
    LobbyPrivacyToggle(Context context,boolean open){
        super(context);
        this.open=open;
    }
    @Override protected void onDraw(Canvas c){
        float w=getWidth(),h=getHeight(),r=h*.43f,cy=h/2;
        if(r<=0)return;
        p.setColor(open?0xff185540:0xff102b36);
        c.drawRoundRect(w*.08f,cy-r*.72f,w*.92f,cy+r*.72f,r,r,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,h*.035f));
        p.setColor(open?0xff58ae78:0xff987d4c);
        c.drawRoundRect(w*.08f,cy-r*.72f,w*.92f,cy+r*.72f,r,r,p);
        p.setStyle(Paint.Style.FILL);
        if(open){
            float x=w*.29f;
            p.setColor(0xff9ce5a1);p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(h*.065f);p.setStrokeCap(Paint.Cap.ROUND);
            Path check=new Path();check.moveTo(x-h*.14f,cy);
            check.lineTo(x-h*.04f,cy+h*.10f);check.lineTo(x+h*.15f,cy-h*.12f);
            c.drawPath(check,p);p.setStyle(Paint.Style.FILL);
        }
        float x=open?w*.71f:w*.29f;
        p.setColor(0xff08202b);c.drawCircle(x,cy,r,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(h*.045f);
        p.setColor(Rift.GOLD);c.drawCircle(x,cy,r,p);p.setStyle(Paint.Style.FILL);
        p.setColor(Rift.GOLD);
        c.drawCircle(x-r*.23f,cy-r*.20f,r*.24f,p);
        c.drawCircle(x+r*.34f,cy-r*.14f,r*.18f,p);
        c.drawRoundRect(x-r*.65f,cy+r*.08f,x+r*.23f,cy+r*.53f,r*.25f,r*.25f,p);
        c.drawRoundRect(x+r*.22f,cy+r*.12f,x+r*.67f,cy+r*.47f,r*.2f,r*.2f,p);
    }
}
