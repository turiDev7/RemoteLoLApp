package dev.draftlink;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;
import java.io.File;

final class UpdateUi {
    private final MainActivity activity;
    private boolean resumed,checking,downloading,requested,manualCheck,settings;
    private Updates.Release pending;
    private Bridge bridge;
    private AlertDialog dialog;
    private String noticeTitle,noticeMessage;
    private boolean devBuild(){return activity.getPackageName().endsWith(".dev");}
    UpdateUi(MainActivity a){activity=a;if(!devBuild())Updates.schedule(a);}
    void start(Intent intent){
        if(devBuild())return;
        boolean update=Updates.UPDATE.equals(intent.getAction());
        check(update,false);
    }
    void resume(){
        resumed=true;
        if(noticeTitle!=null)popup(noticeTitle,noticeMessage);
        if(settings){
            settings=false;
            if(activity.getPackageManager().canRequestPackageInstalls())download();
            else message("Permite instalar actualizaciones desde RemoteQueue para continuar.");
        }else show();
    }
    void pause(){resumed=false;}
    void close(){if(dialog!=null)dialog.dismiss();resumed=false;}
    void check(boolean manual){
        if(devBuild()){
            if(manual)message("Modo desarrollo · Actualiza desde el script local.");
            return;
        }
        check(manual,false);
    }
    void connected(Bridge connection){
        if(devBuild())return;
        bridge=connection;
        Updates.worker.execute(()->{
            Updates.Release release=null;
            try{release=Updates.local(activity,connection);}catch(Exception ignored){}
            Updates.Release result=release;
            activity.runOnUiThread(()->{
                if(bridge!=connection || result==null || downloading || activity.isFinishing() || activity.isDestroyed())return;
                pending=result;
                if(!Updates.dismissed(activity,result.tag)){Updates.notifyUpdate(activity,result);show();}
            });
        });
    }
    void disconnected(){bridge=null;if(pending!=null && pending.bridge!=null)pending=null;}
    private void check(boolean manual,boolean install){
        if(downloading)return;
        requested|=install;
        manualCheck|=manual;
        if(checking)return;
        checking=true;
        Bridge connection=bridge;
        Updates.worker.execute(()->{
            Updates.Release release=null;String error=null;
            try{
                if(connection!=null){
                    try{release=Updates.local(activity,connection);}catch(Exception ignored){}
                }
                if(release==null)release=Updates.latest(activity);
            }catch(Exception e){error=e.getMessage();}
            Updates.Release result=release;String failure=error;
            activity.runOnUiThread(()->{
                checking=false;
                boolean shouldInstall=requested;requested=false;
                boolean showResult=manualCheck;manualCheck=false;
                if(activity.isFinishing() || activity.isDestroyed())return;
                if(failure!=null){
                    if(showResult)popup("No se pudieron consultar las actualizaciones",failure);return;
                }
                pending=result;
                if(result==null){
                    if(showResult)popup("Actualizaciones","No hay una versión publicada más reciente.");return;
                }
                if(!showResult && Updates.dismissed(activity,result.tag))return;
                Updates.notifyUpdate(activity,result);
                if(shouldInstall){begin();return;}
                show();
            });
        });
    }
    private void popup(String title,String message){
        if(activity.isFinishing() || activity.isDestroyed())return;
        if(!resumed){noticeTitle=title;noticeMessage=message;return;}
        noticeTitle=null;noticeMessage=null;
        new AlertDialog.Builder(activity).setTitle(title).setMessage(message)
            .setPositiveButton(Language.t("Cerrar"),null).show();
    }
    private void show(){
        if(!resumed || pending==null || dialog!=null || downloading)return;
        if(Build.VERSION.SDK_INT>=33 && activity.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0 &&
            !activity.getSharedPreferences("updates",0).getBoolean("askedNotifications",false)){
            activity.getSharedPreferences("updates",0).edit().putBoolean("askedNotifications",true).apply();
            activity.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},12);
            return;
        }
        Updates.Release release=pending;
        dialog=new AlertDialog.Builder(activity).setTitle(Language.t("Hay una nueva versión disponible"))
            .setMessage(Language.t("RemoteQueue ")+release.tag)
            .setPositiveButton(Language.t("Actualizar"),(d,w)->begin())
            .setNegativeButton(Language.t("Cancelar"),(d,w)->dismiss(release)).create();
        dialog.setOnCancelListener(d->dismiss(release));
        dialog.setOnDismissListener(d->dialog=null);
        dialog.show();Rift.skin(dialog);
    }
    void permissionResult(){
        if(pending!=null)Updates.notifyUpdate(activity,pending);
        show();
    }
    private void dismiss(Updates.Release release){
        Updates.dismiss(activity,release.tag);pending=null;
    }
    private void begin(){
        if(!activity.getPackageManager().canRequestPackageInstalls()){
            new AlertDialog.Builder(activity).setTitle(Language.t("Permiso de instalación"))
                .setMessage(Language.t("Android necesita que permitas instalar aplicaciones desde RemoteQueue."))
                .setNegativeButton(Language.t("Cancelar"),null).setPositiveButton(Language.t("Abrir ajustes"),(d,w)->{
                    settings=true;
                    activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:"+activity.getPackageName())));
                }).show();
            return;
        }
        download();
    }
    private void download(){
        if(pending==null || downloading)return;
        Updates.Release release=pending;
        downloading=true;message("Descargando y verificando la actualización…");
        Updates.worker.execute(()->{
            try{
                File file=Updates.download(activity,release);
                Updates.install(activity,file);
                activity.runOnUiThread(()->{downloading=false;pending=null;Updates.dismiss(activity,release.tag);});
            }catch(Exception e){
                String error=e.getMessage();
                activity.runOnUiThread(()->{downloading=false;message("No se pudo actualizar: "+error);});
            }
        });
    }
    private void message(String text){Toast.makeText(activity,text,Toast.LENGTH_LONG).show();}
}
