package dev.draftlink;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.Gravity;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

final class AppHeader extends LinearLayout {
    private final ImageButton github;
    private final LinearLayout githubLink;
    private final TextView githubName;
    private final LinearLayout brand;
    private final TextView title;
    private final android.view.View flag;
    private final Paint framePaint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean compact;
    AppHeader(Context context,Runnable languageChanged){
        this(context,languageChanged,false);
    }
    AppHeader(Context context,Runnable languageChanged,boolean tactical){
        super(context);
        setGravity(Gravity.CENTER_VERTICAL);
        setPadding(dp(16),dp(10),dp(16),dp(8));
        setBackgroundColor(Rift.INK);
        github=new ImageButton(context);
        github.setImageResource(R.drawable.ic_github);
        github.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        github.setPadding(0,0,0,0);
        github.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        github.setContentDescription("GitHub · turiDev7");
        github.setClickable(false);github.setFocusable(false);
        githubLink=new LinearLayout(context);
        githubLink.setOrientation(VERTICAL);githubLink.setGravity(Gravity.CENTER);
        githubLink.setContentDescription("GitHub · turiDev7");
        githubLink.setFocusable(true);
        githubLink.setOnClickListener(v->{
            try{
                context.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.github.com/turidev7")));
            }catch(android.content.ActivityNotFoundException e){
                Toast.makeText(context,Language.t("No se pudo abrir GitHub."),Toast.LENGTH_SHORT).show();
            }
        });
        githubLink.addView(github,dp(27),dp(26));
        githubName=Rift.text(context,"turiDev7",10,Rift.GOLD);
        githubName.setGravity(Gravity.CENTER);
        android.graphics.drawable.GradientDrawable badge=new android.graphics.drawable.GradientDrawable();
        badge.setColor(0x33101e27);badge.setCornerRadius(dp(12));
        badge.setStroke(Math.max(1,dp(1)),Rift.GOLD);
        githubName.setBackground(badge);
        githubLink.addView(githubName,dp(56),dp(16));
        flag=Language.flagButton(context,languageChanged);
        addView(flag,dp(60),dp(38));
        addView(new MenuAccent(context,Rift.GOLD,false),new LayoutParams(0,dp(8),1));
        brand=new LinearLayout(context);
        brand.setOrientation(VERTICAL);brand.setGravity(Gravity.CENTER);
        brand.addView(new MenuAccent(context,Rift.BLUE,true),dp(20),dp(20));
        title=Rift.text(context,"RemoteQueue",21,Rift.GOLD);
        title.setLetterSpacing(.02f);title.setGravity(Gravity.CENTER);
        title.setPadding(dp(3),0,dp(3),0);brand.addView(title,-2,-2);
        addView(brand,-2,-2);
        addView(new MenuAccent(context,Rift.GOLD,false),new LayoutParams(0,dp(8),1));
        addView(githubLink,dp(60),dp(48));
    }
    void setCompact(boolean value){
        if(compact==value)return;
        compact=value;
        setPadding(dp(16),dp(value?3:10),dp(16),dp(value?3:8));
        githubLink.getLayoutParams().width=dp(value?48:60);
        githubLink.getLayoutParams().height=dp(value?34:48);
        github.getLayoutParams().width=dp(value?20:27);
        github.getLayoutParams().height=dp(value?18:26);
        githubName.getLayoutParams().width=dp(value?46:56);
        githubName.getLayoutParams().height=dp(value?14:16);
        githubName.setTextSize(value?8:10);
        brand.getChildAt(0).getLayoutParams().width=dp(value?12:20);
        brand.getChildAt(0).getLayoutParams().height=dp(value?12:20);
        title.setTextSize(value?17:21);
        flag.getLayoutParams().width=dp(value?48:60);
        flag.getLayoutParams().height=dp(value?32:38);
        requestLayout();
    }
    @Override protected void dispatchDraw(Canvas canvas){
        super.dispatchDraw(canvas);
        float w=getWidth(),h=getHeight(),in=dp(3),corner=dp(7);
        if(w<=2*(in+corner) || h<=2*(in+corner))return;
        Path p=new Path();
        p.moveTo(in+corner,in);p.lineTo(w-in-corner,in);
        p.quadTo(w-in-corner,in+corner,w-in,in+corner);
        p.lineTo(w-in,h-in-corner);p.quadTo(w-in-corner,h-in-corner,w-in-corner,h-in);
        p.lineTo(w/2+dp(8),h-in);p.lineTo(w/2,h-in+dp(2));p.lineTo(w/2-dp(8),h-in);
        p.lineTo(in+corner,h-in);p.quadTo(in+corner,h-in-corner,in,h-in-corner);
        p.lineTo(in,in+corner);p.quadTo(in+corner,in+corner,in+corner,in);p.close();
        framePaint.setColor(0xffa88955);
        framePaint.setStyle(Paint.Style.STROKE);framePaint.setStrokeWidth(Math.max(1,dp(1)));
        canvas.drawPath(p,framePaint);
    }
    private int dp(int value){return Math.round(value*getResources().getDisplayMetrics().density);}
}
