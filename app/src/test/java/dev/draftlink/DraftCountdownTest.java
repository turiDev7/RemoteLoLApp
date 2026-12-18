package dev.draftlink;

import org.junit.Test;
import static org.junit.Assert.*;

public class DraftCountdownTest {
    @Test public void staleAndRoundedSamplesDoNotExtendTheTurn(){
        DraftCountdown clock=new DraftCountdown();
        assertEquals(12000,clock.update("pick:1",12000,0));
        assertEquals(12000,clock.update("pick:1",12000,1200));
        assertEquals(12000,clock.update("pick:1",11000,2400));
        assertEquals(12000,clock.update("pick:1",9000,3600));
        assertEquals(33600,clock.update("pick:2",30000,3600));
    }
    @Test public void correctsLargeOverestimatesAndResetsBetweenDrafts(){
        DraftCountdown clock=new DraftCountdown();
        clock.update("ban:1",30000,1000);
        assertEquals(26000,clock.update("ban:1",24000,2000));
        assertEquals(0,clock.update("ban:1",-1,3000));
        assertEquals(13000,clock.update("ban:1",10000,3000));
    }
}
