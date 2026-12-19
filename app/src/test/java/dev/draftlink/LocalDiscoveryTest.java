package dev.draftlink;

import java.net.InetAddress;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class LocalDiscoveryTest {
    @Test public void restrictsDiscoveryToLocalSubnet() throws Exception {
        List<InetAddress> peers=LocalDiscovery.neighbors(InetAddress.getByName("192.168.1.70"),26);
        assertEquals(61,peers.size());
        assertEquals("192.168.1.65",peers.get(0).getHostAddress());
        assertEquals("192.168.1.126",peers.get(peers.size()-1).getHostAddress());
        assertFalse(peers.contains(InetAddress.getByName("192.168.1.70")));
        assertEquals(253,LocalDiscovery.neighbors(InetAddress.getByName("10.2.3.4"),16).size());
        assertTrue(LocalDiscovery.neighbors(InetAddress.getByName("8.8.8.8"),24).isEmpty());
        assertTrue(LocalDiscovery.neighbors(InetAddress.getByName("192.168.1.1"),32).isEmpty());
    }
}
