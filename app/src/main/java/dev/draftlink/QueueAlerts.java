package dev.draftlink;

import android.app.*;
import android.content.*;
import android.os.*;
import org.json.JSONObject;

public final class QueueAlerts extends Service {
    static volatile Bridge connection;
    static volatile boolean inApp;
    private static final String STATUS="draftlink-monitor", MATCH="draftlink-match";
    private final Handler timer=new Handler(Looper.getMainLooper());
    private final java.util.concurrent.ExecutorService worker=java.util.concurrent.Executors.newSingleThreadExecutor();
    private NotificationManager notifications;
    private boolean running;
    private int offer;
    private final Runnable tick=this::poll;

    @Override public IBinder onBind(Intent intent){return null;}

    @Override public int onStartCommand(Intent intent,int flags,int startId){
        if(connection==null){stopSelf();return START_NOT_STICKY;}
        notifications=getSystemService(NotificationManager.class);
        notifications.createNotificationChannel(new NotificationChannel(STATUS,"Conexión con el PC",NotificationManager.IMPORTANCE_LOW));
        NotificationChannel matchChannel=new NotificationChannel("riftbeacon-match","Partida encontrada",NotificationManager.IMPORTANCE_HIGH);
        matchChannel.setSound(null,null);
        notifications.createNotificationChannel(matchChannel);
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
        if(inApp){clearOffer();timer.postDelayed(tick,1200);return;}
        worker.execute(()->{
            boolean pending=false;
            try{pending=client.send("readyStatus",null,null).optBoolean("pending");}catch(Exception ignored){}
            boolean match=pending;
            timer.post(()->{
                if(!running || connection!=client)return;
                if(match && !inApp){if(offer==0)showOffer();}
                else clearOffer();
                timer.postDelayed(tick,1200);
            });
        });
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
