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
    private Demo demo;
    private JSONObject catalog;
    private JSONObject latest;
    private int selected, selectedAction=-1;
    private final int[] spells={4,14};
    private boolean busy, visible;
    private String previous = "";
    private int generation;
    private final Runnable poll = () -> request("state", null, null);

    public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xff142e3d,0xff0a1422,0xff080e19}));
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
        label("◆   D R A F T L I N K     /     02", 13, 0xff62e3cd);
        status = label("", 34, 0xffffe2a8);
        status.setTypeface(android.graphics.Typeface.SERIF,1);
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
    private void button(String title, Runnable fn) {
        Button b = new Button(this);
        b.setText(title);
        b.setAllCaps(false);
        b.setTextColor(0xff76efda);
        GradientDrawable bg = new GradientDrawable();
        boolean accent=title.startsWith("Escanear") || title.equals("Buscar partida") || title.equals("Aceptar") || title.startsWith("Elegir campeón");
        bg.setColor(accent?0xff67e5ce:0xff162c40);
        bg.setStroke(dp(1),accent?0xff67e5ce:0xff2b485e);
        if(accent)b.setTextColor(0xff082532);
        b.setMinHeight(dp(54));
        b.setTextSize(16);
        bg.setCornerRadius(dp(14));
        b.setBackground(bg);
        b.setOnClickListener(v -> fn.run());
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
        Bridge closing=bridge;
        if(closing!=null)worker.execute(()->{
            try{closing.send("disconnect",null,null);}catch(Exception ignored){}
        });
        bridge = null;
        demo=null;
        ((TextView)panel.getChildAt(0)).setText("◆   D R A F T L I N K     /     02");
        catalog=null; latest=null; selected=0;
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
        button("Probar sin PC",()->{
            if(busy)return;
            try(java.io.BufferedReader reader=new java.io.BufferedReader(new java.io.InputStreamReader(getAssets().open("demo.json"),"UTF-8"))){
                demo=new Demo(reader.readLine());
                ((TextView)panel.getChildAt(0)).setText("◆   D R A F T L I N K     /     DEMO");
                poll.run();
            }catch(Exception e){info.setText("No se pudo cargar la demo.");}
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
        if (bridge == null && demo == null) return;
        if (busy) {
            if (!action.equals("state")) info.setText("Espera un instante y vuelve a pulsar.");
            return;
        }
        busy = true;
        timer.removeCallbacks(poll);
        int session = generation;
        Bridge client = bridge;
        Demo preview=demo;
        boolean read = action.equals("state");
        boolean query=action.equals("catalog") || action.equals("pages") || action.equals("friends");
        if (!read) info.setText(query?"Cargando…":"Enviando…");
        worker.execute(() -> {
            JSONObject result;
            try { result = preview==null?client.send(action,a,b):preview.send(action,a,b); }
            catch (Exception e) { result = null; }
            JSONObject data = result;
            runOnUiThread(() -> {
                if (session != generation) return;
                busy = false;
                if (data == null || data.has("error")) {
                    info.setText(data == null ? "Sin respuesta. Comprueba el PC y la red." : data.optString("error"));
                    if (read) {
                        previous = "";
                        status.setText("Esperando a League");
                        clear();
                        button("Desconectar",this::pairing);
                    }
                } else if(query){
                    info.setText("");
                    if(action.equals("catalog")){
                        catalog=data;
                        if(latest!=null)render(latest);
                    } else if(action.equals("friends")){
                        JSONArray list=data.optJSONArray("friends");
                        if(list==null || list.length()==0) info.setText("No hay amigos disponibles.");
                        else Picker.show(this,"Invitar a la sala",list,false,f->request("invite",f.optString("id"),null));
                    } else pages(data.optJSONArray("pages"));
                } else if (read) {
                    if (!previous.equals(data.toString())) {
                        previous = data.toString();
                        info.setText("");
                        latest=data;
                        render(data);
                        if(data.optString("phase").equals("ChampSelect") && catalog==null){
                            request("catalog",null,null);
                            return;
                        }
                    }
                } else info.setText(demo==null?"Acción enviada":"Demo · Acción simulada");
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
                button("Invitar a un amigo", () -> request("friends",null,null));
                section("Posición principal y secundaria");
                String[] roles = {"TOP","JUNGLE","MIDDLE","BOTTOM","UTILITY","FILL"};
                String[] positions={"Superior","Jungla","Central","Inferior","Apoyo","Relleno"};
                Spinner first = options(positions), second = options(positions);
                second.setSelection(1);
                button("Guardar posiciones", () -> request("roles",roles[first.getSelectedItemPosition()],roles[second.getSelectedItemPosition()]));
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
        section(demo==null?"Sesión local":"Demostración sin conexión al juego");
        button(demo==null?"Desconectar":"Salir de la demo",this::pairing);
    }

    private void draft(JSONObject state) {
        String turn=state.optString("turn");
        int id=state.optInt("actionId");
        if(catalog==null){
            button("Cargar campeones y runas",()->request("catalog",null,null));
            return;
        }
        JSONArray champs=catalog.optJSONArray("champions");
        if(id!=selectedAction){ selected=0;selectedAction=id; }
        if(turn.equals("ban") || turn.equals("pick")){
            section(turn.equals("ban")?"Tu veto":"Tu elección");
            button(selected==0?"Elegir campeón":"Cambiar · "+Picker.name(champs,selected),()->
                Picker.show(this,"Campeones",champs,true,c->{
                    if(latest!=null && latest.optInt("actionId")==id && turn.equals(latest.optString("turn"))){
                        selected=c.optInt("id");
                        render(latest);
                    }
                }));
            if(selected!=0){
                int champion=selected;
                if(turn.equals("pick"))button("Preseleccionar",()->request("hover",champion,id));
                String title=(turn.equals("ban")?"Vetar ":"Fijar ")+Picker.name(champs,champion);
                button(title,()->new AlertDialog.Builder(this).setTitle("¿"+title+"?")
                    .setPositiveButton("Confirmar",(d,i)->request(turn,champion,id)).setNegativeButton("Volver",null).show());
            }
        } else section("Esperando tu turno");
        section("Hechizos de invocador");
        JSONArray choices=catalog.optJSONArray("spells");
        for(int i=0;i<2;i++){
            int index=i;
            button((i==0?"D    ·    ":"F    ·    ")+Picker.name(choices,spells[i]),()->
                Picker.show(this,"Cambiar hechizo",choices,false,item->{
                    spells[index]=item.optInt("id");
                    if(latest!=null)render(latest);
                }));
        }
        button("Aplicar hechizos",()->{
            if(spells[0]==spells[1]) info.setText("Elige dos hechizos diferentes.");
            else request("spells",spells[0],spells[1]);
        });
        button("Páginas y editor de runas",()->request("pages",null,null));
        section("Tu equipo");
        JSONArray team=state.optJSONArray("team");
        for(int i=0;team!=null && i<team.length();i++){
            JSONObject p=team.optJSONObject(i);
            label((p.optInt("cellId")+1)+"   "+p.optString("assignedPosition")+"   ·   "+
                Picker.name(champs,p.optInt("championId")),16,0xffd2deea);
        }
        swaps(state,"positionSwaps","position","Intercambiar posición");
        swaps(state,"pickOrderSwaps","order","Intercambiar orden");
    }
    private void pages(JSONArray list){
        if(list==null || list.length()==0){info.setText("Sin páginas disponibles.");return;}
        Picker.show(this,"Runas",list,false,p->{
            int id=p.optInt("id");
            AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle(p.optString("name"))
                .setPositiveButton("Activar",(d,i)->request("runes",id,null)).setNegativeButton("Cancelar",null);
            if(p.optBoolean("editable"))dialog.setNeutralButton("Editar",(d,i)->
                new Runes(this,catalog,p,build->request("savePage",id,build)));
            dialog.show();
        });
    }
    private void swaps(JSONObject state,String key,String action,String title) {
        JSONArray list=state.optJSONArray(key);
        if(list==null || list.length()==0)return;
        section(title);
        for(int i=0;i<list.length();i++){
            JSONObject swap=list.optJSONObject(i);
            int id=swap.optInt("id");
            String[] options={"Solicitar","Aceptar","Rechazar"};
            button("Jugador "+(swap.optInt("cellId")+1)+" · "+swap.optString("state"),()->
                new AlertDialog.Builder(this).setTitle(title).setItems(options,(d,index)->
                    request(action,id,new String[]{"request","accept","decline"}[index])).show());
        }
    }
}
