package dev.draftlink;

import org.junit.Test;
import static org.junit.Assert.*;

public class LeagueAlertPhaseTest {
    @Test public void noticesFollowGameflow(){
        assertEquals(LeagueAlertPhase.Kind.MATCH,LeagueAlertPhase.forPhase("ReadyCheck",true));
        assertEquals(LeagueAlertPhase.Kind.CHAMP_SELECT,LeagueAlertPhase.forPhase("ChampSelect",true));
        for(String phase:new String[]{"Lobby","Matchmaking","InProgress","None"})
            assertEquals(LeagueAlertPhase.Kind.NONE,LeagueAlertPhase.forPhase(phase,true));
        assertEquals(LeagueAlertPhase.Kind.NONE,LeagueAlertPhase.forPhase("ReadyCheck",false));
    }
}
