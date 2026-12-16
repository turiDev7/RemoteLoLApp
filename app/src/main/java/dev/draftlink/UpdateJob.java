package dev.draftlink;

import android.app.job.*;

public final class UpdateJob extends JobService {
    private volatile boolean stopped;
    public boolean onStartJob(JobParameters params){
        stopped=false;
        Updates.worker.execute(()->{
            try{
                Updates.Release r=Updates.latest(this);
                if(!stopped && r!=null && !Updates.dismissed(this,r.tag))Updates.notifyUpdate(this,r);
            }catch(Exception ignored){}
            if(!stopped)jobFinished(params,false);
        });
        return true;
    }
    public boolean onStopJob(JobParameters params){stopped=true;return true;}
}
