package dev.draftlink;

final class ConnectionPolicy {
    enum State { UNPAIRED, IDLE, CHECKING, CONNECTED, NO_NETWORK, UNREACHABLE, REVOKED, DEMO }
    static long retryDelay(int failures){
        return failures<=0?5000:Math.min(30000,5000L << Math.min(failures-1,3));
    }
    private ConnectionPolicy(){}
}
