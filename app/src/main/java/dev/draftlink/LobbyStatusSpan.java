package dev.draftlink;

import android.graphics.*;
import android.text.style.ReplacementSpan;

final class LobbyStatusSpan extends ReplacementSpan {
    private final String label;
    private final float density;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    LobbyStatusSpan(String label,float density){this.label=label;this.density=density;}
    @Override public int getSize(Paint paint,CharSequence text,int start,int end,Paint.FontMetricsInt fm){
        p.setTypeface(Typeface.DEFAULT);p.setTextSize(13*density);
        return (int)(p.measureText(label)+30*density);
    }
    @Override public void draw(Canvas c,CharSequence text,int start,int end,float x,int top,int y,int bottom,Paint paint){
        p.setTypeface(Typeface.DEFAULT);p.setTextSize(13*density);
        float width=p.measureText(label)+30*density,h=25*density,cy=y-5*density;
        RectF rect=new RectF(x,cy-h/2,x+width,cy+h/2);
        p.setStyle(Paint.Style.FILL);p.setColor(0xff09212b);c.drawRoundRect(rect,h/2,h/2,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(density);p.setColor(Rift.BLUE);
        c.drawRoundRect(rect,h/2,h/2,p);
        p.setStyle(Paint.Style.FILL);c.drawCircle(x+9*density,cy,3*density,p);
        p.setColor(Rift.IVORY);c.drawText(label,x+16*density,cy-(p.ascent()+p.descent())/2,p);
    }
}
