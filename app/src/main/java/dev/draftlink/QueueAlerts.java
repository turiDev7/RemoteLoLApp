package dev.draftlink;

import android.app.*;
import android.content.*;
import android.os.*;
import org.json.JSONObject;

public final class QueueAlerts extends Service {
    static volatile Bridge connection;
    static volatile boolean inApp;
    private static final String CHAMP="riftbeacon-champ";
    private static QueueAlerts active;
    private static final java.util.concurrent.ExecutorService offerWorker=java.util.concurrent.Executors.newSingleThreadExecutor();
    private String previousPhase="";
    private Bridge lastClient;
    private boolean found;
    private final Handler timer=new Handler(Looper.getMainLooper());
    private final java.util.concurrent.ExecutorService worker=java.util.concurrent.Executors.newSingleThreadExecutor();
    private NotificationManager notifications;
    private boolean running;
    private int offer;
    private boolean responding;
    private boolean handled;
    private final Runnable tick=this::poll;

    @Override public IBinder onBind(Intent intent){return new Binder();}

    static boolean autoAccept(Context context){
        return context.getSharedPreferences("league",0).getBoolean("autoAccept",false);
    }

    static void setAutoAccept(Context context,boolean enabled){
        context.getSharedPreferences("league",0).edit().putBoolean("autoAccept",enabled).apply();
    }

    private static final Handler autoTimer=new Handler(Looper.getMainLooper());
    private static final java.util.concurrent.ExecutorService autoWorker=java.util.concurrent.Executors.newSingleThreadExecutor();
    private static volatile Bridge modeClient;
    private static volatile boolean modeEnabled;
    private static final java.util.concurrent.atomic.AtomicInteger modeGeneration=new java.util.concurrent.atomic.AtomicInteger();
    private static boolean autoRunning;
    private static int autoAttempts;
    static volatile boolean autoFailed;

    static void syncAutoAccept(boolean enabled){
        int generation=modeGeneration.incrementAndGet();
        Bridge client=connection;
        if(client==null)return;
        syncMode(client,enabled,generation);
    }

    private static void syncMode(Bridge client,boolean enabled,int generation){
        autoWorker.execute(()->{
            if(connection!=client || modeGeneration.get()!=generation || (modeClient==client && modeEnabled==enabled))return;
            try{
                if(client.send("autoAcceptMode",enabled,null).optBoolean("ok")){
                    modeClient=client;modeEnabled=enabled;
                    return;
                }
            }catch(Exception ignored){}
            autoTimer.postDelayed(()->{
                if(connection==client && modeGeneration.get()==generation)syncMode(client,enabled,generation);
            },500);
        });
    }

    static void kickAutoAccept(Context context){
        Context app=context.getApplicationContext();
        autoTimer.post(()->{
            Bridge client=connection;
            if(client==null || !autoAccept(app) || autoRunning)return;
            autoRunning=true;
            autoAttempt(app,client);
        });
    }

    private static void autoAttempt(Context app,Bridge client){
        if(connection!=client || !autoAccept(app)){
            autoRunning=false;autoAttempts=0;autoFailed=false;return;
        }
        autoWorker.execute(()->{
            JSONObject reply=null;
            try{reply=client.send("autoAccept",null,null);}catch(Exception ignored){}
            JSONObject result=reply;
            autoTimer.post(()->{
                if(connection!=client || !autoAccept(app)){
                    autoRunning=false;autoAttempts=0;autoFailed=false;return;
                }
                if(result!=null && !result.has("error")){
                    if(result.optBoolean("accepted")){
                        autoRunning=false;autoAttempts=0;autoFailed=false;notifyAccepted(app);return;
                    }
                    if(!"ReadyCheck".equals(result.optString("phase")) ||
                        (!result.optBoolean("pending") && !result.optBoolean("sent"))){
                        autoRunning=false;autoAttempts=0;autoFailed=false;return;
                    }
                }
                autoAttempts++;
                if(autoAttempts>=6)autoFailed=true;
                autoTimer.postDelayed(()->autoAttempt(app,client),autoFailed?2000:400);
            });
        });
    }

    @Override public void onCreate(){
        super.onCreate();
        active=this;
        notifications=getSystemService(NotificationManager.class);
        Language.init(this);
        notifications.cancel(40);
        notifications.cancel(41);
        notifications.cancel(43);
        notifications.cancel(45);
        ensureChannels(this);
        if(!running){running=true;timer.post(tick);}
    }

    private static void ensureChannels(Context context){
        NotificationManager manager=context.getSystemService(NotificationManager.class);
        NotificationChannel matchChannel=new NotificationChannel("riftbeacon-match",Language.t("Partida encontrada"),NotificationManager.IMPORTANCE_HIGH);
        matchChannel.setSound(null,null);
        manager.createNotificationChannel(matchChannel);
        manager.createNotificationChannel(new NotificationChannel(CHAMP,Language.t("Selección de campeón"),NotificationManager.IMPORTANCE_HIGH));
    }

    static void languageChanged(Context context){
        ensureChannels(context);
        QueueAlerts service=active;
        if(service!=null && service.offer!=0)service.postOffer();
    }

