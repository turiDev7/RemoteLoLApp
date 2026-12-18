package dev.draftlink;

import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.content.Context;
import java.io.*;

final class Rift extends Drawable {
    private static Bitmap landscape;
    private final Paint backgroundPaint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    Rift(Context context){
        if(landscape==null)landscape=BitmapFactory.decodeResource(context.getResources(),R.drawable.mode_landscape);
    }
    static final int GOLD=0xffd9b879, IVORY=0xfff0e6d2, BLUE=0xff64e0e5, INK=0xff04111c;
    static GradientDrawable frame(int color,int border,int width){
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(color);
        bg.setStroke(width,border);
        return bg;
    }
    static Drawable lobbyCard(Context context){
        float density=context.getResources().getDisplayMetrics().density;
        return new Drawable(){
            final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            final Path path=new Path();
            public void draw(Canvas c){
                Rect b=getBounds();if(b.width()<4 || b.height()<4)return;
                float l=b.left+density,t=b.top+density,r=b.right-density,d=b.bottom-density;
                float cut=Math.min(8*density,(d-t)*.2f);
                path.reset();path.moveTo(l+cut,t);path.lineTo(r-cut,t);path.lineTo(r,t+cut);
                path.lineTo(r,d-cut);path.lineTo(r-cut,d);path.lineTo(l+cut,d);
                path.lineTo(l,d-cut);path.lineTo(l,t+cut);path.close();
                p.setStyle(Paint.Style.FILL);
                p.setShader(new LinearGradient(0,t,0,d,0xc80a2630,0x99051520,Shader.TileMode.CLAMP));
                c.drawPath(path,p);p.setShader(null);
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(density);
                p.setColor(0xff9a8055);c.drawPath(path,p);
            }
            public void setAlpha(int alpha){}
            public void setColorFilter(ColorFilter filter){}
            public int getOpacity(){return PixelFormat.TRANSLUCENT;}
        };
    }
    static Drawable lobbyPill(Context context){
        float density=context.getResources().getDisplayMetrics().density;
        GradientDrawable bg=frame(0xbb071c27,0xff38aeb4,Math.max(1,Math.round(density)));
        bg.setCornerRadius(24*density);return bg;
    }
    static Drawable ornament(Context context,boolean accent){
        float density=context.getResources().getDisplayMetrics().density;
        Drawable face=new Drawable(){
            final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
            final Path path=new Path();
            void outline(RectF r,float cut){
                path.reset();path.moveTo(r.left+cut,r.top);path.lineTo(r.right-cut,r.top);
                path.lineTo(r.right,r.centerY());path.lineTo(r.right-cut,r.bottom);
                path.lineTo(r.left+cut,r.bottom);path.lineTo(r.left,r.centerY());path.close();
            }
            public void draw(Canvas canvas){
                Rect b=getBounds();if(b.width()<4 || b.height()<4)return;
                float cut=Math.min(b.height()*.23f,15*density);
                RectF r=new RectF(b);r.inset(density,density);
                outline(r,cut);
                paint.setStyle(Paint.Style.FILL);
                paint.setShader(new LinearGradient(0,r.top,0,r.bottom,
                    accent?0xff164450:0xff152e3b,0xff07131e,Shader.TileMode.CLAMP));
                canvas.drawPath(path,paint);paint.setShader(null);
                paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.5f*density);
                paint.setColor(GOLD);canvas.drawPath(path,paint);
                r.inset(3*density,3*density);
                if(r.width()>cut*2 && r.height()>0){
                    outline(r,cut*.85f);
                    if(accent){
                        paint.setColor(0x6647e4f0);paint.setStrokeWidth(4*density);canvas.drawPath(path,paint);
                    }
                    paint.setStrokeWidth(density);
                    paint.setColor(accent?BLUE:0xff6e603e);canvas.drawPath(path,paint);
                }
            }
            public void setAlpha(int alpha){}
            public void setColorFilter(ColorFilter filter){}
            public int getOpacity(){return PixelFormat.TRANSLUCENT;}
        };
        return new RippleDrawable(android.content.res.ColorStateList.valueOf(0x4464e0e5),face,null);
    }
    static void buttonStyle(View view,boolean accent){
        view.setBackground(ornament(view.getContext(),accent));
        if(view instanceof android.widget.Button)((android.widget.Button)view).setBackgroundTintList(null);
    }
    static Drawable queueRow(boolean selected){
        return new Drawable(){
            final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            public void draw(Canvas c){
                Rect b=getBounds();
                if(selected){
                    p.setShader(new LinearGradient(b.left,b.top,b.right,b.top,
                        new int[]{0x00154a54,0xaa154a54,0x00154a54},null,Shader.TileMode.CLAMP));
                    c.drawRect(b,p);
                }
                p.setShader(new LinearGradient(b.left,b.top,b.right,b.top,
                    new int[]{0x002f6870,selected?BLUE:0x887d693f,0x002f6870},null,Shader.TileMode.CLAMP));
                float line=selected?Math.max(1,b.height()*.025f):1;
                c.drawRect(b.left,b.bottom-line,b.right,b.bottom,p);
                if(selected){
                    c.drawRect(b.left,b.top,b.right,b.top+line,p);
                    c.save();c.scale(1,line*4/b.width(),b.exactCenterX(),b.bottom);
                    p.setShader(new RadialGradient(b.exactCenterX(),b.bottom,b.width()*.5f,
                        0x5564e0e5,0x0064e0e5,Shader.TileMode.CLAMP));
                    c.drawCircle(b.exactCenterX(),b.bottom,b.width()*.5f,p);c.restore();
                }
                p.setShader(null);
            }
            public void setAlpha(int alpha){}
            public void setColorFilter(ColorFilter filter){}
            public int getOpacity(){return PixelFormat.TRANSLUCENT;}
        };
    }
    static void skin(android.app.Dialog dialog){
        Window w=dialog.getWindow();
        if(w!=null){
            w.setBackgroundDrawable(new LayerDrawable(new Drawable[]{
                new Rift(dialog.getContext()),frame(Color.TRANSPARENT,0xffac894d,3)
            }));
            w.setDimAmount(.8f);
        }
        if(dialog instanceof android.app.AlertDialog){
            android.app.AlertDialog alert=(android.app.AlertDialog)dialog;
            for(int which:new int[]{-1,-2,-3}){
                Button b=alert.getButton(which);
                if(b!=null && b.getVisibility()==View.VISIBLE){
                    float density=dialog.getContext().getResources().getDisplayMetrics().density;
                    int inset=Math.max(2,Math.round(3*density));
                    b.setBackground(new InsetDrawable(ConnectionStyle.background(dialog.getContext(),which==-1),
                        inset,inset,inset,inset));
                    b.setBackgroundTintList(null);
                    b.setAllCaps(false);b.setTextSize(14);
                    int height=Math.round(48*density),gap=Math.round(4*density),padding=Math.round(12*density);
                    if(b.getParent() instanceof ViewGroup){
                        ((ViewGroup)b.getParent()).setClipChildren(false);
                        ((ViewGroup)b.getParent()).setClipToPadding(false);
                    }
                    b.setMinHeight(height);b.setMinimumHeight(height);
                    b.setMinWidth(Math.round(72*density));b.setPadding(padding,0,padding,0);
                    ViewGroup.LayoutParams lp=b.getLayoutParams();
                    if(lp instanceof ViewGroup.MarginLayoutParams){
                        ((ViewGroup.MarginLayoutParams)lp).setMargins(gap,gap,gap,gap);
                        lp.height=height;b.setLayoutParams(lp);
                    }
                    b.setTextColor(which==-1?IVORY:GOLD);
                }
            }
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
        Rect bounds=getBounds();
        if(bounds.width()<=0 || bounds.height()<=0)return;
        backgroundPaint.setColor(INK);
        canvas.drawRect(bounds,backgroundPaint);
        backgroundPaint.setColor(Color.WHITE);
        if(landscape==null)return;
        int w=landscape.getWidth(),h=landscape.getHeight();
        Rect source=new Rect(0,0,w,h);
        if(bounds.width()<bounds.height()){
            float scale=Math.max(bounds.width()/(float)w,bounds.height()/(float)h);
            int cropW=Math.min(w,Math.round(bounds.width()/scale));
            int cropH=Math.min(h,Math.round(bounds.height()/scale));
            source.set((w-cropW)/2,(h-cropH)/2,(w+cropW)/2,(h+cropH)/2);
        }
        backgroundPaint.setShader(null);
        canvas.drawBitmap(landscape,source,bounds,backgroundPaint);
        backgroundPaint.setShader(new LinearGradient(0,bounds.top,0,bounds.bottom,
            new int[]{0x66040e18,0x33040e18,0x55040e18,0x88040e18},
            new float[]{0,.35f,.7f,1},Shader.TileMode.CLAMP));
        canvas.drawRect(bounds,backgroundPaint);
        backgroundPaint.setShader(null);
    }
    public void setAlpha(int alpha){}
    public void setColorFilter(ColorFilter filter){}
    public int getOpacity(){return PixelFormat.OPAQUE;}
}
