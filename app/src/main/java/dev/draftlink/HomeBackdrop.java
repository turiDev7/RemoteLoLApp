package dev.draftlink;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

final class HomeBackdrop extends Drawable {
    private static Bitmap landscape;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);

    HomeBackdrop(Context context){
        if(landscape==null)landscape=BitmapFactory.decodeResource(context.getResources(),R.drawable.home_landscape);
    }
    @Override public void draw(Canvas canvas){
        Rect bounds=getBounds();
        if(landscape==null || bounds.width()<=0 || bounds.height()<=0)return;
        int width=landscape.getWidth(),height=landscape.getHeight();
        float scale=Math.max(bounds.width()/(float)width,bounds.height()/(float)height);
        int cropWidth=Math.min(width,Math.round(bounds.width()/scale));
        int cropHeight=Math.min(height,Math.round(bounds.height()/scale));
        Rect source=new Rect((width-cropWidth)/2,(height-cropHeight)/2,
            (width+cropWidth)/2,(height+cropHeight)/2);
        canvas.drawBitmap(landscape,source,bounds,paint);
    }
    @Override public void setAlpha(int alpha){paint.setAlpha(alpha);}
    @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);}
    @Override public int getOpacity(){return PixelFormat.OPAQUE;}
}
