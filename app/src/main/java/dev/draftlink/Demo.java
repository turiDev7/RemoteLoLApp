package dev.draftlink;

import org.json.*;

final class Demo {
    private String phase="Lobby",turn="ban";
    private long started;
    private int champion,ban,hover,skin,queue=400,pageId=1;
    private int[] spells={14,4};
    private String first="MIDDLE",second="TOP";
    private String position="MIDDLE",allyPosition="JUNGLE";
    private String positionSwap="AVAILABLE",orderSwap="AVAILABLE";
    private String outgoingPosition="AVAILABLE",outgoingOrder="AVAILABLE";
    private int pickOrder=1;
    private boolean requestsShown;
    private boolean autoAccept;
    private final JSONArray chat=new JSONArray();
    private final JSONObject catalog,skins;
    private final JSONArray pages=new JSONArray(),invites=new JSONArray();

    Demo(String sample,String roster) throws JSONException {
        catalog=new JSONObject(sample);skins=new JSONObject(roster);
        for(int i=1;i<=2;i++)pages.put(new JSONObject().put("id",i).put("name",i==1?"Valor · Top":"Precisión · ADC")
            .put("editable",true).put("primaryStyleId",i==1?8400:8000).put("subStyleId",i==1?8000:8400)
            .put("selectedPerkIds",new JSONArray(i==1?"[8437,8446,8429,8451,8009,9104,5008,5010,5001]":"[8005,8009,9104,8014,8446,8429,5005,5008,5011]")));
        invites.put(new JSONObject().put("id","demo").put("name","Draco#MID").put("queue",450).put("allowed",true));
        chat.put(new JSONObject().put("name","Luna#EUW").put("body","¡Hola!"));
    }
    synchronized void setAutoAccept(boolean enabled){autoAccept=enabled;}
    synchronized JSONObject send(String action,Object a,Object b)throws JSONException{
        switch(action){
            case "roles":first=(String)a;second=(String)b;break;
            case "lobby":queue=(Integer)a;phase="Lobby";break;
            case "leave":phase="None";break;
            case "reply":
                if("accept".equals(b)){phase="Lobby";queue=450;}
                invites.remove(0);break;
            case "catalog":return catalog;
            case "friends":return new JSONObject("{friends:[{name:'Luna#EUW',id:'1',online:true,folder:'General'},{name:'Draco#MID',id:'2',folder:'General'}]}");
            case "pages":return new JSONObject().put("pages",pages);
            case "runes":pageId=(Integer)a;break;
            case "savePage":
                pageId=(Integer)a;
                for(String key:new String[]{"primaryStyleId","subStyleId","selectedPerkIds"})
                    pages.getJSONObject(pageId-1).put(key,((JSONObject)b).get(key));
                break;
            case "spell":
                int index=(Integer)a;
                if(spells[1-index]==(Integer)b)spells[1-index]=spells[index];
                spells[index]=(Integer)b;break;
            case "search":phase="Matchmaking";started=System.nanoTime()/1000000L;break;
            case "cancel":case "decline":phase="Lobby";break;
            case "practice":case "accept":phase="ChampSelect";started=System.nanoTime()/1000000L;break;
            case "dodge":
                phase="Lobby";turn="ban";champion=ban=hover=skin=0;
                positionSwap=orderSwap=outgoingPosition=outgoingOrder="AVAILABLE";
                requestsShown=false;pickOrder=1;break;
            case "chat":return new JSONObject().put("messages",chat);
            case "chatSend":
                chat.put(new JSONObject().put("name",Language.t("Tú")).put("body",String.valueOf(a)));break;
            case "position":case "order":
                boolean role=action.equals("position");
                boolean incoming=(Integer)a==(role?2:3);
                if(!incoming){
                    if(role)outgoingPosition="SENT";else outgoingOrder="SENT";
                    break;
                }
                if("request".equals(b)){if(role)positionSwap="RECEIVED";else orderSwap="RECEIVED";}
                else {
                    if("accept".equals(b) && role){String old=position;position=allyPosition;allyPosition=old;}
                    if("accept".equals(b) && !role)pickOrder=2;
                    if(role)positionSwap="AVAILABLE";else orderSwap="AVAILABLE";
                }
                break;
            case "hover":hover=(Integer)a;break;
            case "ban":ban=(Integer)a;turn="intent";hover=0;started=System.nanoTime()/1000000L;break;
            case "pick":turn="";champion=(Integer)a;skin=champion*1000;hover=0;break;
            case "skins":
                JSONArray source=skins.optJSONArray(String.valueOf(champion));
                JSONArray wardrobe=source==null?new JSONArray():new JSONArray(source.toString());
                if(champion==164)for(int i=0;i<wardrobe.length();i++){
                    JSONObject entry=wardrobe.getJSONObject(i);
                    if(entry.optInt("id")==164002)entry.put("chromas",new JSONArray()
                        .put(new JSONObject().put("id",164003).put("name","Tanzanita").put("available",true))
                        .put(new JSONObject().put("id",164004).put("name","Aguamarina").put("available",false))
                        .put(new JSONObject().put("id",164005).put("name","Obsidiana").put("available",true)));
                }
                return new JSONObject().put("skins",wardrobe);
            case "skin":skin=(Integer)a;break;
            case "state":
                if(phase.equals("Matchmaking") && System.nanoTime()/1000000L-started>3500)phase="ReadyCheck";
                if(phase.equals("ReadyCheck") && autoAccept){phase="ChampSelect";started=System.nanoTime()/1000000L;}
                if(phase.equals("ChampSelect") && turn.equals("intent") && System.nanoTime()/1000000L-started>15000){
                    turn="pick";started=System.nanoTime()/1000000L;
                }
                if(phase.equals("ChampSelect") && !requestsShown && System.nanoTime()/1000000L-started>4000){
                    positionSwap=orderSwap="RECEIVED";requestsShown=true;
                }
                JSONObject state=new JSONObject().put("phase",phase).put("turn",turn).put("actionId",turn.equals("ban")?1:2);
                state.put("invites",invites).put("queue",queue).put("first",first).put("second",second).put("members",new JSONArray().put(new JSONObject().put("name",Language.t("Tú")).put("leader",true).put("first",first).put("second",second).put("icon",29)).put(new JSONObject().put("name","Luna#EUW").put("first","JUNGLE").put("second","TOP").put("icon",7)));
                if(queue==400 || queue==420 || queue==440){
                    state.put("priorityRoles",new JSONArray().put("JUNGLE").put("UTILITY"));
                    state.put("autofill","possible");
                }
                state.put("enemy",new JSONArray("[{cellId:5,championId:103},{cellId:6,championId:22},{cellId:7,championId:0},{cellId:8,championId:0},{cellId:9,championId:0}]"));
                if(ban>0)state.put("banTeams",new JSONObject().put("ally",new JSONArray().put(
                    new JSONObject().put("cellId",0).put("championId",ban))));
                state.put("locked",champion).put("skin",skin).put("page",pages.getJSONObject(pageId-1))
                    .put("spells",new JSONArray().put(spells[0]).put(spells[1])).put("hover",hover);
                int duration=turn.equals("intent")?15000:30000;
                state.put("localCell",0).put("draftStage",turn.equals("ban")?"ban":turn.equals("intent")?"planning":turn.equals("pick")?"pick":"finalization")
                    .put("totalMs",duration).put("remainingMs",Math.max(0,duration-(System.nanoTime()/1000000L-started)))
                    .put("activeActions",turn.isEmpty() || turn.equals("intent")?new JSONArray():new JSONArray().put(
                        new JSONObject().put("cellId",0).put("type",turn).put("order",pickOrder)));
                if(turn.equals("pick")){
                    JSONArray active=state.getJSONArray("activeActions");
                    for(int cell:new int[]{7,8})active.put(new JSONObject().put("cellId",cell).put("type","pick").put("order",2));
                }
                JSONArray team=new JSONArray();
                team.put(new JSONObject().put("cellId",0).put("name",Language.t("Tú")).put("assignedPosition",position)
                    .put("spell1Id",spells[0]).put("spell2Id",spells[1]).put("championId",turn.equals("pick")?hover:champion));
                for(int i=1;i<5;i++)team.put(new JSONObject().put("cellId",i).put("name",new String[]{"","Luna#EUW","Draco#MID","Raptor","Scuttle Crab"}[i]).put("assignedPosition",new String[]{"",allyPosition,"TOP","BOTTOM","UTILITY"}[i])
                    .put("championId",new int[]{0,64,86,51,40}[i]).put("spell1Id",i==1?11:7).put("spell2Id",4));
                state.put("team",team);
                state.put("positionSwaps",new JSONArray().put(new JSONObject().put("id",2).put("cellId",1).put("state",positionSwap))
                    .put(new JSONObject().put("id",4).put("cellId",2).put("state",outgoingPosition)));
                state.put("pickOrderSwaps",new JSONArray().put(new JSONObject().put("id",3).put("cellId",1).put("state",orderSwap))
                    .put(new JSONObject().put("id",5).put("cellId",2).put("state",outgoingOrder)));
                return state;
        }
        return new JSONObject().put("ok",true);
    }
}
