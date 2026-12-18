package dev.draftlink;

/** Reconciles sampled client times with a monotonic local clock. */
final class DraftCountdown {
    private String turn="";
    private long deadline,previousSample=-1;

    long update(String key,long sample,long now){
        if(sample<0){clear();return 0;}
        long candidate=now+sample;
        if(!key.equals(turn) || deadline==0 || sample>previousSample+3000){
            turn=key;deadline=candidate;
        }else if(candidate<deadline-1100){
            // Correct substantial drift without extending a turn on stale or rounded samples.
            deadline=candidate;
        }
        previousSample=sample;
        return deadline;
    }
    void clear(){turn="";deadline=0;previousSample=-1;}
}
