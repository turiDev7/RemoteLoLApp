package dev.draftlink;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class LeagueDemoTest {
    @Test public void dodgeSimulatesQueueWait() throws Exception {
        Demo demo=new Demo("{}","{}");
        demo.send("practice",null,null);
        demo.send("dodge",null,null);
        JSONObject state=demo.send("state",null,null);
        assertTrue(state.getInt("dodgePenaltySeconds")>0);
        assertTrue(demo.send("search",null,null).has("error"));
    }
    @Test public void draftProvidesBothTeamsAndSupportsSwaps() throws Exception {
        Demo demo=new Demo("{}", "{}");
        demo.send("practice",null,null);
        JSONObject state=demo.send("state",null,null);
        assertEquals(5,state.getJSONArray("team").length());
        assertEquals(5,state.getJSONArray("enemy").length());
        assertEquals(4,state.getJSONArray("positionSwaps").length());
        assertEquals(4,state.getJSONArray("pickOrderSwaps").length());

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
