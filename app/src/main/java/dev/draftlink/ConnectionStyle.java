package dev.draftlink;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.Drawable;

final class ConnectionStyle {
    static Drawable background(Context context,boolean accent){
        float density=context.getResources().getDisplayMetrics().density;
        GradientDrawable face=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            accent?new int[]{0xff086069,0xff07333d}:new int[]{0xff102733,0xff081923});
        face.setCornerRadius(14*density);
        face.setStroke(Math.max(1,Math.round(density)),accent?Rift.GOLD:0xffa78a51);
        return new RippleDrawable(ColorStateList.valueOf(0x4464e0e5),face,null);
    }
}
