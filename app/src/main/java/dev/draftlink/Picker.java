package dev.draftlink;

import android.app.*;
import android.graphics.*;
import android.text.*;
import android.util.LruCache;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.net.*;
import java.io.*;

final class Picker {
    private static final ExecutorService images=Executors.newFixedThreadPool(3);
    private static final LruCache<Integer,Bitmap> cache=new LruCache<>(72);
    private static String key(String s){
        return java.text.Normalizer.normalize(s.toLowerCase(Locale.ROOT),java.text.Normalizer.Form.NFD)
                .replaceAll("[^a-z0-9]","");
    }
    static String name(JSONArray items,int id){
        if(items!=null) for(int i=0;i<items.length();i++){
            JSONObject row=items.optJSONObject(i);
            if(row.optInt("id")==id)return row.optString("name");
        }
        return id==0?"Sin elegir":"#"+id;
    }
    static void portrait(ImageView image,int id){
        image.setTag(id);
        image.setImageBitmap(cache.get(id));
        if(cache.get(id)!=null || id<=0)return;
        images.execute(()->{
            try{
                URL url=new URL("https://raw.communitydragon.org/latest/plugins/rcp-be-lol-game-data/global/default/v1/champion-icons/"+id+".png");
                URLConnection connection=url.openConnection();
                connection.setConnectTimeout(3500);
                connection.setReadTimeout(3500);
                try(InputStream in=connection.getInputStream()){
                    Bitmap bitmap=BitmapFactory.decodeStream(in);
                    if(bitmap==null)return;
                    cache.put(id,bitmap);
                    image.post(()->{if(Integer.valueOf(id).equals(image.getTag()))image.setImageBitmap(bitmap);});
                }
            }catch(IOException ignored){}
        });
    }
    static void show(Activity a,String title,JSONArray items,boolean portraits,Consumer<JSONObject> choose){
        int unit=(int)(a.getResources().getDisplayMetrics().density*8);
        LinearLayout root=new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(unit*2,unit,unit*2,unit);
        EditText search=new EditText(a);
        search.setHint("Buscar por nombre");
        search.setSingleLine();
        root.addView(search);
        ListView list=new ListView(a);
        root.addView(list,new LinearLayout.LayoutParams(-1,unit*48));
        List<JSONObject> rows=new ArrayList<>();
        BaseAdapter adapter=new BaseAdapter(){
            public int getCount(){return rows.size();}
            public Object getItem(int i){return rows.get(i);}
            public long getItemId(int i){return i;}
            public View getView(int i,View old,ViewGroup parent){
                LinearLayout row=(LinearLayout)old;
                if(row==null){
                    row=new LinearLayout(a);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(0,unit,0,unit);
                    ImageView icon=new ImageView(a);
                    row.addView(icon,unit*6,unit*6);
                    if(!portraits)icon.setVisibility(View.GONE);
                    TextView text=new TextView(a);
                    text.setPadding(unit*2,unit,0,unit);
                    text.setTextSize(17);
                    row.addView(text);
                }
                JSONObject item=rows.get(i);
                if(portraits)portrait((ImageView)row.getChildAt(0),item.optInt("id"));
                ((TextView)row.getChildAt(1)).setText(item.optString("name"));
                return row;
            }
        };
        list.setAdapter(adapter);
        AlertDialog dialog=new AlertDialog.Builder(a).setTitle(title).setView(root)
            .setNegativeButton("Cerrar",null).create();
        list.setOnItemClickListener((v,row,i,id)->{dialog.dismiss();choose.accept(rows.get(i));});
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){}
            public void afterTextChanged(Editable s){
                String query=key(s.toString());
                rows.clear();
                for(int i=0;i<items.length();i++){
                    JSONObject item=items.optJSONObject(i);
                    if(key(item.optString("name")).contains(query))rows.add(item);
                }
                adapter.notifyDataSetChanged();
                list.setSelection(0);
            }
        });
        search.setText("");
        dialog.show();
    }
}
