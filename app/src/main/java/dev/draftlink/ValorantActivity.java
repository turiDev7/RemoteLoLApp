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
    private boolean active,busy;
    private boolean modesOpen=true,played;
    private final java.util.ArrayDeque<Runnable> pending=new java.util.ArrayDeque<>();
    private String previous="";
    private JSONObject last;
    private final Runnable tick=()->poll();
    private int dp(int n){return Math.round(getResources().getDisplayMetrics().density*n);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        bridge=QueueAlerts.connection;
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
        b.setBackground(Rift.frame(0xdd102b39,Rift.GOLD,dp(1)));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(50));lp.topMargin=dp(6);
        panel.addView(b,lp);b.setOnClickListener(v->action.run());
    }
    private void poll(){
        if(!active)return;
        if(bridge==null){finish();return;}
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
        if(bridge==null)return;
        if(busy){
            if(!action.equals("valState") && pending.size()<4)pending.add(()->send(action,a,b,callback));
            return;
        }
        busy=true;
        worker.execute(()->{
            JSONObject reply;
            try{reply=bridge.send(action,a,b);}catch(Exception e){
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
        label("RIFTBEACON  /  VALORANT",14,Rift.GOLD);
        String phase=data.optString("phase");
        status=label(phase.equals("game")?"En partida":phase.equals("select")?"Selección de agente":phase.equals("queue")?"En cola":"Sala",28,Rift.IVORY);
        status.setText(Language.t(status.getText().toString()));
        info=label("",15,Rift.GOLD);
        if(phase.equals("game")){
            played=true;
            label(Language.t("Partida en curso"),18,Rift.GOLD);
            button("Desconectar",this::disconnect);
            return;
        }else if(phase.equals("select")){
            JSONArray team=data.optJSONArray("team"),agents=data.optJSONArray("agents");
            for(int i=0;team!=null && i<team.length();i++){
                JSONObject p=team.optJSONObject(i),agent=find(agents,p.optString("agent"));
                label((p.optString("id").equals(data.optString("self"))?"Tú":"Aliado "+(i+1))+
                    " · "+(agent==null?"Sin elegir":agent.optString("name"))+" · "+p.optString("state"),16,Rift.IVORY);
                if(agent!=null){ImageView icon=new ImageView(this);panel.addView(icon,dp(48),dp(48));load(icon,agent.optString("image"));}
            }
            button("Elegir agente",()->picker("Agentes",agents,false,item->send("valSelect",item.optString("id"),null,null)));
            JSONObject self=null;
            for(int i=0;team!=null && i<team.length();i++)if(team.optJSONObject(i).optString("id").equals(data.optString("self")))self=team.optJSONObject(i);
            if(self!=null && self.optString("state").equals("selected")){
                String agent=self.optString("agent");
                button("Fijar agente",()->send("valLock",agent,null,null));
            }
        }else{
            label("Cola: "+data.optString("queue"),16,Rift.IVORY);
            if(phase.equals("queue")){
                played=false;
                button("Cancelar búsqueda",()->send("valCancel",null,null,null));
            }
            else{
                JSONArray queues=data.optJSONArray("queues");
                if(queues!=null && data.optBoolean("owner")){
                    button("Modos de juego",()->{modesOpen=!modesOpen;render(data);});
                    if(modesOpen)showModes(queues,data.optString("queue"));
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
            button("Colección de aspectos",()->send("valSkins",null,null,r->{
                if(r.has("error")){Toast.makeText(this,r.optString("error"),1).show();return;}
                skinCollection(r.optJSONArray("skins"));
            }));
        }
        button("Volver a juegos",this::finish);
        button("Desconectar",this::disconnect);
    }
    private void disconnect(){
        setResult(RESULT_FIRST_USER);finish();
    }
    private String modeGroup(String queue){
        switch(queue.toLowerCase(java.util.Locale.ROOT)){
            case "competitive":case "premier":return "Competitivo";
            case "unrated":case "swiftplay":case "spikerush":return "Modos estándar";
            case "deathmatch":case "ggteam":case "snowball":case "hurm":case "onefa":return "Combate a muerte";
            case "escalation":case "replication":return "Modos alternativos";
            default:return "Otros modos";
        }
    }
    private String modeName(String queue){
        switch(queue.toLowerCase(java.util.Locale.ROOT)){
            case "unrated":return Language.t("Sin clasificación");
            case "competitive":return Language.t("Competitivo");
            case "swiftplay":return "Swiftplay";
            case "spikerush":return "Spike Rush";
            case "deathmatch":return Language.t("Combate a muerte");
            case "ggteam":return "Escalada de armas";
            default:return queue;
        }
    }
    private void showModes(JSONArray queues,String selected){
        for(String group:new String[]{"Competitivo","Modos estándar","Combate a muerte","Modos alternativos","Otros modos"}){
            boolean heading=false;
            for(int i=0;i<queues.length();i++){
                String queue=queues.optString(i);
                if(!modeGroup(queue).equals(group))continue;
                if(!heading){label(Language.t(group).toUpperCase(java.util.Locale.ROOT),15,Rift.GOLD);heading=true;}
                button((queue.equals(selected)?"✓  ":"")+modeName(queue),()->{
                    modesOpen=false;
                    send("valQueueType",queue,null,null);
                });
            }
        }
    }
    private void skinCollection(JSONArray skins){
        if(skins==null)return;
        java.util.LinkedHashMap<String,JSONArray> groups=new java.util.LinkedHashMap<>();
        java.util.LinkedHashMap<String,String> names=new java.util.LinkedHashMap<>();
        for(int i=0;i<skins.length();i++){
            JSONObject skin=skins.optJSONObject(i);
            String key=skin.optString("weapon");
            if(!groups.containsKey(key)){groups.put(key,new JSONArray());names.put(key,skin.optString("weaponName"));}
            groups.get(key).put(skin);
        }
        String[] keys=groups.keySet().toArray(new String[0]), titles=new String[keys.length];
        for(int i=0;i<keys.length;i++)titles[i]=names.get(keys[i]);
        new AlertDialog.Builder(this).setTitle(Language.t("Colección de aspectos"))
            .setItems(titles,(d,i)->picker("Aspectos",groups.get(keys[i]),true,
                item->send("valEquip",item.optString("weapon"),item.optString("chroma"),null)))
            .setNegativeButton(Language.t("Cerrar"),null).show();
    }
    private JSONObject find(JSONArray list,String id){
        for(int i=0;list!=null && i<list.length();i++)if(list.optJSONObject(i).optString("id").equalsIgnoreCase(id))return list.optJSONObject(i);
        return null;
    }
    private void picker(String title,JSONArray items,boolean skins,Consumer<JSONObject> choose){
        if(items==null)return;
        ListView list=new ListView(this);
        list.setAdapter(new BaseAdapter(){
            public int getCount(){return items.length();}
            public Object getItem(int i){return items.optJSONObject(i);}
            public long getItemId(int i){return i;}
            public boolean areAllItemsEnabled(){return false;}
            public boolean isEnabled(int i){return items.optJSONObject(i).optBoolean("available",true);}
            public View getView(int i,View old,ViewGroup parent){
                JSONObject item=items.optJSONObject(i);
                LinearLayout row=new LinearLayout(ValorantActivity.this);
                row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(8),dp(6),dp(8),dp(6));
                ImageView image=new ImageView(ValorantActivity.this);
                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                boolean available=item.optBoolean("available",true);
                image.setAlpha(available?1f:.4f);
                row.addView(image,dp(skins?112:64),dp(64));load(image,item.optString("image"));
                TextView text=Rift.text(ValorantActivity.this,(!available?"🔒  ":"")+
                    item.optString("name")+(item.optBoolean("equipped")?" ✓":""),16,Rift.IVORY);
                text.setPadding(dp(8),0,0,0);row.addView(text);return row;
            }
        });
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(title).setView(list).setNegativeButton(Language.t("Cerrar"),null).show();
        list.setOnItemClickListener((p,v,i,id)->{dialog.dismiss();choose.accept(items.optJSONObject(i));});
        Rift.skin(dialog);
    }
    private void load(ImageView image,String url){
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
