package dev.draftlink;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class LeagueDemoTest {
    @Test public void demoReportsTheEquippedRunePage() throws Exception {
        Demo demo=new Demo("{}","{}");
        demo.send("practice",null,null);
        assertEquals("Valor · Superior",demo.send("state",null,null).getJSONObject("page").getString("name"));
        demo.send("runes",2,null);
        assertEquals("Precisión · ADC",demo.send("state",null,null).getJSONObject("page").getString("name"));
    }
    @Test public void swiftplayUsesLobbySelectionsAndSkipsDraft() throws Exception {
        Demo demo=new Demo("{champions:[{id:103,name:'Ahri'}]}","{}");
        demo.send("lobby",480,null);
        assertEquals(2,demo.send("state",null,null).getJSONArray("quickSlots").length());
        demo.send("quickSlot",0,new JSONObject().put("field","championId").put("value",22));
        assertEquals(22,demo.send("state",null,null).getJSONArray("quickSlots").getJSONObject(0).getInt("championId"));
        demo.send("accept",null,null);
        assertEquals("InProgress",demo.send("state",null,null).getString("phase"));
    }
    @Test public void classicKeepsItsOwnRosterAndPreferences() throws Exception {
        Demo demo=new Demo("{champions:[]}","{}","{champions:[{id:60001,name:'Annie'}],spells:[]}");
        demo.send("lobby",4310,null);
        demo.send("classicRoles",new JSONArray().put("TOP").put("MIDDLE").put("JUNGLE"),null);
        assertEquals("JUNGLE",demo.send("state",null,null).getString("third"));
        assertEquals(60001,demo.send("catalog",null,null).getJSONArray("champions").getJSONObject(0).getInt("id"));
    }
    @Test public void demoFavoritesIncludeOffRoleChampions() throws Exception {
        Demo demo=new Demo("{}","{}");
        JSONObject favorites=demo.send("championFavorites",null,null).getJSONObject("favorites");
        assertTrue(ChampionFavorites.contains(favorites,30,"BOTTOM"));
        assertTrue(ChampionFavorites.matches(favorites,30,"BOTTOM",new JSONArray().put("JUNGLE")));
        assertFalse(ChampionFavorites.contains(favorites,30,"TOP"));
        assertFalse(ChampionFavorites.matches(favorites,30,"TOP",new JSONArray().put("JUNGLE")));
        assertTrue(ChampionFavorites.contains(favorites,30,""));
        assertEquals(favorites.toString(),demo.send("catalog",null,null).getJSONObject("favorites").toString());
    }
    @Test public void lobbyManagementRemovesGuestsAndTransfersLeadership() throws Exception {
        Demo demo=new Demo("{}","{}");
        JSONObject state=demo.send("state",null,null);
        String first=state.getJSONArray("members").getJSONObject(1).getString("manage");
        String second=state.getJSONArray("members").getJSONObject(2).getString("manage");
        demo.send("kick",first,null);
        assertEquals(4,demo.send("state",null,null).getJSONArray("members").length());
        assertTrue(demo.send("kick",first,null).has("error"));
        demo.send("promote",second,null);
        state=demo.send("state",null,null);
        assertFalse(state.getBoolean("canChangePrivacy"));
        assertTrue(state.getJSONArray("members").getJSONObject(1).getBoolean("leader"));
        assertFalse(state.getJSONArray("members").getJSONObject(1).has("manage") &&
            !state.getJSONArray("members").getJSONObject(1).optString("manage").isEmpty());
        assertTrue(demo.send("kick",second,null).has("error"));
        demo.send("leave",null,null);
        demo.send("lobby",420,null);
        assertEquals(5,demo.send("state",null,null).getJSONArray("members").length());
    }
    @Test public void dodgeSimulatesQueueWait() throws Exception {
        Demo demo=new Demo("{}","{}");
        demo.send("practice",null,null);
        demo.send("dodge",null,null);
        JSONObject state=demo.send("state",null,null);
        assertTrue(state.getInt("dodgePenaltySeconds")>0);
        assertTrue(demo.send("search",null,null).has("error"));
        demo.send("skipPenalty",null,null);
        assertEquals(0,demo.send("state",null,null).getInt("dodgePenaltySeconds"));
        assertFalse(demo.send("search",null,null).has("error"));
    }
    @Test public void draftProvidesBothTeamsAndSupportsSwaps() throws Exception {
        Demo demo=new Demo("{}", "{}");
        demo.send("practice",null,null);
        JSONObject state=demo.send("state",null,null);
        assertEquals(5,state.getJSONArray("team").length());
        assertEquals(5,state.getJSONArray("enemy").length());
        assertEquals(4,state.getJSONArray("positionSwaps").length());
        assertEquals(4,state.getJSONArray("pickOrderSwaps").length());
        assertEquals(0,state.getJSONObject("banTeams").getJSONArray("ally").length());
        assertEquals(0,state.getJSONObject("banTeams").getJSONArray("enemy").length());

        demo.send("ban",103,null);
        demo.send("hover",64,null);
        state=demo.send("state",null,null);
        JSONObject self=state.getJSONArray("team").getJSONObject(0);
        assertEquals(0,self.getInt("championId"));
        assertEquals(64,state.getInt("hover"));
        assertTrue(state.has("banTeams"));

        demo.send("demoSwap","position",null);
        JSONArray swaps=demo.send("state",null,null).getJSONArray("positionSwaps");
        assertEquals("RECEIVED",swaps.getJSONObject(0).getString("state"));
        demo.send("position",101,"accept");
        state=demo.send("state",null,null);
        assertEquals("JUNGLE",state.getJSONArray("team").getJSONObject(0).getString("assignedPosition"));
        demo.send("demoSwap","order",null);
        demo.send("order",201,"accept");
        assertEquals("AVAILABLE",demo.send("state",null,null).getJSONArray("pickOrderSwaps").getJSONObject(0).getString("state"));
    }
}
