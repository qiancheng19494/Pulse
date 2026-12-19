package fit.pulse;
import android.app.*;
import android.content.*;
import android.os.*;
import android.media.*;

public final class RestService extends Service {
    static final int ID=48;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private PowerManager.WakeLock lock;
    private ToneGenerator tone;
    private android.speech.tts.TextToSpeech speech;
    private boolean ready;
    private long deadline;
    private Intent current;
    private PendingIntent action(String cmd){
        Intent in=new Intent(this,RestService.class).setAction(cmd).putExtra("stamp",deadline);
        return PendingIntent.getService(this,cmd.hashCode(),in,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    private void vibrateShort(){
        Vibrator v=getSystemService(Vibrator.class);
        if(v!=null&&v.hasVibrator())v.vibrate(VibrationEffect.createOneShot(110,VibrationEffect.DEFAULT_AMPLITUDE));
    }
    private void speak(){
        if(ready&&speech!=null)speech.speak(current.getStringExtra("cue")==null?"休息结束，准备下一组":current.getStringExtra("cue"),android.speech.tts.TextToSpeech.QUEUE_FLUSH,null,"rest");
    }
    @Override public IBinder onBind(Intent intent){return null;}
    private AudioFocusRequest duck;
    private void lowerMusic(){
        try{
            duck=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
              .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()).setOnAudioFocusChangeListener(change->{}).build();
            getSystemService(AudioManager.class).requestAudioFocus(duck);
        }catch(RuntimeException ignored){}
    }
    private void release(){
        if(duck!=null){
            try{getSystemService(AudioManager.class).abandonAudioFocusRequest(duck);}catch(RuntimeException ignored){}
            duck=null;
        }
        handler.removeCallbacksAndMessages(null);
        if(lock!=null&&lock.isHeld())lock.release();
        if(tone!=null){tone.release();tone=null;}
    }
    @Override public int onStartCommand(Intent in,int flags,int startId){
        if(in==null){stopSelf();return START_NOT_STICKY;}
        String cmd=in.getAction();
        if(cmd!=null){
            if(current==null||deadline<=System.currentTimeMillis()){stopSelf();return START_NOT_STICKY;}
            if(in.getLongExtra("stamp",0)!=deadline)return START_NOT_STICKY;
            long now=System.currentTimeMillis();
            long next="skip".equals(cmd)?0:"shorter".equals(cmd)?Math.max(now+1000,deadline-15000):Math.min(deadline+15000,now+1800000);
            SharedPreferences prefs=getSharedPreferences("rest",0);
            String prev=prefs.getString("delta","");
            String base=prev.endsWith(","+deadline)?prev.split(",")[0]:Long.toString(deadline);
            prefs.edit().putLong("active",next).putString("delta",base+","+next).apply();
            if(next==0){release();stopSelf();return START_NOT_STICKY;}
            in=new Intent(current).putExtra("end",next);
        }
        current=new Intent(in);
        release();
        boolean voice=in.getBooleanExtra("voice",false);
        if(voice&&speech==null){
            try{speech=new android.speech.tts.TextToSpeech(this,status->handler.post(()->{
                if(status==0&&speech!=null)ready=speech.setLanguage(java.util.Locale.SIMPLIFIED_CHINESE)>=0;
            }));}catch(RuntimeException ignored){}
        }
        int seconds=Math.min(1800,Math.max(1,in.getIntExtra("seconds",60)));
        deadline=in.getLongExtra("end",System.currentTimeMillis()+seconds*1000L);
        getSharedPreferences("rest",0).edit().putLong("active",deadline).apply();
        long millis=Math.min(1800000,Math.max(1,deadline-System.currentTimeMillis()));
        boolean buzz=in.getBooleanExtra("buzz",true),sound=in.getBooleanExtra("sound",true);
        NotificationManager manager=getSystemService(NotificationManager.class);
        NotificationChannel channel=new NotificationChannel("rest1","组间倒计时",NotificationManager.IMPORTANCE_LOW);
        channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        manager.createNotificationChannel(channel);
        Intent back=new Intent(this,Main.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent tap=PendingIntent.getActivity(this,3,back,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b=new Notification.Builder(this,"rest1")
          .setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("律动 · 组间休息")
          .setContentText("轻点返回训练").setVisibility(Notification.VISIBILITY_PUBLIC)
          .setContentIntent(tap).setOnlyAlertOnce(true).setCategory(Notification.CATEGORY_STOPWATCH)
          .addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"＋15 秒",action("extend")).build())
          .addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"跳过",action("skip")).build())
          .addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"−15 秒",action("shorter")).build())
          .setWhen(deadline).setShowWhen(true).setUsesChronometer(true)
          .setChronometerCountDown(true).setOngoing(true);
        Notification.WearableExtender wearable=new Notification.WearableExtender();
        wearable.addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"＋15 秒",action("extend")).build());
        wearable.addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"跳过",action("skip")).build());
        b.setLocalOnly(false).extend(wearable);
        if(Build.VERSION.SDK_INT>=31)b.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE);
        startForeground(ID,b.build());
        lock=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"Pulse:Rest");
        lock.acquire(millis+4200);
        if(voice)handler.postDelayed(this::lowerMusic,Math.max(0,millis-10000));
        if(buzz&&in.getBooleanExtra("five41",false)){
            final long target=deadline;
            for(int i=5;i>=1;i--){
                final long due=target-i*1000L;
                long delay=due-System.currentTimeMillis();
                if(delay>=-100)handler.postDelayed(()->{
                    long now=System.currentTimeMillis();
                    if(deadline==target&&now<target&&now-due<450)vibrateShort();
                },Math.max(0,delay));
            }
        }
        if(in.getBooleanExtra("early",false)&&buzz&&millis>10000)handler.postDelayed(this::vibrateShort,millis-10000);
        handler.postDelayed(()->{
            if(voice)speak();
            if(buzz){
                Vibrator motor=getSystemService(Vibrator.class);
                if(motor!=null&&motor.hasVibrator())motor.vibrate(VibrationEffect.createWaveform(new long[]{0,220,130,220},-1));
            }
            if(sound&&(!voice||!ready))try{
                tone=new ToneGenerator(AudioManager.STREAM_NOTIFICATION,80);
                tone.startTone(ToneGenerator.TONE_PROP_ACK,500);
            }catch(RuntimeException ignored){}
            try{
                manager.notify(ID,b.setActions().setContentTitle("休息结束").setContentText("准备下一组").setUsesChronometer(false).setShowWhen(false).build());
            }catch(SecurityException ignored){}
            handler.postDelayed(()->stopSelf(),voice?3600:1600);
        },millis);
        return START_NOT_STICKY;
    }
    @Override public void onDestroy(){release();if(speech!=null){speech.shutdown();speech=null;}stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}
