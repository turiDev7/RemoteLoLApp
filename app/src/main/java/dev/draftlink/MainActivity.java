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
    private LinearLayout panel,dock;
    private final java.util.ArrayDeque<Runnable> waiting=new java.util.ArrayDeque<>();
    private TextView status, info;
    private Bridge bridge;
    private Demo demo;
    private JSONObject catalog;
    private JSONObject latest,artwork;
    private boolean busy, visible;
    private String previous = "";
    private int generation,mode=1;
    private long queueStart;
    private AlertDialog ready;
    private String currentPhase="";
    private final int[] queues={480,400,420,440,4310,2400,450,1750,-1};
    private final String[] modes={"Swiftplay","Draft Pick","Ranked Solo/Duo","Ranked Flex","Classic 5v5","ARAM: Mayhem","ARAM","Arena 3x6","Practice Tool"};
    private final String[] categories={"Summoner’s Rift · 5v5","Classic Rift","ARAM","Arena","Entrenamiento"};
    private final int[] group={0,0,0,0,1,2,2,3,4};
    private final String[] roles={"TOP","JUNGLE","MIDDLE","BOTTOM","UTILITY","FILL"};
    private final String[] positions={"Superior","Jungla","Central","Inferior","Apoyo","Relleno"};
    private final Runnable poll = () -> request("state", null, null);

    public void onCreate(Bundle state) {
        super.onCreate(state);
        try{artwork=new JSONObject(skinData());}catch(Exception e){artwork=new JSONObject();}
        ScrollView scroll = new ScrollView(this);
        scroll.setBackground(new Rift());
        scroll.setFillViewport(true);
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(20), dp(16), dp(14));
        scroll.addView(panel);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Rift.INK);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        dock=new LinearLayout(this);
        dock.setOrientation(LinearLayout.VERTICAL);
        dock.setBackgroundColor(0xff020a13);
        root.addView(dock,-1,-2);
        root.setOnApplyWindowInsetsListener((v,i) -> {
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        setContentView(root);
        label("◆   D R A F T L I N K     /     04", 13, Rift.GOLD);
        status = label("", 34, 0xffffe2a8);
        status.setTypeface(android.graphics.Typeface.SERIF,1);
        info = label("", 15, 0xffffce89);
        pairing();
    }

    private String skinData()throws java.io.IOException{
        try(java.io.BufferedReader in=new java.io.BufferedReader(new java.io.InputStreamReader(getAssets().open("art/skins.json"),"UTF-8"))){
            return in.readLine();
        }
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
        t.setShadowLayer(4,0,2,0xff000000);
        t.setTextSize(size);
        add(t);
        return t;
    }
    private void section(String s) { TextView t=label(s,16,Rift.IVORY);t.setTypeface(android.graphics.Typeface.SERIF,1);t.setBackgroundColor(0xbb03101b);t.setPadding(dp(10),dp(8),dp(10),dp(8)); }
    private EditText field(String s, boolean secret) {
        EditText e = new EditText(this);
        e.setHint(s);
        e.setSaveEnabled(false);
        e.setInputType(secret ? 129 : 2);
        e.setSingleLine();
        add(e);
        return e;
    }
    private Button button(String title, Runnable fn) {
        Button b = new Button(this);
        b.setText(title);
        b.setTypeface(android.graphics.Typeface.SERIF,1);
        b.setAllCaps(true);
        b.setTextColor(Rift.GOLD);
        GradientDrawable bg = new GradientDrawable();
        boolean accent=title.startsWith("Escanear") || title.equals("Buscar partida") || title.equals("Aceptar") || title.startsWith("Elegir campeón");
        bg.setColor(accent?0xff123343:0xee101c27);
        bg.setStroke(dp(1),accent?Rift.BLUE:0xff977641);
        if(accent)b.setTextColor(Rift.IVORY);
        b.setMinHeight(dp(54));
        b.setTextSize(16);
        bg.setCornerRadius(0);
        b.setBackground(bg);
        b.setOnClickListener(v -> fn.run());
        add(b);
        return b;
    }
    private Spinner options(String... names) {
        Spinner s = new Spinner(this);
        s.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));
        s.setMinimumHeight(dp(48));
        add(s);
        return s;
    }
    private void clear() { dock.removeAllViews();panel.removeViews(3,panel.getChildCount()-3); }
    private void pairing() {
        generation++;
        panel.getChildAt(0).setVisibility(View.VISIBLE);status.setTextSize(34);
        currentPhase=""; queueStart=0; dismissReady();
        timer.removeCallbacks(poll);
        Bridge closing=bridge;
        if(closing!=null){
            QueueAlerts.connection=null;
            stopService(new android.content.Intent(this,QueueAlerts.class));
        }
        if(closing!=null)worker.execute(()->{
            try{closing.send("disconnect",null,null);}catch(Exception ignored){}
        });
        bridge = null;
        demo=null;
        ((TextView)panel.getChildAt(0)).setText("◆   D R A F T L I N K     /     04");
        catalog=null; latest=null; waiting.clear();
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
                demo=new Demo(reader.readLine(),artwork.toString());
                ((TextView)panel.getChildAt(0)).setText("◆   D R A F T L I N K     /     DEMO");
                poll.run();
            }catch(Exception e){info.setText("No se pudo cargar la demo.");}
        });
    }
    private void scan(){startActivityForResult(new android.content.Intent(this,Scanner.class),8);}
    public void onRequestPermissionsResult(int n,String[] p,int[] grants){
        super.onRequestPermissionsResult(n,p,grants);
        if(n==7 && grants.length>0 && grants[0]==0) scan();
        else if(n==9){if(grants.length>0 && grants[0]==0)startAlerts();}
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
                QueueAlerts.connection=result;
                if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)
                    requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},9);
                else startAlerts();
                clear();
                status.setText("PC conectado");
                info.setText("");
                button("Desconectar",this::pairing);
                poll.run();
            });
        });
    }
    private void startAlerts(){
        startForegroundService(new android.content.Intent(this,QueueAlerts.class));
    }
    public void onResume() {
        super.onResume();visible=true;QueueAlerts.inApp=true;
        if(bridge==null && demo==null && QueueAlerts.connection!=null)bridge=QueueAlerts.connection;
        poll.run();
    }
    public void onPause() { visible=false; QueueAlerts.inApp=false; timer.removeCallbacks(poll); super.onPause(); }
    public void onDestroy() { generation++; worker.shutdownNow(); super.onDestroy(); }

    private void request(String action, Object a, Object b) {
        if (bridge == null && demo == null) return;
        if (busy) {
            if (!action.equals("state") && waiting.size()<8) waiting.add(()->request(action,a,b));
            return;
        }
        busy = true;
        timer.removeCallbacks(poll);
        int session = generation;
        Bridge client = bridge;
        Demo preview=demo;
        boolean read = action.equals("state");
        boolean query=action.equals("skins") || action.equals("catalog") || action.equals("pages") || action.equals("friends");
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
                    if(!read)Toast.makeText(this,info.getText(),Toast.LENGTH_LONG).show();
                    if (read) {
                        previous = ""; dismissReady();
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
                    } else if(action.equals("skins")){
                        JSONArray list=data.optJSONArray("skins");
                        if(list==null || list.length()==0)notice("No hay aspectos disponibles");
                        else Picker.skins(this,list,artwork.optJSONArray(String.valueOf(a)),item->request("skin",item.optInt("id"),a));
                    } else pages(data.optJSONArray("pages"),Boolean.TRUE.equals(a));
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
                } else if(action.equals("accept")||action.equals("decline")){
                    dismissReady();
                    info.setText(action.equals("accept")?"Esperando al resto de jugadores…":"Partida rechazada");
                } else if(action.equals("lobby")){
                    previous="";
                    info.setText("Sala creada");
                } else info.setText(demo==null?"Acción enviada":"Demo · Acción simulada");
                if(!waiting.isEmpty()){waiting.remove().run();return;}
                if(visible)timer.postDelayed(poll,read?1200:20);
            });
        });
    }

    private void dismissReady(){
        if(ready!=null){ready.dismiss();ready=null;}
    }
    private void showReady(){
        if(ready!=null)return;
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16),dp(22),dp(16),dp(20));
        box.setBackground(Rift.frame(Rift.INK,Rift.GOLD,dp(2)));
        TextView title=Rift.text(this,"PARTIDA ENCONTRADA",20,Rift.IVORY);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0,0,0,dp(20));
        box.addView(title);
        for(String action:new String[]{"accept","decline"}){
            boolean yes=action.equals("accept");
            Button b=new Button(this);
            b.setText(yes?"ACEPTAR":"RECHAZAR");
            b.setTextColor(yes?Rift.BLUE:Rift.GOLD);
            b.setTypeface(android.graphics.Typeface.SERIF,1);
            b.setBackground(Rift.frame(0xff152531,yes?Rift.BLUE:Rift.GOLD,dp(1)));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52));
            lp.topMargin=dp(10);
            box.addView(b,lp);
            b.setOnClickListener(v->request(action,null,null));
        }
        ready=new AlertDialog.Builder(this).setView(box).setCancelable(false).show();
        Rift.skin(ready);
    }
    private void spacer(){
        panel.addView(new View(this),new LinearLayout.LayoutParams(-1,dp(12),1));
    }
    private String position(String role){
        for(int i=0;i<roles.length;i++)if(roles[i].equals(role))return positions[i];
        return role.isEmpty()?"Sin asignar":role;
    }
    private void notice(String text){Toast.makeText(this,text,Toast.LENGTH_SHORT).show();}
    private void invitations(JSONObject state){
        JSONArray list=state.optJSONArray("invites");
        for(int i=0;list!=null && i<list.length();i++){
            JSONObject invitation=list.optJSONObject(i);
            String modeName="Partida";
            for(int k=0;k<queues.length;k++)if(queues[k]==invitation.optInt("queue"))modeName=modes[k];
            section("Invitación de "+invitation.optString("name")+" · "+modeName);
            LinearLayout actions=new LinearLayout(this);
            for(String op:new String[]{"accept","decline"}){
                boolean yes=op.equals("accept");
                Button b=button(yes?"Aceptar":"Rechazar",()->request("reply",invitation.optString("id"),op));
                if(yes&&!invitation.optBoolean("allowed",true)){b.setEnabled(false);b.setAlpha(.45f);}
                panel.removeView(b);actions.addView(b,new LinearLayout.LayoutParams(0,dp(48),1));
            }
            add(actions);
        }
    }
    private void modes(boolean back){
        clear();status.setText("Crear sala");
        if(!back && latest!=null)invitations(latest);
        GridLayout grid=new GridLayout(this);
        grid.setColumnCount(2);
        for(int i=0;i<categories.length;i++){
            int category=i;
            boolean chosen=group[mode]==i;
            TextView tile=Rift.text(this,new String[]{"◈","♜","⚔","♢","✧"}[i]+"  "+categories[i],15,chosen?Rift.IVORY:Rift.GOLD);
            tile.setGravity(Gravity.CENTER);
            tile.setBackground(Rift.frame(chosen?0xee124958:0xdd021420,chosen?Rift.BLUE:0xff81693d,dp(1)));
            tile.setOnClickListener(v->{
                for(int k=0;k<group.length;k++)if(group[k]==category){mode=k;break;}
                modes(back);
            });
            GridLayout.LayoutParams lp=new GridLayout.LayoutParams(GridLayout.spec(i/2),GridLayout.spec(i%2,i==4?2:1,1f));
            lp.width=0;lp.height=dp(i==4?48:78);lp.setMargins(dp(3),dp(3),dp(3),dp(3));
            grid.addView(tile,lp);
        }
        add(grid);
        section(categories[group[mode]]);
        for(int i=0;i<modes.length;i++){
            if(group[i]!=group[mode])continue;
            int index=i;
            Button choice=button((mode==i?"◈   ":"◇   ")+modes[i],()->{mode=index;modes(back);});
            choice.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            choice.setPadding(dp(14),0,0,0);
            choice.setTextColor(mode==i?Rift.BLUE:Rift.IVORY);
            choice.setBackground(Rift.frame(mode==i?0xdd103848:0xaa03111c,mode==i?Rift.GOLD:0xff24404a,dp(1)));
        }
        spacer();
        button("Confirmar",()->request("lobby",queues[mode],null));
        if(back)button("Volver a la sala",()->render(latest));
        else button(demo==null?"Desconectar":"Salir de la demo",this::pairing);
    }
    private void member(JSONObject p){
        LinearLayout row=new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundColor(0xcc072131);
        row.setPadding(dp(10),dp(8),dp(10),dp(8));
        ImageView avatar=new ImageView(this);
        Picker.profile(avatar,p.optInt("icon"));
        avatar.setBackground(Rift.frame(Rift.INK,Rift.GOLD,dp(1)));
        avatar.setPadding(4,4,4,4);
        avatar.setClipToOutline(true);
        avatar.setOutlineProvider(new ViewOutlineProvider(){
            public void getOutline(View view,android.graphics.Outline out){out.setOval(0,0,view.getWidth(),view.getHeight());}
        });
        row.addView(avatar,dp(46),dp(46));
        LinearLayout names=new LinearLayout(this);names.setOrientation(LinearLayout.VERTICAL);
        names.setPadding(dp(12),0,0,0);
        names.addView(Rift.text(this,(p.optBoolean("leader")?"♛  ":"")+p.optString("name"),17,Rift.IVORY));
        names.addView(Rift.text(this,position(p.optString("first"))+"  ·  "+position(p.optString("second")),13,Rift.GOLD));
        row.addView(names);add(row);
    }
    private void positions(){
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20),dp(16),dp(20),dp(16));
        Spinner first=options(positions),second=options(positions);
        panel.removeView(first);panel.removeView(second);
        second.setSelection(1);
        box.addView(Rift.text(this,"Principal",15,Rift.GOLD));box.addView(first);
        box.addView(Rift.text(this,"Secundaria",15,Rift.GOLD));box.addView(second);
        AlertDialog d=new AlertDialog.Builder(this).setTitle("Posiciones").setView(box)
            .setNegativeButton("Volver",null).setPositiveButton("Confirmar",null).show();
        Rift.skin(d);
        d.getButton(-1).setOnClickListener(v->{
            if(first.getSelectedItemPosition()==second.getSelectedItemPosition()){
                Toast.makeText(this,"Elige dos posiciones distintas",Toast.LENGTH_SHORT).show();return;
            }
            d.dismiss();request("roles",roles[first.getSelectedItemPosition()],roles[second.getSelectedItemPosition()]);
        });
    }
    private void render(JSONObject state) {
        clear();
        String phase=state.optString("phase");
        if(!phase.equals(currentPhase))((ScrollView)panel.getParent()).scrollTo(0,0);
        currentPhase=phase;
        if(!phase.equals("ChampSelect"))catalog=null;
        panel.getChildAt(0).setVisibility(phase.equals("ChampSelect") && demo==null?View.GONE:View.VISIBLE);
        status.setTextSize(phase.equals("ChampSelect")?21:34);
        if(!phase.equals("ReadyCheck"))dismissReady();
        status.setText(phase);
        switch(phase){
            case "None":modes(false);return;
            case "Lobby":
                status.setText("Sala");
                queueStart=0;
                for(int i=0;i<queues.length;i++)if(queues[i]==state.optInt("queue"))mode=i;
                section(categories[group[mode]]+"   /   "+modes[mode]);
                invitations(state);
                JSONArray members=state.optJSONArray("members");
                for(int i=0;members!=null && i<members.length();i++)member(members.optJSONObject(i));
                button("＋   Invitar a la sala",()->request("friends",null,null));
                if(group[mode]==0)button("Elegir posiciones",this::positions);
                button("Cambiar modo",()->modes(true));
                button("Salir de la sala",()->Rift.skin(new AlertDialog.Builder(this).setTitle("¿Salir de la sala?")
                    .setPositiveButton("Salir",(d,i)->request("leave",null,null)).setNegativeButton("Volver",null).show()));
                spacer();
                if(queues[mode]==-1)button("Iniciar práctica",()->request("practice",null,null));
                else button("Buscar partida",()->request("search",null,null));
                break;
            case "Matchmaking":case "ReadyCheck":
                status.setText("Buscando partida");
                section(modes[mode]);
                if(queueStart==0)queueStart=SystemClock.elapsedRealtime();
                Chronometer clock=new Chronometer(this);
                clock.setBase(queueStart);clock.setTextSize(40);clock.setGravity(Gravity.CENTER);
                clock.setTextColor(Rift.GOLD);add(clock);clock.start();
                spacer();
                if(phase.equals("ReadyCheck"))showReady();
                else button("Cancelar búsqueda",()->request("cancel",null,null));
                break;
            case "ChampSelect":status.setText("Selección");draft(state);break;
            default:section("Esperando al cliente de League…");
        }
        button(demo==null?"Desconectar":"Salir de la demo",this::pairing).setTextSize(12);
    }

    private void draft(JSONObject state) {
        String turn=state.optString("turn");
        int id=state.optInt("actionId");
        if(catalog==null){
            button("Cargar campeones y runas",()->request("catalog",null,null));
            return;
        }
        JSONArray champs=catalog.optJSONArray("champions");
        JSONArray banned=state.optJSONArray("bans");
        if(banned!=null && banned.length()>0){
            LinearLayout strip=new LinearLayout(this);
            strip.setGravity(Gravity.CENTER);
            for(int i=0;i<banned.length();i++)strip.addView(Rift.image(this,"champion",banned.optInt(i)),dp(28),dp(28));
            add(strip);
        }
        draftDock(state,champs,turn,id);
        int locked=state.optInt("locked");
        if(locked>0){
            String name=Picker.name(artwork.optJSONArray(String.valueOf(locked)),state.optInt("skin"));
            button("Aspectos · "+(name.startsWith("#")?Picker.name(champs,locked):name),()->request("skins",locked,null));
        }
        for(String side:new String[]{"team","enemy"}){
            JSONArray team=state.optJSONArray(side);
            if(team==null || team.length()==0)continue;
            boolean ally=side.equals("team");
            section(ally?"TU EQUIPO":"EQUIPO RIVAL");
            for(int i=0;i<team.length();i++){
                JSONObject p=team.optJSONObject(i);
                int cid=p.optInt("championId");
                if(cid==0 && ally && p.optInt("cellId")==state.optInt("localCell",-1) && !turn.equals("ban"))
                    cid=state.optInt("hover");
                LinearLayout row=new LinearLayout(this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{ally?0xff10425a:0xff512837,0xee020c15}));
                row.addView(Rift.image(this,"champion",cid%60000),dp(50),dp(50));
                if(ally && p.optInt("spell1Id")>0){
                    LinearLayout stack=new LinearLayout(this);stack.setOrientation(LinearLayout.VERTICAL);
                    for(String key:new String[]{"spell1Id","spell2Id"})stack.addView(Rift.image(this,"summoner",p.optInt(key)),dp(27),dp(27));
                    row.addView(stack);
                }
                String title=cid>0?Picker.name(champs,cid):"Invocador "+(i+1);
                TextView text=Rift.text(this,title,17,Rift.IVORY);
                text.setPadding(dp(12),0,0,0);
                row.addView(text,new LinearLayout.LayoutParams(0,-2,1));
                if(ally)row.addView(Rift.text(this,position(p.optString("assignedPosition"))+"   ",13,Rift.GOLD));
                FrameLayout banner=new FrameLayout(this);
                ImageView art=new ImageView(this);art.setScaleType(ImageView.ScaleType.CENTER_CROP);
                banner.addView(art,-1,dp(60));
                JSONArray entries=artwork.optJSONArray(String.valueOf(cid>=60000?cid-60000:cid));
                if(entries!=null && entries.length()>0){
                    JSONObject entry=entries.optJSONObject(0);
                    if(cid==locked)for(int k=0;k<entries.length();k++)
                        if(entries.optJSONObject(k).optInt("id")==state.optInt("skin"))entry=entries.optJSONObject(k);
                    Picker.banner(art,entry.optString("art"),cid);
                    row.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                        new int[]{0xee010914,0x9905111a,0x5505111a}));
                }
                banner.addView(row,-1,dp(60));add(banner);
            }
        }
        swaps(state,"positionSwaps","position","Intercambiar posición");
        swaps(state,"pickOrderSwaps","order","Intercambiar orden");
    }
    private TextView control(String name,int color,Runnable onClick){
        TextView t=Rift.text(this,name,15,color);
        t.setGravity(Gravity.CENTER);t.setSingleLine();t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        t.setBackground(Rift.frame(0xff10212b,0xff94743c,dp(1)));
        t.setOnClickListener(v->onClick.run());return t;
    }
    private void draftDock(JSONObject state,JSONArray champs,String turn,int id){
        boolean ban=turn.equals("ban");
        if(ban||turn.equals("pick")||turn.equals("intent")){
            int hover=state.optInt("hover");
            LinearLayout buttons=new LinearLayout(this);
            TextView open=control(hover>0?"⌄  Cambiar":ban?"⌄   Elegir campeón para banear":"⌄   Elegir campeón",Rift.GOLD,()->
                Picker.show(this,ban?"Banear":"Elegir campeón",champs,true,c->{
                    if(latest!=null && latest.optInt("actionId")==id && turn.equals(latest.optString("turn")))
                        request("hover",c.optInt("id"),id);
                    else notice("Tu turno ha terminado");
                }));
            if(hover>0){
                ImageView portrait=Rift.image(this,"champion",hover%60000);
                portrait.setContentDescription(Picker.name(champs,hover));
                buttons.addView(portrait,dp(46),dp(46));
            }
            buttons.addView(open,new LinearLayout.LayoutParams(0,dp(46),1));
            if(hover>0 && !turn.equals("intent")){
                TextView lock=control((ban?"Banear ":"Fijar ")+Picker.name(champs,hover),Rift.BLUE,()->request(turn,hover,id));
                buttons.addView(lock,new LinearLayout.LayoutParams(0,dp(46),1.6f));
            }
            dock.addView(buttons);
        }
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(6),dp(6),dp(6),dp(8));
        JSONObject page=state.optJSONObject("page");
        TextView pages=control((page==null?"Runas":page.optString("name"))+"  ▾",Rift.IVORY,()->request("pages",false,null));
        bar.addView(pages,new LinearLayout.LayoutParams(0,dp(44),1));
        TextView pencil=control("✎",Rift.GOLD,()->request("pages",true,null));
        pencil.setTextSize(25);pencil.setContentDescription("Editar página de runas");
        bar.addView(pencil,dp(46),dp(44));
        JSONArray choices=catalog.optJSONArray("spells"), active=state.optJSONArray("spells");
        for(int i=0;i<2;i++){
            int slot=i,spell=active==null?0:active.optInt(i);
            ImageView image=Rift.image(this,"summoner",spell);
            if(spell==0)image.setImageResource(android.R.drawable.ic_input_add);
            image.setContentDescription((i==0?"D · ":"F · ")+Picker.name(choices,spell));
            image.setOnClickListener(v->Picker.show(this,"Cambiar hechizo",choices,false,
                item->request("spell",slot,item.optInt("id"))));
            bar.addView(image,dp(52),dp(52));
        }
        dock.addView(bar);
    }
    private void editPage(JSONObject p){
        if(catalog!=null)new Runes(this,catalog,p,build->request("savePage",p.optInt("id"),build));
    }
    private void pages(JSONArray list,boolean edit){
        if(list==null||list.length()==0||latest==null){notice("Sin páginas disponibles.");return;}
        if(!edit){
            Picker.show(this,"Páginas de runas",list,false,p->request("runes",p.optInt("id"),null));
            return;
        }
        JSONObject active=latest.optJSONObject("page");
        JSONArray writable=new JSONArray();
        for(int i=0;i<list.length();i++){
            JSONObject p=list.optJSONObject(i);
            if(!p.optBoolean("editable"))continue;
            if(active!=null && active.optInt("id")==p.optInt("id")){editPage(p);return;}
            writable.put(p);
        }
        if(writable.length()==0)notice("No hay páginas editables");
        else Picker.show(this,"Editar página",writable,false,this::editPage);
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
