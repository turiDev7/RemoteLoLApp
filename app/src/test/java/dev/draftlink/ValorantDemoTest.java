package dev.draftlink;

import org.json.*;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class ValorantDemoTest {
    private final AtomicLong time=new AtomicLong(1000);
    private final ValorantDemo demo;
    public ValorantDemoTest()throws Exception{
        demo=new ValorantDemo("{\"agents\":["+
            "{\"id\":\"jett\",\"name\":\"Jett\",\"available\":true},"+
            "{\"id\":\"sage\",\"name\":\"Sage\",\"available\":true},"+
            "{\"id\":\"locked\",\"name\":\"Locked\",\"available\":false}],"+
            "\"skins\":[{\"weapon\":\"vandal\",\"chroma\":\"base\",\"available\":true,\"equipped\":true},"+
            "{\"weapon\":\"vandal\",\"chroma\":\"other\",\"available\":true},"+
            "{\"weapon\":\"vandal\",\"chroma\":\"locked\",\"available\":false}]}",time::get);
    }
    @Test public void playsThroughQueueSelectionAndMatch()throws Exception{
        assertEquals("lobby",demo.send("valState",null,null).getString("phase"));
        demo.send("valQueueType","swiftplay",null);
        demo.send("valQueue",null,null);
        assertEquals("queue",demo.send("valState",null,null).getString("phase"));
        demo.send("valCancel",null,null);
        demo.send("valQueue",null,null);
        time.addAndGet(4000);
        assertEquals("select",demo.send("valState",null,null).getString("phase"));
        assertTrue(demo.send("valSelect","locked",null).has("error"));
        assertTrue(demo.send("valSelect","sage",null).has("error"));
        assertTrue(demo.send("valSelect","jett",null).getBoolean("ok"));
        assertTrue(demo.send("valLock","jett",null).getBoolean("ok"));
        time.addAndGet(2000);
        assertEquals("game",demo.send("valState",null,null).getString("phase"));
        demo.send("valDemoFinish",null,null);
        JSONObject lobby=demo.send("valState",null,null);
        assertEquals("lobby",lobby.getString("phase"));
        assertEquals("swiftplay",lobby.getString("queue"));
    }
    @Test public void simulatesInvitesAndEquippingOwnedSkins()throws Exception{
        assertEquals(2,demo.send("valFriends",null,null).getJSONArray("friends").length());
        demo.send("valInvite","friend1",null);
        assertEquals("Luna#EUW",demo.send("valState",null,null).getString("invited"));
        assertTrue(demo.send("valEquip","vandal","locked").has("error"));
        assertTrue(demo.send("valEquip","vandal","other").getBoolean("ok"));
        JSONArray skins=demo.send("valSkins",null,null).getJSONArray("skins");
        assertFalse(skins.getJSONObject(0).getBoolean("equipped"));
        assertTrue(skins.getJSONObject(1).getBoolean("equipped"));
    }
}
