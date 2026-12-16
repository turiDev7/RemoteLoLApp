package dev.draftlink;

import android.app.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.function.Consumer;

final class Runes {
    private final Activity host;
    private final JSONArray styles,perks,chosen;
    private final Spinner primary,secondary;
    private final Spinner[] slots=new Spinner[10];
    private final LinearLayout body;
    private final int pad;
    private final JSONObject page;

    Runes(Activity host,JSONObject data,JSONObject page,Consumer<JSONObject> save){
        this.host=host;
        this.page=page;
        styles=data.optJSONArray("styles");
        perks=data.optJSONArray("perks");
        chosen=page.optJSONArray("selectedPerkIds");
        pad=(int)(host.getResources().getDisplayMetrics().density*16);
        ScrollView scroll=new ScrollView(host);
        LinearLayout root=new LinearLayout(host);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad,pad/2,pad,pad);
        scroll.addView(root);
        root.setBackgroundColor(Rift.INK);
        title(root,"Rama principal");
        primary=tree(root,page.optInt("primaryStyleId"));
        title(root,"Rama secundaria");
        secondary=tree(root,page.optInt("subStyleId"));
        body=new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        root.addView(body);
        AdapterView.OnItemSelectedListener listener=new AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(AdapterView<?> v){}
            public void onItemSelected(AdapterView<?> v,View row,int pos,long id){rebuild();}
        };
        primary.setOnItemSelectedListener(listener);
        secondary.setOnItemSelectedListener(listener);
        rebuild();
        AlertDialog dialog=new AlertDialog.Builder(host).setTitle(page.optString("name"))
            .setView(scroll).setNegativeButton("Cancelar",null).setPositiveButton("Guardar y activar",null).show();
        Rift.skin(dialog);
        dialog.getButton(-1).setOnClickListener(v->{
            try{
                JSONObject build=build();
                new AlertDialog.Builder(host).setTitle("¿Actualizar "+page.optString("name")+"?")
                    .setMessage("Se sobrescribirá esta página de runas en League.")
                    .setNegativeButton("Volver",null).setPositiveButton("Guardar",(d,i)->{dialog.dismiss();save.accept(build);}).show();
            } catch(Exception e){Toast.makeText(host,"Usa ramas distintas y elige dos filas secundarias.",Toast.LENGTH_LONG).show();}
        });
    }
    private void title(LinearLayout box,String text){
        TextView t=new TextView(host);
        t.setText(text);t.setTextColor(Rift.GOLD);t.setPadding(0,pad,0,0);
        box.addView(t);
    }
    private Spinner spinner(LinearLayout box,String[] names,int pos,int[] icons){
        Spinner s=new Spinner(host);
        s.setAdapter(new ArrayAdapter<String>(host,android.R.layout.simple_spinner_dropdown_item,names){
            private View row(int i){
                LinearLayout line=new LinearLayout(host);
                line.setGravity(Gravity.CENTER_VERTICAL);
                line.setBackgroundColor(Rift.INK);
                line.setPadding(0,pad/4,0,pad/4);
                if(icons[i]>0)line.addView(Rift.image(host,"rune",icons[i]),pad*2,pad*2);
                TextView text=Rift.text(host,"  "+names[i],15,Rift.IVORY);
                text.setMinHeight(pad*2);
                text.setGravity(Gravity.CENTER_VERTICAL);
                line.addView(text);
                return line;
            }
            public View getView(int i,View old,ViewGroup parent){return row(i);}
            public View getDropDownView(int i,View old,ViewGroup parent){return row(i);}
        });
        s.setMinimumHeight(3*pad);
        s.setSelection(pos);
        box.addView(s);
        return s;
    }
    private Spinner tree(LinearLayout root,int id){
        String[] names=new String[styles.length()];
        int pos=0;
        for(int i=0;i<names.length;i++){
            JSONObject tree=styles.optJSONObject(i);
            names[i]=tree.optString("name");
            if(tree.optInt("id")==id)pos=i;
        }
        int[] icons=new int[names.length];
        for(int i=0;i<icons.length;i++)icons[i]=styles.optJSONObject(i).optInt("id");
        return spinner(root,names,pos,icons);
    }
    private JSONObject style(Spinner s){return styles.optJSONObject(s.getSelectedItemPosition());}
    private void rebuild(){
        body.removeAllViews();
        if(style(primary)==style(secondary)){title(body,"Selecciona dos ramas distintas");return;}
        for(int i=0;i<10;i++){
            boolean sub=i>=4 && i<=6;
            if(i==0)title(body,"Principal · cuatro runas");
            if(i==4)title(body,"Secundaria · elige dos de tres filas");
            if(i==7)title(body,"Fragmentos · ataque, flexible y defensa");
            JSONArray ids=style(sub?secondary:primary).optJSONArray("slots").optJSONArray(i<4?i:i-3);
            int offset=sub?1:0, selected=0;
            String[] names=new String[ids.length()+offset];
            if(sub)names[0]="Omitir esta fila";
            for(int j=0;j<ids.length();j++){
                int id=ids.optInt(j);
                names[j+offset]=Picker.name(perks,id);
                if(chosen!=null && (sub?(chosen.optInt(4)==id||chosen.optInt(5)==id):
                    chosen.optInt(i<4?i:i-1)==id))selected=j+offset;
            }
            int[] icons=new int[names.length];
            for(int j=offset;j<icons.length;j++)icons[j]=ids.optInt(j-offset);
            slots[i]=spinner(body,names,selected,icons);
            slots[i].setTag(ids);
        }
    }
    private JSONObject build()throws Exception{
        if(style(primary)==style(secondary))throw new IllegalArgumentException();
        JSONArray ids=new JSONArray();
        for(int i=0;i<10;i++){
            int index=slots[i].getSelectedItemPosition()-(i>=4 && i<=6?1:0);
            if(index>=0)ids.put(((JSONArray)slots[i].getTag()).getInt(index));
        }
        if(ids.length()!=9)throw new IllegalArgumentException();
        return new JSONObject().put("primaryStyleId",style(primary).getInt("id"))
            .put("subStyleId",style(secondary).getInt("id")).put("selectedPerkIds",ids);
    }
}
