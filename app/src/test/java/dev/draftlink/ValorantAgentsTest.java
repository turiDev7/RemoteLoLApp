package dev.draftlink;

import org.json.*;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class ValorantAgentsTest {
    @Test public void filtersRolesAndPlacesOwnedAgentsFirst() throws Exception {
        JSONArray agents=new JSONArray("[{\"name\":\"A\",\"role\":\"Duelist\",\"available\":false},"+
            "{\"name\":\"Z\",\"role\":\"Duelist\",\"available\":true},"+
            "{\"name\":\"B\",\"role\":\"Sentinel\",\"available\":true}]");
        List<JSONObject> all=ValorantAgents.filter(agents,"");
        assertEquals("B",all.get(0).getString("name"));
        assertEquals("Z",all.get(1).getString("name"));
        assertEquals("A",all.get(2).getString("name"));
        List<JSONObject> duelists=ValorantAgents.filter(agents,"Duelist");
        assertEquals(2,duelists.size());
        assertEquals("Z",duelists.get(0).getString("name"));
        assertTrue(ValorantAgents.filter(agents,"Controller").isEmpty());
    }
}
