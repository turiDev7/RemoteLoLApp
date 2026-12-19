package dev.draftlink;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

final class ConnectionDiagnostics {
    private static String advice(ConnectionPolicy.State state){
        switch(state){
            case CONNECTED:return Language.t("El puente del PC responde correctamente.");
            case NO_NETWORK:return Language.t("Conecta el móvil a la red local del PC.");
            case UNREACHABLE:return Language.t("Comprueba que RemoteQueue esté abierto en el PC y que ambos estén en la misma red.");
            case REVOKED:return Language.t("El PC renovó sus códigos. Vincula el móvil de nuevo.");
            case DEMO:return Language.t("La demo funciona localmente sin conexión al PC.");
            case UNPAIRED:return Language.t("Vincula el móvil mediante QR o PIN.");
            case IDLE:return Language.t("Conecta al último PC guardado para comprobarlo.");
            default:return Language.t("Buscando el PC guardado…");
        }
    }
    static void show(Activity activity,boolean demo,Runnable retry){
        ScrollView scroll=new ScrollView(activity);
        LinearLayout content=new LinearLayout(activity);content.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(20*activity.getResources().getDisplayMetrics().density);
        content.setPadding(pad,pad/2,pad,pad/2);scroll.addView(content);
        TextView status=Rift.text(activity,"",18,Rift.GOLD);content.addView(status);
        TextView help=Rift.text(activity,"",15,Rift.IVORY);content.addView(help);
        TextView time=Rift.text(activity,"",13,Rift.IVORY);content.addView(time);
        Handler handler=new Handler(Looper.getMainLooper());
        Runnable refresh=new Runnable(){public void run(){
            ConnectionPolicy.State state=demo?ConnectionPolicy.State.DEMO:ConnectionMonitor.state();
            status.setText(ConnectionWidget.label(state));help.setText(advice(state));
            time.setText(Language.t("Última verificación")+" · "+ConnectionWidget.time(activity,ConnectionMonitor.verifiedAt()));
            handler.postDelayed(this,1000);
        }};
        AlertDialog dialog=new AlertDialog.Builder(activity).setTitle(Language.t("Diagnóstico de conexión"))
            .setView(scroll).setNegativeButton(Language.t("Cerrar"),null)
            .setPositiveButton(Language.t("Comprobar de nuevo"),(d,w)->{if(!demo)retry.run();show(activity,demo,retry);}).create();
        dialog.setOnDismissListener(d->handler.removeCallbacks(refresh));
        dialog.show();refresh.run();
        int width=activity.getResources().getDisplayMetrics().widthPixels;
        dialog.getWindow().setLayout(Math.min((int)(480*activity.getResources().getDisplayMetrics().density),(int)(width*.92f)),ViewGroup.LayoutParams.WRAP_CONTENT);
    }
    private ConnectionDiagnostics(){}
}
