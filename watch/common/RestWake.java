package fit.pulse.wrist;

import android.app.*;
import android.content.*;
import android.media.AudioAttributes;
import android.os.*;

/** The foreground tick and background alarm share one persisted deadline. */
public final class RestWake extends BroadcastReceiver {
    static boolean arm(Context c,long end){
        try{
            AlarmManager alarms=c.getSystemService(AlarmManager.class);
            PendingIntent action=PendingIntent.getBroadcast(c,90,
                new Intent(c,RestWake.class).putExtra("end",end),
                PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_CANCEL_CURRENT);
            if(end==0)alarms.cancel(action);
            else alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,end,action);
            return true;
        }catch(RuntimeException ignored){return false;}
    }
    static void finish(Context c,long end){
        SharedPreferences p=c.getSharedPreferences("wrist",Context.MODE_PRIVATE);
        long late=System.currentTimeMillis()-end;
        if(end<=0||late<0||p.getLong("end",0)!=end)return;
        p.edit().putLong("end",0).apply();
        if(late>60000)return;
        try{
            Vibrator v=c.getSystemService(Vibrator.class);
            if(v!=null&&v.hasVibrator())v.vibrate(VibrationEffect.createWaveform(new long[]{0,180,130,320},-1),
                new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
        }catch(RuntimeException ignored){}
    }
    @Override public void onReceive(Context c,Intent i){finish(c,i.getLongExtra("end",0));}
}
