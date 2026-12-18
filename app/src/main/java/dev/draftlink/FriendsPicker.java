package dev.draftlink;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;
import java.util.function.Consumer;

final class FriendsPicker {
    static void show(Activity host,JSONArray friends,JSONArray folders,Consumer<JSONObject> choose){
        LinkedHashMap<String,List<JSONObject>> groups=new LinkedHashMap<>();
        for(int i=0;folders!=null && i<folders.length();i++)
            groups.putIfAbsent(folders.optString(i,"General"),new ArrayList<>());
        List<JSONObject> offline=new ArrayList<>();
        for(int i=0;i<friends.length();i++){
            JSONObject friend=friends.optJSONObject(i);
            if(friend==null)continue;
            if(!friend.optBoolean("online")){offline.add(friend);continue;}
            String folder=friend.optString("folder","General");
            if(folder.isEmpty())folder="General";
            if(!groups.containsKey(folder))groups.put(folder,new ArrayList<>());
            groups.get(folder).add(friend);
        }
        List<String> names=new ArrayList<>(groups.keySet());
        List<List<JSONObject>> members=new ArrayList<>(groups.values());
        names.add("Desconectados");
        members.add(offline);
        int unit=Math.round(host.getResources().getDisplayMetrics().density*8);
        ExpandableListView list=new ExpandableListView(host);
        list.setBackground(new Rift(host));
        list.setGroupIndicator(null);
        list.setDividerHeight(1);
        list.setAdapter(new BaseExpandableListAdapter(){
            public int getGroupCount(){return names.size();}
            public int getChildrenCount(int g){return members.get(g).size();}
            public Object getGroup(int g){return names.get(g);}
            public Object getChild(int g,int c){return members.get(g).get(c);}
            public long getGroupId(int g){return g;}
            public long getChildId(int g,int c){return c;}
            public boolean hasStableIds(){return true;}
            public boolean isChildSelectable(int g,int c){return true;}
            public View getGroupView(int g,boolean expanded,View old,ViewGroup parent){
                String name=g==names.size()-1?Language.t("Desconectados"):names.get(g);
                TextView text=Rift.text(host,(expanded?"▾  ":"▸  ")+name+"  ("+getChildrenCount(g)+")",17,Rift.GOLD);
                text.setGravity(Gravity.CENTER_VERTICAL);
                text.setPadding(unit*2,0,unit,0);
                text.setBackgroundColor(0xff102b39);
                text.setMinHeight(unit*6);
                return text;
            }
            public View getChildView(int g,int c,boolean last,View old,ViewGroup parent){
                JSONObject friend=members.get(g).get(c);
                LinearLayout row=new LinearLayout(host);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(unit*3,unit/2,unit,unit/2);
                ImageView icon=new ImageView(host);
                Picker.profile(icon,friend.optInt("icon"));
                row.addView(icon,unit*5,unit*5);
                TextView text=Rift.text(host,friend.optString("name"),16,Rift.IVORY);
                text.setPadding(unit,0,0,0);
                row.addView(text);
                if(g==names.size()-1)row.setAlpha(.65f);
                return row;
            }
        });
        AlertDialog dialog=new AlertDialog.Builder(host).setTitle(Language.t("Invitar a la sala"))
            .setView(list).setNegativeButton(Language.t("Cerrar"),null).create();
        list.setOnChildClickListener((parent,view,g,c,id)->{
            JSONObject friend=members.get(g).get(c);
            dialog.dismiss();
            choose.accept(friend);
            return true;
        });
        dialog.show();
        Rift.skin(dialog);
        dialog.getWindow().setLayout(-1,(int)(host.getResources().getDisplayMetrics().heightPixels*.7));
    }
}
