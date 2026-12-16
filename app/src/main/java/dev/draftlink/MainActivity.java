package dev.draftlink;

import android.app.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import org.json.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler timer = new Handler(Looper.getMainLooper());
    private LinearLayout panel;
    private TextView status, info;
    private Bridge bridge;
    private boolean busy, visible;
    private String previous = "";
    private int generation;
    private final Runnable poll = () -> request("state", null, null);

    public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xff0a1322);
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(22), dp(28), dp(22), dp(36));
        scroll.addView(panel);
        scroll.setOnApplyWindowInsetsListener((v,i) -> {
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        setContentView(scroll);
        label("D R A F T L I N K    /    01", 13, 0xff62e3cd);
        status = label("", 29, 0xffffffff);
        info = label("", 15, 0xffffce89);
        pairing();
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private void add(View v) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
        lp.bottomMargin = dp(10);
        panel.addView(v, lp);
    }
    private TextView label(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        add(t);
        return t;
    }
    private void section(String s) { label(s,18,0xffa9c5e1).setPadding(0,dp(14),0,0); }
    private EditText field(String s, boolean secret) {
        EditText e = new EditText(this);
        e.setHint(s);
        e.setSaveEnabled(false);
        e.setInputType(secret ? 129 : 2);
        e.setSingleLine();
        add(e);
        return e;
    }
    private long number(EditText e) { return Long.parseLong(e.getText().toString()); }
    private void button(String title, Runnable fn) {
        Button b = new Button(this);
        b.setText(title);
        b.setAllCaps(false);
        b.setTextColor(0xff76efda);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xff183047);
        bg.setCornerRadius(dp(14));
        b.setBackground(bg);
        b.setOnClickListener(v -> {
            try { fn.run(); }
            catch (NumberFormatException ex) { info.setText("Introduce los ID numéricos."); }
        });
        add(b);
    }
    private Spinner options(String... names) {
        Spinner s = new Spinner(this);
        s.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));
        s.setMinimumHeight(dp(48));
        add(s);
        return s;
    }
    private void clear() { panel.removeViews(3,panel.getChildCount()-3); }
    private void pairing() {
        generation++;
        timer.removeCallbacks(poll);
        bridge = null;
        busy = false;
        previous = "";
        clear();
        status.setText("Conecta tu PC");
        info.setText("");
        section("Haz doble clic en la D de la bandeja de Windows. Usa la misma red que tu PC.");
        button("Escanear código QR", () -> {
            if (checkSelfPermission(android.Manifest.permission.CAMERA)!=0)
                requestPermissions(new String[]{android.Manifest.permission.CAMERA},7);
            else scan();
        });
        section("O introduce el PIN de 8 cifras");
        EditText code = field("0000 0000",false);
        code.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(8)});
        code.setTextSize(28);
        code.setLetterSpacing(0.18f);
        code.setGravity(Gravity.CENTER);
        button("Conectar con PIN", () -> {
            String pin=code.getText().toString();
            if(pin.length()!=8) {info.setText("Faltan cifras del PIN");return;}
            code.setText("");
            connect(pin);
        });
    }
    private void scan(){startActivityForResult(new android.content.Intent(this,Scanner.class),8);}
    public void onRequestPermissionsResult(int n,String[] p,int[] grants){
        super.onRequestPermissionsResult(n,p,grants);
        if(n==7 && grants.length>0 && grants[0]==0) scan();
        else info.setText("Puedes usar el PIN sin dar acceso a la cámara.");
    }
    protected void onActivityResult(int n,int result,android.content.Intent data){
        super.onActivityResult(n,result,data);
        if(n==8 && result==RESULT_OK && data!=null) connect(data.getStringExtra("code"));
    }
    private void connect(String code){
        if(busy || code==null) return;
        busy=true;
        info.setText("Buscando el PC…");
        int session=generation;
        worker.execute(()->{
            Bridge candidate;
            try {candidate=code.length()==8?Bridge.discover(code):new Bridge(code).claim();}
            catch(Exception e){candidate=null;}
            Bridge result=candidate;
            runOnUiThread(()->{
                if(session!=generation)return;
                busy=false;
                if(result==null){info.setText("Comprueba la red y los códigos. Si el PIN falla, prueba el QR.");return;}
                bridge=result;
                clear();
                status.setText("PC conectado");
                info.setText("");
                button("Desconectar",this::pairing);
                poll.run();
            });
        });
    }
    public void onResume() { super.onResume(); visible=true; poll.run(); }
    public void onPause() { visible=false; timer.removeCallbacks(poll); super.onPause(); }
    public void onDestroy() { generation++; worker.shutdownNow(); super.onDestroy(); }

    private void request(String action, Object a, Object b) {
        if (bridge == null) return;
        if (busy) {
            if (!action.equals("state")) info.setText("Espera un instante y vuelve a pulsar.");
            return;
        }
        busy = true;
        timer.removeCallbacks(poll);
        int session = generation;
        Bridge client = bridge;
        boolean read = action.equals("state");
        if (!read) info.setText("Enviando…");
        worker.execute(() -> {
            JSONObject result;
            try { result = client.send(action,a,b); }
            catch (Exception e) { result = null; }
            JSONObject data = result;
            runOnUiThread(() -> {
                if (session != generation) return;
                busy = false;
                if (data == null || data.has("error")) {
                    info.setText(data == null ? "Sin respuesta. Comprueba el PC y la red." : data.optString("error"));
                    if (read) {
                        previous = "";
                        status.setText("Sin conexión");
                        clear();
                        button("Desconectar",this::pairing);
                    }
                } else if (read) {
                    if (!previous.equals(data.toString())) {
                        previous = data.toString();
                        info.setText("");
                        render(data);
                    }
                } else info.setText("Acción enviada");
                if (visible) timer.postDelayed(poll,read ? 1600 : 150);
            });
        });
    }

    private void render(JSONObject state) {
        clear();
        String phase = state.optString("phase");
        status.setText(phase);
        switch (phase) {
            case "Lobby":
                status.setText("Sala");
                button("Buscar partida", () -> request("search",null,null));
                EditText friend = field("ID de invocador",false);
                button("Invitar", () -> request("invite",number(friend),null));
                section("Posición principal y secundaria");
                String[] roles = {"TOP","JUNGLE","MIDDLE","BOTTOM","UTILITY","FILL"};
                Spinner first = options(roles), second = options(roles);
                second.setSelection(1);
                button("Guardar posiciones", () -> request("roles",first.getSelectedItem(),second.getSelectedItem()));
                // Mode changes are also available from an existing lobby.
            case "None":
                if (phase.equals("None")) status.setText("Jugar");
                section("Modo de juego");
                Spinner mode = options("Normal · Reclutamiento","Clasificatoria · Solo/Dúo","Clasificatoria · Flexible","ARAM");
                button("Crear sala", () -> request("lobby",new int[]{400,420,440,450}[mode.getSelectedItemPosition()],null));
                break;
            case "Matchmaking":
                status.setText("Buscando partida");
                button("Cancelar búsqueda", () -> request("cancel",null,null));
                break;
            case "ReadyCheck":
                status.setText("¡Partida encontrada!");
                button("Aceptar", () -> request("accept",null,null));
                button("Rechazar", () -> request("decline",null,null));
                break;
            case "ChampSelect":
                status.setText("Selección");
                draft(state);
                break;
            default: section("Esperando al cliente de League…");
        }
        section("Sesión local");
        button("Desconectar",this::pairing);
    }

    private void draft(JSONObject state) {
        String turn = state.optString("turn");
        int id = state.optInt("actionId");
        if (turn.equals("ban") || turn.equals("pick")) {
            section(turn.equals("ban") ? "Tu veto" : "Tu elección");
            EditText champ = field("ID del campeón",false);
            if (turn.equals("pick")) button("Preseleccionar", () -> request("hover",number(champ),id));
            button(turn.equals("ban") ? "Confirmar veto" : "Fijar campeón", () -> request(turn,number(champ),id));
        } else section("Esperando tu turno");
        section("Equipo · posición · campeón");
        rows(state.optJSONArray("team"));
        section("Hechizos de invocador");
        EditText one = field("Primer ID",false), two = field("Segundo ID",false);
        button("Cambiar hechizos", () -> request("spells",number(one),number(two)));
        EditText page = field("ID de página de runas",false);
        button("Activar página", () -> request("runes",number(page),null));
        swaps(state,"positionSwaps","position","Posición");
        swaps(state,"pickOrderSwaps","order","Orden de elección");
    }
    private void rows(JSONArray list) {
        for (int i=0;list!=null && i<list.length();i++) label(list.optString(i),16,0xffd2deea);
    }
    private void swaps(JSONObject state,String key,String action,String title) {
        JSONArray list = state.optJSONArray(key);
        if (list==null || list.length()==0) return;
        section(title + " · ID, jugador y estado");
        rows(list);
        EditText swap = field("ID del intercambio",false);
        Spinner op = options("Solicitar","Aceptar","Rechazar");
        button("Enviar respuesta", () -> request(action,number(swap),
            new String[]{"request","accept","decline"}[op.getSelectedItemPosition()]));
    }
}