    public static final class OfferReceiver extends BroadcastReceiver {
        @Override public void onReceive(Context context,Intent intent){
            QueueAlerts service=active;
            if(service==null){
                context.getSystemService(NotificationManager.class).cancel(41);
                return;
            }
            service.respond(intent,goAsync());
        }
    }

    private void respond(Intent intent,BroadcastReceiver.PendingResult pending){
        String action=intent==null?null:intent.getAction();
        if(("accept".equals(action)||"decline".equals(action)) && offer!=0 && intent.getIntExtra("offer",0)==offer){
            responding=true;
            clearOffer();
            Bridge client=connection;
            offerWorker.execute(()->{
                boolean success=false;
                try{
                    if(client!=null && connection==client)
                        success=client.send(action,null,"notification").optBoolean("ok");
                }catch(Exception ignored){}finally{
                    boolean result=success;
                    new Handler(Looper.getMainLooper()).post(()->{
                        responding=false;
                        handled=result;
                        if(!running)return;
                        if(result && action.equals("accept"))notifyAccepted(this);
                        else if(result)notice(46,"Partida rechazada","La confirmación se ha enviado.");
                        else notice(46,"No se pudo responder a la partida","");
                    });
                    pending.finish();
                }
            });
        }else pending.finish();
    }

    private void poll(){
        Bridge client=connection;
        if(!running)return;
        if(client==null){lastClient=null;found=false;clearOffer();timer.postDelayed(tick,1200);return;}
        if(lastClient!=client){lastClient=client;found=false;clearOffer();}
        worker.execute(()->{
            JSONObject state=null;
            boolean didAccept=false;
            try{
                state=client.send("readyStatus",null,null);
                didAccept=state.optBoolean("accepted");
            }catch(Exception ignored){}
            JSONObject result=state;
            boolean sent=didAccept;
            timer.post(()->{
                if(!running)return;
                if(connection!=client){timer.post(tick);return;}
                if(result!=null && result.has("phase")){
                    String phase=result.optString("phase");
                    if(result.optBoolean("pending") && autoAccept(this))kickAutoAccept(this);
                    if(!phase.equals("ReadyCheck"))found=false;
                    if(result.optBoolean("pending") && !found){found=true;showFound();}
                    if(sent || result.optBoolean("accepted"))notifyAccepted(this);
                    if(phase.equals("ChampSelect") && !previousPhase.equals(phase))showChampSelect();
                    if(!phase.equals("ChampSelect") && !phase.equals(previousPhase))notifications.cancel(43);
                    previousPhase=phase;
                    if(!result.optBoolean("pending"))handled=false;
                    if(result.optBoolean("pending") && !autoAccept(this) && !responding && !handled){
                        if(offer==0)showOffer();
                    }else clearOffer();
                }
                timer.postDelayed(tick,1200);
            });
        });
    }

    static void notifyAccepted(Context context){
        QueueAlerts service=active;
        if(service==null){
            NotificationManager manager=context.getSystemService(NotificationManager.class);
            manager.cancel(41);
            manager.cancel(45);
            return;
        }
        service.handled=true;
        service.clearOffer();
        service.notifications.cancel(45);
    }

    private void notice(int id,String title,String message){
        if(!notifications.areNotificationsEnabled())return;
        notifications.notify(id,new Notification.Builder(this,"riftbeacon-match")
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setContentTitle(Language.t(title)).setContentText(Language.t(message))
            .setAutoCancel(true).setOnlyAlertOnce(true).build());
    }

    private void showFound(){
        MatchSound.play(this);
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
        if(!notifications.areNotificationsEnabled())return;
        offer=(int)(SystemClock.elapsedRealtime() & 0x7fffffff)+1;
        postOffer();
    }

    private void postOffer(){
        if(!notifications.areNotificationsEnabled())return;
        Notification.Builder alert=new Notification.Builder(this,"riftbeacon-match")
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setContentTitle(Language.t("¡Partida encontrada!")).setContentText(Language.t("Acepta o rechaza desde aquí"))
            .setContentIntent(PendingIntent.getActivity(this,42,new Intent(this,MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_IMMUTABLE))
            .setCategory(Notification.CATEGORY_EVENT).setVisibility(Notification.VISIBILITY_PRIVATE)
            .setOnlyAlertOnce(true);
        for(String action:new String[]{"accept","decline"}){
            Intent command=new Intent(this,OfferReceiver.class).setAction(action).putExtra("offer",offer);
            PendingIntent tap=PendingIntent.getBroadcast(this,offer,command,
                PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
            alert.addAction(new Notification.Action.Builder(null,Language.t(action.equals("accept")?"Aceptar":"Rechazar"),tap).build());
        }
        notifications.notify(41,alert.build());
    }

    private void clearOffer(){offer=0;notifications.cancel(41);}

    @Override public void onDestroy(){
        running=false;
        if(active==this)active=null;
        timer.removeCallbacksAndMessages(null);
        if(notifications!=null)clearOffer();
        if(notifications!=null)notifications.cancel(43);
        worker.shutdownNow();
        super.onDestroy();
    }
}
