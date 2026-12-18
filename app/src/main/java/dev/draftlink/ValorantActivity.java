package dev.draftlink;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.util.LruCache;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

public final class ValorantActivity extends Activity {
    private final Handler timer=new Handler(Looper.getMainLooper());
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final ExecutorService images=Executors.newFixedThreadPool(3);
    private final LruCache<String,Bitmap> cache=new LruCache<String,Bitmap>(16*1024*1024){
        protected int sizeOf(String key,Bitmap value){return value.getByteCount();}
    };
    private LinearLayout panel;
    private TextView status,info;
    private Bridge bridge;
    private ValorantDemo demo;
    private boolean active,busy;
    private boolean played;
    private final java.util.ArrayDeque<Runnable> pending=new java.util.ArrayDeque<>();
    private String previous="";
    private JSONObject last;
    private final Runnable tick=()->poll();
    private int dp(int n){return Math.round(getResources().getDisplayMetrics().density*n);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        if(getIntent().getBooleanExtra("demo",false)){
            try(BufferedReader in=new BufferedReader(new InputStreamReader(getAssets().open("valorant/catalog.json"),"UTF-8"))){
                StringBuilder json=new StringBuilder();String line;
                while((line=in.readLine())!=null)json.append(line);
                demo=new ValorantDemo(json.toString());
                try(java.util.Scanner roles=new java.util.Scanner(getAssets().open("valorant/agent-roles.json"),"UTF-8").useDelimiter("\\A")){
                    demo.setAgentRoles(new JSONObject(roles.next()));
                }
            }catch(Exception e){
                Toast.makeText(this,Language.t("No se pudo cargar la demo."),Toast.LENGTH_LONG).show();
                finish();return;
            }
        }else bridge=QueueAlerts.connection;
        ScrollView scroll=new ScrollView(this);
        scroll.setBackground(new Rift());
        panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16),dp(20),dp(16),dp(20));
        scroll.addView(panel);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Rift.INK);
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.END);
        bar.addView(Language.flagButton(this,()->{if(last!=null)render(last);}),dp(56),dp(38));
        root.addView(bar,-1,-2);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
    }
    @Override public void onResume(){super.onResume();active=true;timer.post(tick);}
    @Override public void onPause(){active=false;timer.removeCallbacks(tick);super.onPause();}
    @Override public void onDestroy(){timer.removeCallbacks(tick);worker.shutdownNow();images.shutdownNow();super.onDestroy();}
    private TextView label(String s,int size,int color){
        TextView t=Rift.text(this,s,size,color);t.setPadding(0,dp(8),0,dp(8));panel.addView(t);return t;
    }
    private void button(String text,Runnable action){
        Button b=new Button(this);b.setText(Language.t(text));b.setTextColor(Rift.GOLD);
        Rift.buttonStyle(b,false);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(50));lp.topMargin=dp(6);
        panel.addView(b,lp);b.setOnClickListener(v->action.run());
    }
    private void poll(){
        if(!active)return;
        if(bridge==null && demo==null){finish();return;}
        if(!busy)send("valState",null,null,data->{
            if(data.has("error")){if(info!=null)info.setText(data.optString("error"));else{
                panel.removeAllViews();label("VALORANT",30,Rift.GOLD);
                info=label(data.optString("error"),16,Rift.IVORY);
                button("Volver a juegos",this::finish);
            }}else if(!previous.equals(data.toString())){previous=data.toString();render(data);}
        });
        timer.removeCallbacks(tick);timer.postDelayed(tick,1800);
    }
    private void send(String action,Object a,Object b,Consumer<JSONObject> callback){
        if(bridge==null && demo==null)return;
        if(busy){
            if(!action.equals("valState") && pending.size()<4)pending.add(()->send(action,a,b,callback));
            return;
        }
        busy=true;
        worker.execute(()->{
            JSONObject reply;
            try{reply=demo!=null?demo.send(action,a,b):bridge.send(action,a,b);}catch(Exception e){
                reply=new JSONObject();
                try{reply.put("error","Sin respuesta del PC");}catch(JSONException ignored){}
            }
            JSONObject data=reply;
            runOnUiThread(()->{
                if(isFinishing() || isDestroyed())return;
                busy=false;
                if(callback!=null)callback.accept(data);
                else if(data.has("error"))Toast.makeText(this,data.optString("error"),Toast.LENGTH_LONG).show();
                if(!busy && !pending.isEmpty())pending.remove().run();
                if(!action.equals("valState") && active){timer.removeCallbacks(tick);timer.post(tick);}
            });
        });
    }
    private void render(JSONObject data){
        last=data;
        panel.removeAllViews();
        label(demo!=null?"REMOTEQUEUE  /  VALORANT  /  DEMO":"REMOTEQUEUE  /  VALORANT",14,Rift.GOLD);
        String phase=data.optString("phase");
        status=label(phase.equals("game")?"En partida":phase.equals("select")?"Selección de agente":phase.equals("queue")?"En cola":"Sala",28,Rift.IVORY);
        status.setText(Language.t(status.getText().toString()));
        info=label("",15,Rift.GOLD);
        if(phase.equals("game")){
            played=true;
            label(Language.t("Partida en curso"),18,Rift.GOLD);
            if(demo!=null){
                button("Finalizar partida de prueba",()->send("valDemoFinish",null,null,null));
                button("Salir de la demo",this::finish);
            }else button("Desconectar",this::disconnect);
            return;
        }else if(phase.equals("select")){
            JSONArray team=data.optJSONArray("team"),agents=data.optJSONArray("agents");
            for(int i=0;team!=null && i<team.length();i++){
                JSONObject p=team.optJSONObject(i),agent=find(agents,p.optString("agent"));
                label((p.optString("id").equals(data.optString("self"))?"Tú":"Aliado "+(i+1))+
                    " · "+(agent==null?Language.t("Sin elegir"):agent.optString("name"))+" · "+selectionState(p.optString("state")),16,Rift.IVORY);
                if(agent!=null){ImageView icon=new ImageView(this);panel.addView(icon,dp(48),dp(48));load(icon,agent.optString("image"));}
            }
            button("Elegir agente",()->agentPicker(agents,item->send("valSelect",item.optString("id"),null,null)));
            JSONObject self=null;
            for(int i=0;team!=null && i<team.length();i++)if(team.optJSONObject(i).optString("id").equals(data.optString("self")))self=team.optJSONObject(i);
            if(self!=null && self.optString("state").equals("selected")){
                String agent=self.optString("agent");
                button("Fijar agente",()->send("valLock",agent,null,null));
            }
        }else{
            label(Language.t("Cola: ")+modeName(data.optString("queue")),16,Rift.IVORY);
            if(demo!=null && data.has("invited"))
                label(Language.t("Invitación de ")+data.optString("invited"),14,Rift.GOLD);
            if(phase.equals("queue")){
                played=false;
                button("Cancelar búsqueda",()->send("valCancel",null,null,null));
            }
            else{
                JSONArray queues=data.optJSONArray("queues");
                if(queues!=null && data.optBoolean("owner")){
                    button("Modos de juego",()->showModes(queues,data.optString("queue")));
                }
                if(played)button("Play again · Jugar de nuevo",()->{
                    played=false;send("valQueue",null,null,null);
                });
                else button("Buscar partida",()->send("valQueue",null,null,null));
                button("Invitar amigos",()->send("valFriends",null,null,r->{
                    if(r.has("error")){Toast.makeText(this,r.optString("error"),1).show();return;}
                    JSONArray friends=r.optJSONArray("friends");
                    if(friends!=null)Picker.show(this,"Invitar a la sala",friends,false,f->send("valInvite",f.optString("id"),null,null));
                }));
            }
            button("Colección de aspectos",()->send("valCollection",null,null,r->{
                if(r.has("error")){Toast.makeText(this,r.optString("error"),1).show();return;}
                skinCollection(r.optJSONArray("weapons"));
            }));
        }
        button(demo!=null?"Salir de la demo":"Volver a juegos",this::finish);
        if(demo==null)button("Desconectar",this::disconnect);
    }
    private void disconnect(){
        setResult(RESULT_FIRST_USER);finish();
    }
    private String selectionState(String state){
        switch(state){
            case "selected":return Language.t("Preseleccionado");
            case "locked":return Language.t("Fijado");
            case "empty":return Language.t("Sin elegir");
            default:return state;
        }
    }
    private String modeName(String queue){
        switch(queue.toLowerCase(java.util.Locale.ROOT)){
            case "unrated":return Language.t("Sin clasificación");
            case "competitive":return Language.t("Competitivo");
            case "swiftplay":return "Swiftplay";
            case "spikerush":return "Spike Rush";
            case "deathmatch":return Language.t("Combate a muerte");
            case "ggteam":return Language.t("Escalada de armas");
            case "hurm":return Language.t("Combate a muerte por equipos");
            case "premier":return "Premier";
            case "skirmish2v2":return "Skirmish: 2v2";
            case "training":return Language.t("Entrenamiento básico");
            case "custom":return Language.t("Partida personalizada");
            case "abilitydraftarena":return "Gauntlet: Glitched";
            case "dodgeball":return "Knockout";
            case "fortcollins":return "Retake";
            case "valaram":return "All Random One Site";
            default:return queue;
        }
    }
    private void showModes(JSONArray queues,String selected){
        java.util.Set<String> available=new java.util.LinkedHashSet<>();
        for(int i=0;i<queues.length();i++)available.add(queues.optString(i));
        java.util.Set<String> remaining=new java.util.LinkedHashSet<>(available);
        ScrollView scroll=new ScrollView(this);
        LinearLayout groups=new LinearLayout(this);
        groups.setOrientation(LinearLayout.VERTICAL);
        groups.setPadding(dp(12),dp(8),dp(12),dp(12));
        scroll.setBackground(Rift.frame(0xff121e26,0xff52616a,dp(2)));
        scroll.addView(groups);
        Dialog dialog=new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        String[][] sections={{"Núcleo","unrated","competitive","swiftplay","premier"},
            {"Tiempo limitado"},{"Calentamiento","skirmish2v2","deathmatch","training"},
            {"Arcade","hurm","spikerush","ggteam"},{"Personalizada","custom"}};
        for(String[] section:sections)
            for(int i=1;i<section.length;i++)remaining.remove(section[i]);
        for(int s=0;s<sections.length;s++){
            java.util.List<String> entries=new java.util.ArrayList<>();
            for(int i=1;i<sections[s].length;i++){
                String key=sections[s][i];
                entries.add(key);remaining.remove(key);
            }
            if(s==1){
                for(String key:new String[]{"abilitydraftarena","dodgeball","fortcollins","valaram","newmap"})
                    if(remaining.remove(key))entries.add(key);
                for(String key:remaining)entries.add(key);
                remaining.clear();
            }
            TextView heading=Rift.text(this,Language.t(sections[s][0]).toUpperCase(java.util.Locale.ROOT),24,Rift.IVORY);
            heading.setTypeface(android.graphics.Typeface.create("sans-serif-condensed",android.graphics.Typeface.BOLD));
            heading.setPadding(dp(3),dp(14),0,dp(8));
            groups.addView(heading);
            if(entries.isEmpty()){
                TextView empty=Rift.text(this,Language.t("Sin modos disponibles"),14,0xff82939b);
                empty.setPadding(dp(12),dp(10),0,dp(10));
                groups.addView(empty);
            }
            for(String key:entries){
                boolean enabled=available.contains(key),active=key.equals(selected);
                LinearLayout row=new LinearLayout(this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(12),0,dp(8),0);
                row.setBackground(Rift.queueRow(active));
                TextView name=Rift.text(this,modeName(key).toUpperCase(java.util.Locale.ROOT),16,
                    enabled?Rift.IVORY:0xff82939b);
                row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
                if(active){
                    TextView check=Rift.text(this,"✓",26,Rift.IVORY);
                    row.addView(check);
                }else if(!enabled){
                    ImageView lock=new ImageView(this);
                    lock.setImageResource(android.R.drawable.ic_lock_lock);
                    lock.setColorFilter(0xff82939b);
                    row.addView(lock,dp(22),dp(22));
                }
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(40));
                lp.topMargin=dp(4);groups.addView(row,lp);
                if(enabled)row.setOnClickListener(v->{
                    dialog.dismiss();
                    if(!active)send("valQueueType",key,null,null);
                });
            }
        }
        dialog.setContentView(scroll);
        dialog.show();
        Window window=dialog.getWindow();
        if(window!=null){
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setLayout(getResources().getDisplayMetrics().widthPixels-dp(32),
                (int)(getResources().getDisplayMetrics().heightPixels*.85f));
        }
    }
    private void skinCollection(JSONArray weapons){
        if(weapons==null)return;
        Dialog dialog=new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Rift.INK);root.setPadding(dp(12),dp(10),dp(12),dp(10));
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
        TextView heading=Rift.text(this,Language.t("Colección de aspectos"),22,Rift.GOLD);
        header.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
        Button close=new Button(this);close.setText(Language.t("Cerrar"));Rift.buttonStyle(close,false);
        close.setOnClickListener(v->dialog.dismiss());header.addView(close);root.addView(header);
        ScrollView scroll=new ScrollView(this);
        LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        renderWeapons(content,weapons);
        dialog.setContentView(root);dialog.show();
        Window window=dialog.getWindow();
        if(window!=null){
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setLayout(getResources().getDisplayMetrics().widthPixels-dp(16),
                (int)(getResources().getDisplayMetrics().heightPixels*.92f));
        }
    }
    private String weaponCategory(String category){
        switch(category){
            case "Pistols":return Language.t("Armas cortas");
            case "SMGs":return "SMG";
            case "Shotguns":return Language.t("Escopetas");
            case "Rifles":return "Rifles";
            case "Sniper Rifles":return Language.t("Fusiles de precisión");
            case "Heavy Weapons":return Language.t("Armas pesadas");
            case "Melee":return Language.t("Cuerpo a cuerpo");
            default:return category;
        }
    }
    private void renderWeapons(LinearLayout content,JSONArray weapons){
        content.removeAllViews();
        java.util.LinkedHashSet<String> categories=new java.util.LinkedHashSet<>(java.util.Arrays.asList(
            "Pistols","SMGs","Shotguns","Rifles","Sniper Rifles","Heavy Weapons","Melee"));
        for(int i=0;i<weapons.length();i++)categories.add(weapons.optJSONObject(i).optString("category"));
        for(String category:categories){
            java.util.ArrayList<JSONObject> group=new java.util.ArrayList<>();
            for(int i=0;i<weapons.length();i++){
                JSONObject weapon=weapons.optJSONObject(i);
                if(category.equals(weapon.optString("category")))group.add(weapon);
            }
            if(group.isEmpty())continue;
            TextView title=Rift.text(this,weaponCategory(category).toUpperCase(java.util.Locale.ROOT),18,Rift.GOLD);
            title.setPadding(dp(3),dp(14),0,dp(5));content.addView(title);
            LinearLayout row=null;
            for(int i=0;i<group.size();i++){
                if(i%2==0){
                    row=new LinearLayout(this);content.addView(row,new LinearLayout.LayoutParams(-1,-2));
                }
                JSONObject weapon=group.get(i);
                LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(5),dp(5),dp(5),dp(6));
                card.setBackground(Rift.frame(0xff122633,0xff385665,dp(1)));
                ImageView image=new ImageView(this);image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                card.addView(image,-1,dp(72));load(image,weapon);
                TextView name=Rift.text(this,weapon.optString("weaponName"),16,Rift.IVORY);
                card.addView(name);
                TextView skin=Rift.text(this,weapon.optString("name"),12,Rift.GOLD);
                skin.setMaxLines(2);card.addView(skin);
                card.setOnClickListener(v->send("valWeaponSkins",weapon.optString("weapon"),null,data->{
                    if(data.has("error")){Toast.makeText(this,data.optString("error"),1).show();return;}
                    showWeaponSkins(weapon, data.optJSONArray("skins"),content);
                }));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
                lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(card,lp);
                if(i==group.size()-1 && i%2==0)row.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
            }
        }
    }
    private void showWeaponSkins(JSONObject weapon,JSONArray skins,LinearLayout content){
        if(skins==null)return;
        java.util.ArrayList<JSONObject> items=new java.util.ArrayList<>();
        for(int i=0;i<skins.length();i++)items.add(skins.optJSONObject(i));
        items.sort((a,b)->{
            int available=Boolean.compare(b.optBoolean("available"),a.optBoolean("available"));
            return available!=0?available:Boolean.compare(b.optBoolean("equipped"),a.optBoolean("equipped"));
        });
        ListView list=new ListView(this);
        list.setAdapter(new BaseAdapter(){
            public int getCount(){return items.size();}
            public Object getItem(int i){return items.get(i);}
            public long getItemId(int i){return i;}
            public boolean areAllItemsEnabled(){return false;}
            public boolean isEnabled(int i){return items.get(i).optBoolean("available");}
            public View getView(int i,View old,ViewGroup parent){
                JSONObject skin=items.get(i);
                LinearLayout row;
                if(old==null){
                    row=new LinearLayout(ValorantActivity.this);row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(dp(6),dp(4),dp(6),dp(4));
                    ImageView image=new ImageView(ValorantActivity.this);
                    image.setScaleType(ImageView.ScaleType.FIT_CENTER);row.addView(image,dp(116),dp(60));
                    TextView text=Rift.text(ValorantActivity.this,"",16,Rift.IVORY);
                    text.setPadding(dp(8),0,0,0);row.addView(text,new LinearLayout.LayoutParams(0,-2,1));
                }else row=(LinearLayout)old;
                ImageView image=(ImageView)row.getChildAt(0);
                TextView text=(TextView)row.getChildAt(1);
                boolean available=skin.optBoolean("available");
                image.setImageDrawable(null);image.setAlpha(available?1f:.4f);
                load(image,skin);
                text.setText((available?"":"🔒  ")+skin.optString("name")+(skin.optBoolean("equipped")?"  ✓":""));
                return row;
            }
        });
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(weapon.optString("weaponName"))
            .setView(list).setNegativeButton(Language.t("Cerrar"),null).create();
        list.setOnItemClickListener((parent,view,index,id)->{
            JSONObject skin=items.get(index);
            if(!skin.optBoolean("available"))return;
            if(skin.optBoolean("equipped")){dialog.dismiss();return;}
            list.setEnabled(false);
            send("valEquip",skin.optString("weapon"),skin.optString("chroma"),result->{
                if(result.has("error")){
                    list.setEnabled(true);Toast.makeText(this,result.optString("error"),1).show();return;
                }
                dialog.dismiss();
                send("valCollection",null,null,updated->{
                    if(updated.has("error")){Toast.makeText(this,updated.optString("error"),1).show();return;}
                    JSONArray weapons=updated.optJSONArray("weapons");
                    if(weapons!=null)renderWeapons(content,weapons);
                });
            });
        });
        dialog.show();Rift.skin(dialog);
    }
    private JSONObject find(JSONArray list,String id){
        for(int i=0;list!=null && i<list.length();i++)if(list.optJSONObject(i).optString("id").equalsIgnoreCase(id))return list.optJSONObject(i);
        return null;
    }
    private String agentRoleLabel(String role){
        switch(role){
            case "Duelist":return "Duelista";
            case "Initiator":return "Iniciador";
            case "Controller":return "Controlador";
            case "Sentinel":return "Centinela";
            default:return "Todos";
        }
    }
    private void agentPicker(JSONArray items,Consumer<JSONObject> choose){
        if(items==null)return;
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(8),dp(8),dp(8),0);root.setBackgroundColor(Rift.INK);
        HorizontalScrollView strip=new HorizontalScrollView(this);
        strip.setHorizontalScrollBarEnabled(false);
        LinearLayout tabs=new LinearLayout(this);strip.addView(tabs);root.addView(strip);
        ListView list=new ListView(this);
        java.util.List<JSONObject> rows=ValorantAgents.filter(items,"");
        BaseAdapter adapter=new BaseAdapter(){
            public int getCount(){return rows.size();}
            public Object getItem(int i){return rows.get(i);}
            public long getItemId(int i){return i;}
            public boolean areAllItemsEnabled(){return false;}
            public boolean isEnabled(int i){return rows.get(i).optBoolean("available",true);}
            public View getView(int i,View old,ViewGroup parent){
                JSONObject item=rows.get(i);
                LinearLayout row=new LinearLayout(ValorantActivity.this);
                row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(8),dp(6),dp(8),dp(6));
                ImageView image=new ImageView(ValorantActivity.this);
                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                boolean available=item.optBoolean("available",true);
                image.setAlpha(available?1f:.4f);
                row.addView(image,dp(64),dp(64));load(image,item.optString("image"));
                LinearLayout text=new LinearLayout(ValorantActivity.this);text.setOrientation(LinearLayout.VERTICAL);
                text.setPadding(dp(8),0,0,0);
                text.addView(Rift.text(ValorantActivity.this,(!available?"🔒  ":"")+item.optString("name"),16,Rift.IVORY));
                String role=item.optString("role");
                if(!role.isEmpty())text.addView(Rift.text(ValorantActivity.this,agentRoleLabel(role),13,Rift.GOLD));
                row.addView(text);return row;
            }
        };
        list.setAdapter(adapter);
        root.addView(list,-1,Math.min(dp(420),getResources().getDisplayMetrics().heightPixels*55/100));
        TextView[] buttons=new TextView[ValorantAgents.ROLES.length];
        for(int i=0;i<buttons.length;i++){
            final int index=i;
            TextView tab=Rift.text(this,Language.t(agentRoleLabel(ValorantAgents.ROLES[i])),13,Rift.IVORY);
            tab.setGravity(Gravity.CENTER);tab.setPadding(dp(8),0,dp(8),0);
            Rift.buttonStyle(tab,i==0);buttons[i]=tab;
            tabs.addView(tab,-2,dp(40));
            tab.setOnClickListener(v->{
                for(int j=0;j<buttons.length;j++)Rift.buttonStyle(buttons[j],j==index);
                rows.clear();rows.addAll(ValorantAgents.filter(items,ValorantAgents.ROLES[index]));
                adapter.notifyDataSetChanged();list.setSelection(0);
            });
        }
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(Language.t("Agentes")).setView(root)
            .setNegativeButton(Language.t("Cerrar"),null).show();
        list.setOnItemClickListener((p,v,i,id)->{dialog.dismiss();choose.accept(rows.get(i));});
        Rift.skin(dialog);
    }
    private void load(ImageView image,JSONObject item){
        String url=item.optString("image");
        int tile=item.optInt("tile",-1);
        if(demo==null || tile<0 || tile>=96 || !url.matches("valorant/collection-[0-9]+[.]jpg")){
            load(image,url);return;
        }
        String key=url+"#"+tile;
        image.setTag(key);
        Bitmap cached=cache.get(key);if(cached!=null){image.setImageBitmap(cached);return;}
        images.execute(()->{
            try(InputStream in=getAssets().open(url)){
                BitmapRegionDecoder decoder=BitmapRegionDecoder.newInstance(in,false);
                if(decoder==null)return;
                try{
                    int x=(tile%8)*256,y=(tile/8)*112;
                    Bitmap bmp=decoder.decodeRegion(new android.graphics.Rect(x,y,x+256,y+112),null);
                    if(bmp!=null){
                        cache.put(key,bmp);
                        image.post(()->{if(key.equals(image.getTag()))image.setImageBitmap(bmp);});
                    }
                }finally{decoder.recycle();}
            }catch(IOException ignored){}
        });
    }
    private void load(ImageView image,String url){
        image.setTag(url);
        if(demo!=null && url!=null && url.matches("valorant/[a-z0-9-]+\\.png")){
            Bitmap cached=cache.get(url);if(cached!=null){image.setImageBitmap(cached);return;}
            images.execute(()->{
                try(InputStream in=getAssets().open(url)){
                    Bitmap bmp=BitmapFactory.decodeStream(in);
                    if(bmp!=null){cache.put(url,bmp);image.post(()->{if(url.equals(image.getTag()))image.setImageBitmap(bmp);});}
                }catch(IOException ignored){}
            });
            return;
        }
        if(url==null || !url.startsWith("https://media.valorant-api.com/"))return;
        Bitmap cached=cache.get(url);if(cached!=null){image.setImageBitmap(cached);return;}
        images.execute(()->{
            try{
                {
                    Bitmap bmp=SecureImages.load(url,2);
                    if(bmp!=null){cache.put(url,bmp);image.post(()->image.setImageBitmap(bmp));}
                }
            }catch(IOException ignored){}
        });
    }
}
