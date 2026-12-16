package dev.draftlink;

import org.json.*;

final class Demo {
    private String phase="Lobby",turn="ban";
    private long started;
    private int champion;
    private final JSONObject catalog;

    Demo(String sample) throws JSONException { catalog=new JSONObject(sample); }
    JSONObject send(String action,Object a,Object b)throws JSONException{
        switch(action){
            case "catalog":return catalog;
            case "friends":return new JSONObject("{friends:[{name:'Luna#EUW',id:'1'},{name:'Draco#MID',id:'2'}]}");
            case "pages":return new JSONObject("{pages:[{name:'Página de prueba',id:1,editable:true,primaryStyleId:8400,subStyleId:8000,selectedPerkIds:[8437,8446,8429,8451,8009,9104,5008,5010,5001]}]}");
            case "search":phase="Matchmaking";started=android.os.SystemClock.elapsedRealtime();break;
            case "cancel":case "decline":phase="Lobby";break;
            case "accept":phase="ChampSelect";break;
            case "ban":turn="pick";break;
            case "pick":turn="";champion=(Integer)a;break;
            case "state":
                if(phase.equals("Matchmaking") && android.os.SystemClock.elapsedRealtime()-started>3500)phase="ReadyCheck";
                JSONObject state=new JSONObject().put("phase",phase).put("turn",turn).put("actionId",turn.equals("ban")?1:2);
                state.put("team",new JSONArray().put(new JSONObject().put("cellId",0).put("assignedPosition","MID").put("championId",champion)));
                state.put("positionSwaps",new JSONArray("[{id:2,cellId:1,state:'Disponible'}]"));
                state.put("pickOrderSwaps",state.getJSONArray("positionSwaps"));
                return state;
        }
        return new JSONObject().put("ok",true);
    }
}
