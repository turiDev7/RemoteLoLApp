package dev.draftlink;

import org.json.JSONArray;
import org.json.JSONObject;

final class ChampionFavorites {
    static boolean contains(JSONObject favorites,int id,String role){
        JSONArray positions=favorites==null?null:favorites.optJSONArray(String.valueOf(id));
        if(positions==null)return false;
        for(int i=0;i<positions.length();i++)
            if(role.isEmpty() || role.equals(positions.optString(i)))return true;
        return false;
    }

    static boolean matches(JSONObject favorites,int id,String role,JSONArray naturalRoles){
        if(role.isEmpty() || contains(favorites,id,role))return true;
        for(int i=0;naturalRoles!=null && i<naturalRoles.length();i++)
            if(role.equals(naturalRoles.optString(i)))return true;
        return false;
    }
}
