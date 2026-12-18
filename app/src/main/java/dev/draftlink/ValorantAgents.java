package dev.draftlink;

import org.json.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class ValorantAgents {
    static final String[] ROLES={"","Duelist","Initiator","Controller","Sentinel"};
    static List<JSONObject> filter(JSONArray agents,String role){
        List<JSONObject> result=new ArrayList<>();
        for(int i=0;agents!=null && i<agents.length();i++){
            JSONObject agent=agents.optJSONObject(i);
            if(agent!=null && (role.isEmpty() || role.equals(agent.optString("role"))))result.add(agent);
        }
        result.sort(Comparator.<JSONObject>comparingInt(a->a.optBoolean("available",true)?0:1)
            .thenComparing(a->a.optString("name"),String.CASE_INSENSITIVE_ORDER));
        return result;
    }
}
