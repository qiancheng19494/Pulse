package fit.pulse;

import android.app.Application;
import android.content.SharedPreferences;

/** Opt-in, device-only counts. No stack, account, message, or health data. */
public final class Diagnostics extends Application {
    @Override public void onCreate(){
        super.onCreate();
        SharedPreferences p=getSharedPreferences("diagnostics",0);
        Thread.UncaughtExceptionHandler previous=Thread.getDefaultUncaughtExceptionHandler();
        if(previous==null)return;
        Thread.setDefaultUncaughtExceptionHandler((t,error)->{
            try{
                if(p.getBoolean("on",false))
                    p.edit().putInt("count",p.getInt("count",0)+1).commit();
            }finally{previous.uncaughtException(t,error);}
        });
    }
}
