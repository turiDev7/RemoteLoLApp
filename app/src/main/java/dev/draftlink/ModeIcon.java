package dev.draftlink;

import android.content.Context;
import android.graphics.*;
import android.view.View;

final class ModeIcon extends View {
    private static Bitmap emblems;
    private static final Rect[] SOURCES={
        new Rect(120,155,520,555),new Rect(675,195,995,515),
        new Rect(1165,175,1535,545),new Rect(1680,190,2020,530)
    };
    private final int category;
    private final boolean selected;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);

    ModeIcon(Context context,int category,boolean selected){
        super(context);this.category=category;this.selected=selected;
        if(emblems==null)emblems=BitmapFactory.decodeResource(context.getResources(),R.drawable.mode_emblems);
    }
    @Override protected void onDraw(Canvas canvas){
        float size=Math.min(getWidth(),getHeight());
        float x=getWidth()/2f,y=getHeight()/2f;
        if(selected){
            paint.setShader(new RadialGradient(x,y,size*.58f,0x7764e0e5,0x0064e0e5,Shader.TileMode.CLAMP));
            canvas.drawCircle(x,y,size*.58f,paint);paint.setShader(null);
        }
        float half=size*.46f;
        paint.setAlpha(selected?255:225);
        if(emblems!=null && category>=0 && category<SOURCES.length)
            canvas.drawBitmap(emblems,SOURCES[category],new RectF(x-half,y-half,x+half,y+half),paint);
    }
}
