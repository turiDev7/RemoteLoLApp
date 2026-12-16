package dev.draftlink;

import android.app.*;
import android.content.*;
import android.os.*;
import org.json.JSONObject;

public final class QueueAlerts extends Service {
    static volatile Bridge connection;
    static volatile boolean inApp;
    private static final String STATUS="draftlink-monitor", CHAMP="riftbeacon-champ";
    private String previousPhase="";
    private volatile boolean accepted;
    private final Handler timer=new Handler(Looper.getMainLooper());
    private final java.util.concurrent.ExecutorService worker=java.util.concurrent.Executors.newSingleThreadExecutor();
    private NotificationManager notifications;
    private boolean running;
    private int offer;
    private final Runnable tick=this::poll;

    @Override public IBinder onBind(Intent intent){return null;}

    static boolean autoAccept(Context context){
        return context.getSharedPreferences("league",0).getBoolean("autoAccept",false);
    }

    static void setAutoAccept(Context context,boolean enabled){
        context.getSharedPreferences("league",0).edit().putBoolean("autoAccept",enabled).apply();
    }

    @Override public int onStartCommand(Intent intent,int flags,int startId){
        if(connection==null){stopSelf();return START_NOT_STICKY;}
        notifications=getSystemService(NotificationManager.class);
        Language.init(this);
        notifications.createNotificationChannel(new NotificationChannel(STATUS,"Conexión con el PC",NotificationManager.IMPORTANCE_LOW));
        NotificationChannel matchChannel=new NotificationChannel("riftbeacon-match","Partida encontrada",NotificationManager.IMPORTANCE_HIGH);
        matchChannel.setSound(null,null);
        notifications.createNotificationChannel(matchChannel);
        notifications.createNotificationChannel(new NotificationChannel(CHAMP,Language.t("Selección de campeón"),NotificationManager.IMPORTANCE_HIGH));
        PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE);
        startForeground(40,new Notification.Builder(this,STATUS).setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle("DraftLink conectado").setContentText("Avisos de partida activos").setContentIntent(open).build());
        if(!running){running=true;timer.post(tick);}
        String action=intent==null?null:intent.getAction();
        if(("accept".equals(action)||"decline".equals(action)) && offer!=0 && intent.getIntExtra("offer",0)==offer){
            clearOffer();
            Bridge client=connection;
            worker.execute(()->{
                try{
                    if(connection!=client)return;
                    JSONObject result=client.send(action,null,"notification");
                    if(result.optBoolean("ok"))return;
                }catch(Exception ignored){}
                timer.post(()->android.widget.Toast.makeText(this,"No se pudo responder a la partida",0).show());
            });
        }
        return START_NOT_STICKY;
    }

    private void poll(){
        Bridge client=connection;
        if(!running || client==null){stopSelf();return;}
        worker.execute(()->{
            JSONObject state=null;
            try{
                state=client.send("readyStatus",null,null);
                if(state.optBoolean("pending") && autoAccept(this) && !accepted && connection==client){
                    JSONObject result=client.send("accept",null,"notification");
                    accepted=result.optBoolean("ok");
                }
            }catch(Exception ignored){}
            JSONObject result=state;
            timer.post(()->{
                if(!running)return;
                if(connection!=client){timer.post(tick);return;}
                if(result!=null && result.has("phase")){
                    String phase=result.optString("phase");
                    if(!phase.equals("ReadyCheck"))accepted=false;
                    if(phase.equals("ChampSelect") && !previousPhase.equals(phase))showChampSelect();
                    previousPhase=phase;
                    if(result.optBoolean("pending") && !inApp && !autoAccept(this)){
                        if(offer==0)showOffer();
                    }else clearOffer();
                }
                timer.postDelayed(tick,1200);
            });
        });
    }

    private void showChampSelect(){
        if(!notifications.areNotificationsEnabled())return;
        PendingIntent open=PendingIntent.getActivity(this,43,new Intent(this,MainActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_IMMUTABLE);
        notifications.notify(43,new Notification.Builder(this,CHAMP)
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setContentTitle(Language.t("Selección de campeón"))
            .setContentText(Language.t("Has entrado en la selección de campeón."))
            .setContentIntent(open).setAutoCancel(true).build());
    }

    private void showOffer(){
        offer=(int)(SystemClock.elapsedRealtime() & 0x7fffffff)+1;
        MatchSound.play(this);
        Notification.Builder alert=new Notification.Builder(this,"riftbeacon-match")
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setContentTitle("¡Partida encontrada!").setContentText("Acepta o rechaza desde aquí")
            .setContentIntent(PendingIntent.getActivity(this,42,new Intent(this,MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_IMMUTABLE))
            .setCategory(Notification.CATEGORY_EVENT).setVisibility(Notification.VISIBILITY_PRIVATE)
            .setOnlyAlertOnce(true);
        for(String action:new String[]{"accept","decline"}){
            Intent command=new Intent(this,QueueAlerts.class).setAction(action).putExtra("offer",offer);
            PendingIntent tap=PendingIntent.getForegroundService(this,offer,command,
                PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
            alert.addAction(new Notification.Action.Builder(null,action.equals("accept")?"Aceptar":"Rechazar",tap).build());
        }
        notifications.notify(41,alert.build());
    }

    private void clearOffer(){offer=0;notifications.cancel(41);}

    @Override public void onDestroy(){
        running=false;
        timer.removeCallbacksAndMessages(null);
        if(notifications!=null)clearOffer();
        worker.shutdownNow();
        super.onDestroy();
    }
}
