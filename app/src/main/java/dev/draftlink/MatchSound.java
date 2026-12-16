package dev.draftlink;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;

final class MatchSound {
    static boolean enabled(Context context){
        return context.getSharedPreferences("alerts",0).getBoolean("sound",true);
    }
    static void setEnabled(Context context,boolean enabled){
        context.getSharedPreferences("alerts",0).edit().putBoolean("sound",enabled).apply();
    }
    static void play(Context context){
        if(!enabled(context))return;
        AudioManager audio=(AudioManager)context.getSystemService(Context.AUDIO_SERVICE);
        if(audio==null || audio.getRingerMode()!=AudioManager.RINGER_MODE_NORMAL)return;
        try{
            int resource=context.getResources().getIdentifier("match_found","raw",context.getPackageName());
            if(resource==0)return;
            MediaPlayer player=MediaPlayer.create(context.getApplicationContext(),resource,
                new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build(),0);
            if(player==null)return;
            player.setOnCompletionListener(MediaPlayer::release);
            player.setOnErrorListener((p,w,e)->{p.release();return true;});
            player.start();
        }catch(RuntimeException ignored){}
    }
}
