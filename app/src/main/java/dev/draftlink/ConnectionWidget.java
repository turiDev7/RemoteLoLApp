package dev.draftlink;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.RemoteViews;
import java.util.Date;
import static dev.draftlink.ConnectionPolicy.State;

public final class ConnectionWidget extends AppWidgetProvider {
    static final String DIAGNOSTICS="dev.draftlink.DIAGNOSTICS";
    static String label(State state){
        switch(state){
            case CONNECTED:return Language.t("Conectado");
            case CHECKING:return Language.t("Comprobando…");
            case NO_NETWORK:return Language.t("Sin red");
            case UNREACHABLE:return Language.t("PC sin respuesta");
            case REVOKED:return Language.t("Vinculación caducada");
            case DEMO:return Language.t("Demo local");
            case IDLE:return Language.t("Sin conexión activa");
            default:return Language.t("Sin vincular");
        }
    }
    static String time(Context context,long stamp){
        return stamp<=0?Language.t("Sin verificar"):DateFormat.getTimeFormat(context).format(new Date(stamp));
    }
    static void updateAll(Context context){
        AppWidgetManager manager=AppWidgetManager.getInstance(context);
        for(int id:manager.getAppWidgetIds(new ComponentName(context,ConnectionWidget.class)))update(context,manager,id);
    }
    private static void update(Context context,AppWidgetManager manager,int id){
        Language.init(context);
        Bundle options=manager.getAppWidgetOptions(id);
        int width=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,110);
        int height=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,48);
        boolean expanded=width>=220 && height>=100;
        RemoteViews view=new RemoteViews(context.getPackageName(),expanded?R.layout.connection_widget_expanded:R.layout.connection_widget_compact);
        State state=ConnectionMonitor.state();
        if(!expanded && width<160)view.setTextViewText(R.id.widget_title,"RQ");
        String status=state==State.CONNECTED?Language.t("Verificado")+" "+time(context,ConnectionMonitor.verifiedAt()):label(state);
        view.setTextViewText(R.id.widget_status,status);
        if(expanded){
            view.setTextViewText(R.id.widget_detail,Language.t("Última verificación")+" · "+time(context,ConnectionMonitor.verifiedAt()));
            view.setTextViewText(R.id.widget_diagnostics,Language.t("Diagnóstico de conexión"));
        }
        view.setContentDescription(R.id.widget_diagnostics,Language.t("Diagnóstico de conexión"));
        Intent open=new Intent(context,MainActivity.class).setAction(Intent.ACTION_MAIN)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
        Intent diagnostics=new Intent(open).setAction(DIAGNOSTICS);
        view.setOnClickPendingIntent(R.id.widget_root,PendingIntent.getActivity(context,id,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
        view.setOnClickPendingIntent(R.id.widget_diagnostics,PendingIntent.getActivity(context,id,diagnostics,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
        manager.updateAppWidget(id,view);
    }
    @Override public void onUpdate(Context context,AppWidgetManager manager,int[] ids){
        for(int id:ids)update(context,manager,id);
    }
    @Override public void onAppWidgetOptionsChanged(Context context,AppWidgetManager manager,int id,Bundle options){
        update(context,manager,id);
    }
}
