package dev.draftlink;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Vector symbols for the League queue categories. */
final class ModeIcon extends View {
    private final int category;
    private final boolean selected;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path=new Path();

    ModeIcon(Context context,int category,boolean selected){
        super(context);this.category=category;this.selected=selected;
    }
    private void shape(Canvas canvas,float... points){
        path.reset();path.moveTo(points[0],points[1]);
        for(int i=2;i<points.length;i+=2)path.lineTo(points[i],points[i+1]);
        path.close();canvas.drawPath(path,paint);
    }
    @Override protected void onDraw(Canvas canvas){
        float size=Math.min(getWidth(),getHeight());
        canvas.save();canvas.translate((getWidth()-size)/2,(getHeight()-size)/2);
        canvas.scale(size/64,size/64);
        if(selected){
            paint.setShader(new RadialGradient(32,32,31,0x8064e0e5,0x0064e0e5,Shader.TileMode.CLAMP));
            paint.setStyle(Paint.Style.FILL);canvas.drawCircle(32,32,31,paint);paint.setShader(null);
        }
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(selected?0xff127987:0xff102738);paint.setStyle(Paint.Style.FILL);
        if(selected)paint.setShader(new LinearGradient(12,48,48,12,
            new int[]{0xff082e41,0xff0a9ba8,0xff123747},null,Shader.TileMode.CLAMP));
        switch(category){
            case 0:
                shape(canvas,8,21,21,8,48,8,56,16,56,45,43,56,18,56,8,47);
                break;
            case 1:
                shape(canvas,15,12,24,8,35,12,44,8,51,13,51,49,42,55,14,55);
                break;
            case 2:
                shape(canvas,8,35,35,8,55,8,55,27,28,55,8,55);
                break;
            case 3:
                shape(canvas,22,10,42,10,40,26,52,45,48,52,16,52,12,45,24,26);
                break;
            default:
                shape(canvas,32,8,39,24,56,32,39,40,32,56,25,40,8,32,25,24);
        }
        paint.setShader(null);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2.4f);paint.setColor(Rift.GOLD);
        switch(category){
            case 0:
                shape(canvas,8,21,21,8,48,8,56,16,56,45,43,56,18,56,8,47);
                shape(canvas,13,23,23,13,44,13,51,20,51,42,40,51,20,51,13,44);
                canvas.drawLine(18,44,44,17,paint);
                break;
            case 1:
                shape(canvas,15,12,24,8,35,12,44,8,51,13,51,49,42,55,14,55);
                canvas.drawLine(24,12,24,49,paint);canvas.drawLine(34,14,34,48,paint);
                canvas.drawLine(19,50,43,50,paint);break;
            case 2:
                shape(canvas,8,35,35,8,55,8,55,27,28,55,8,55);
                shape(canvas,14,37,37,14,49,14,49,24,25,49,14,49);break;
            case 3:
                shape(canvas,22,10,42,10,40,26,52,45,48,52,16,52,12,45,24,26);
                canvas.drawLine(20,41,44,41,paint);canvas.drawLine(20,7,44,7,paint);break;
            default:
                shape(canvas,32,8,39,24,56,32,39,40,32,56,25,40,8,32,25,24);
        }
        canvas.restore();
    }
}
