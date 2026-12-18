package dev.draftlink;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;

final class ReadyRing extends View {
    private final Paint p=new Paint(3);
    private final Rift art;
    private long deadline,total=10000;
    private float fraction=1;
    ReadyRing(Context c){super(c);art=new Rift(c);}
    void update(long remaining){
        if(remaining<0){deadline=0;invalidate();return;}
        long candidate=SystemClock.elapsedRealtime()+remaining;
        if(deadline==0){deadline=candidate;total=Math.max(10000,remaining);}
        else if(candidate<deadline-500)deadline=candidate;
        invalidate();
    }
    protected void onDraw(Canvas c){
        float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)-12;
        if(r<=0)return;
        Path circle=new Path();circle.addCircle(x,y,r-7,Path.Direction.CW);
        c.save();c.clipPath(circle);
        art.setBounds((int)(x-r),(int)(y-r),(int)(x+r),(int)(y+r));art.draw(c);
        p.setStyle(Paint.Style.FILL);p.setColor(0x66041220);c.drawCircle(x,y,r,p);c.restore();
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(Rift.GOLD);
        c.drawCircle(x,y,r,p);c.drawCircle(x,y,r+6,p);
        if(deadline>0)fraction=Math.max(0,Math.min(1,(deadline-SystemClock.elapsedRealtime())/(float)total));
        if(deadline>0){
            p.setColor(0x7742dfff);p.setStrokeWidth(12);
            c.drawArc(x-r+4,y-r+4,x+r-4,y+r-4,-90,360*fraction,false,p);
            p.setColor(0xff48dfff);p.setStrokeWidth(5);
            c.drawArc(x-r+4,y-r+4,x+r-4,y+r-4,-90,360*fraction,false,p);
            postInvalidateOnAnimation();
        }
        p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create(Typeface.SERIF,Typeface.BOLD));p.setColor(Rift.GOLD);
        p.setTextSize(r*.28f);c.drawText("◆",x,y-r*.12f,p);
        p.setColor(Rift.IVORY);p.setTextSize(r*.16f);
        c.drawText(Language.t("Partida encontrada"),x,y+r*.18f,p);
        if(deadline>0){p.setTextSize(r*.13f);c.drawText(Long.toString(Math.max(0,(deadline-SystemClock.elapsedRealtime()+999)/1000))+" s",x,y+r*.39f,p);}
    }
}
