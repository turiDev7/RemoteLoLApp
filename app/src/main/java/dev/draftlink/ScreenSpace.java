package dev.draftlink;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

final class ScreenSpace {
    private ScreenSpace() {}

    // Measure the content already placed above a grid against the visible viewport.
    static int remaining(LinearLayout panel, ScrollView viewport, int fallbackDp) {
        float density=panel.getResources().getDisplayMetrics().density;
        int height=viewport.getHeight()>0?viewport.getHeight():Math.round(fallbackDp*density);
        int width=panel.getWidth()>0?panel.getWidth():panel.getResources().getDisplayMetrics().widthPixels;
        width=Math.max(1,width-panel.getPaddingLeft()-panel.getPaddingRight());
        int used=panel.getPaddingTop()+panel.getPaddingBottom();
        for(int i=0;i<panel.getChildCount();i++){
            View child=panel.getChildAt(i);
            if(child.getVisibility()==View.GONE)continue;
            ViewGroup.LayoutParams lp=child.getLayoutParams();
            if(lp!=null && lp.height>=0)used+=lp.height;
            else {
                child.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
                used+=child.getMeasuredHeight();
            }
            if(lp instanceof ViewGroup.MarginLayoutParams){
                ViewGroup.MarginLayoutParams margins=(ViewGroup.MarginLayoutParams)lp;
                used+=margins.topMargin+margins.bottomMargin;
            }
        }
        return Math.max(0,height-used);
    }
}
