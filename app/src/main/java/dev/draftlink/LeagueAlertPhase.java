package dev.draftlink;

final class LeagueAlertPhase {
    enum Kind { NONE, MATCH, CHAMP_SELECT }

    static Kind forPhase(String phase,boolean matchOffered){
        if("ChampSelect".equals(phase))return Kind.CHAMP_SELECT;
        if("ReadyCheck".equals(phase) && matchOffered)return Kind.MATCH;
        return Kind.NONE;
    }

    private LeagueAlertPhase(){}
}
