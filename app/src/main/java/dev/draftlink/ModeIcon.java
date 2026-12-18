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
    // Interior glass and enamel areas in the emblem sprite.
    private static final int[][] INLAYS={
        {},
        {740,217,881,217,858,238,846,260,846,425,878,424,910,417,940,400,965,383,935,480,732,480,757,456,770,433,770,269,762,246},
        {1230,374,1388,223,1462,223,1462,315,1300,466,1230,466},
        {1824,229,1878,229,1878,278,1950,423,1942,444,1758,444,1749,424,1824,278}
    };
    private static final Bitmap[] lit=new Bitmap[4],unlit=new Bitmap[4];
    private final int category;
    private final boolean selected;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);

    ModeIcon(Context context,int category,boolean selected){
        super(context);this.category=category;this.selected=selected;
        if(emblems==null)emblems=BitmapFactory.decodeResource(context.getResources(),R.drawable.mode_emblems);
    }
    private static Bitmap emblem(int index,boolean selected){
        if(emblems==null || index<0 || index>=SOURCES.length)return null;
        Bitmap[] cache=selected?lit:unlit;
        if(cache[index]!=null)return cache[index];
        Rect source=SOURCES[index];
        Bitmap crop=Bitmap.createBitmap(emblems,source.left,source.top,source.width(),source.height());
        int w=crop.getWidth(),h=crop.getHeight();
        int[] pixels=new int[w*h];
        crop.getPixels(pixels,0,w,0,0,w,h);
        Region interior=null;
        if(selected && index>0){
            int[] points=INLAYS[index];
            Path path=new Path();path.moveTo(points[0]-source.left,points[1]-source.top);
            for(int i=2;i<points.length;i+=2)path.lineTo(points[i]-source.left,points[i+1]-source.top);
            path.close();interior=new Region();interior.setPath(path,new Region(0,0,w,h));
        }
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int n=y*w+x,c=pixels[n],a=Color.alpha(c),r=Color.red(c),g=Color.green(c),b=Color.blue(c);
            if(a<120)continue;
            if(!selected && index==0 && g>r+15 && b>r+15){
                int shade=Math.min(32,(g+b)/18);
                pixels[n]=Color.argb(a,5+shade/4,13+shade/2,24+shade);
            }else if(interior!=null && interior.contains(x,y) &&
                (index==1?!(r>65 && r>g+12 && g>b+8):r<100 && r<g+20 && r<b+20)){
                float shine=Math.max(0,1-Math.abs(x+y-w*.85f)/(w*.7f));
                int light=(int)(shine*75);
                pixels[n]=Color.argb(a,4+light/8,89+light*3/2,112+light*3/2);
            }
        }
        Bitmap result=Bitmap.createBitmap(pixels,w,h,Bitmap.Config.ARGB_8888);
        cache[index]=result;return result;
    }
    @Override protected void onDraw(Canvas canvas){
        float size=Math.min(getWidth(),getHeight());
        float x=getWidth()/2f,y=getHeight()/2f;
        paint.setAlpha(255);
        if(selected){
            paint.setShader(new RadialGradient(x,y,size*.49f,0x7764e0e5,0x0064e0e5,Shader.TileMode.CLAMP));
            canvas.drawCircle(x,y,size*.49f,paint);paint.setShader(null);
        }
        float half=size*.46f;
        paint.setAlpha(selected?255:225);
        Bitmap icon=emblem(category,selected);
        if(icon!=null)canvas.drawBitmap(icon,null,new RectF(x-half,y-half,x+half,y+half),paint);
    }
}
