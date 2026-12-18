package dev.draftlink;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.Gravity;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

final class AppHeader extends LinearLayout {
    private final ImageButton github;
    private final LinearLayout brand;
    private final TextView title;
    private final android.view.View flag;
    private boolean compact;
    AppHeader(Context context,Runnable languageChanged){
        this(context,languageChanged,false);
    }
    AppHeader(Context context,Runnable languageChanged,boolean tactical){
        super(context);
        setGravity(Gravity.CENTER_VERTICAL);
        setPadding(dp(16),dp(10),dp(16),dp(8));
        setBackgroundColor(tactical?ValorantStyle.BASE:Rift.INK);
        github=new ImageButton(context);
        github.setImageResource(R.drawable.ic_github);
        github.setScaleType(android.widget.ImageView.ScaleType.CENTER);
        github.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        github.setContentDescription("GitHub · turidev7");
        github.setOnClickListener(v->{
            try{
                context.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.github.com/turidev7")));
            }catch(android.content.ActivityNotFoundException e){
                Toast.makeText(context,Language.t("No se pudo abrir GitHub."),Toast.LENGTH_SHORT).show();
            }
        });
        addView(github,dp(48),dp(48));
        addView(new MenuAccent(context,tactical?ValorantStyle.RED:Rift.GOLD,false),new LayoutParams(0,dp(8),1));
        brand=new LinearLayout(context);
        brand.setOrientation(VERTICAL);brand.setGravity(Gravity.CENTER);
        if(tactical){
            android.widget.ImageView logo=new android.widget.ImageView(context);
            logo.setImageResource(R.drawable.riftbeacon);
            logo.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
            brand.addView(logo,dp(26),dp(26));
        }else brand.addView(new MenuAccent(context,Rift.BLUE,true),dp(20),dp(20));
        title=Rift.text(context,"REMOTEQUEUE",21,tactical?ValorantStyle.WHITE:Rift.GOLD);
        if(tactical)title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setLetterSpacing(.10f);title.setGravity(Gravity.CENTER);
        title.setPadding(dp(3),0,dp(3),0);brand.addView(title,-2,-2);
        addView(brand,-2,-2);
        addView(new MenuAccent(context,tactical?ValorantStyle.RED:Rift.GOLD,false),new LayoutParams(0,dp(8),1));
        flag=Language.flagButton(context,languageChanged);
        addView(flag,dp(48),dp(38));
    }
    void setCompact(boolean value){
        if(compact==value)return;
        compact=value;
        setPadding(dp(16),dp(value?3:10),dp(16),dp(value?3:8));
        github.getLayoutParams().width=dp(value?40:48);
        github.getLayoutParams().height=dp(value?36:48);
        brand.getChildAt(0).getLayoutParams().width=dp(value?12:20);
        brand.getChildAt(0).getLayoutParams().height=dp(value?12:20);
        title.setTextSize(value?17:21);
        flag.getLayoutParams().width=dp(value?40:48);
        flag.getLayoutParams().height=dp(value?32:38);
        requestLayout();
    }
    private int dp(int value){return Math.round(value*getResources().getDisplayMetrics().density);}
}
