package fit.pulse;

import android.app.*;
import android.content.*;
import android.graphics.drawable.Icon;

/** Phone-side notification bridges. Never treat a posted notification as watch acknowledgement. */
final class WatchBridge {
    static final int CONTROLS=701, FINISH=702, TEST=703;
    private final Context context;
    private final NotificationManager manager;
    WatchBridge(Context c){
        context=c;
        manager=c.getSystemService(NotificationManager.class);
    }
    String mode(){return context.getSharedPreferences("rest",0).getString("watch","off");}
    void configure(String mode){
        if(!"galaxy".equals(mode)&&!"oppo".equals(mode)&&!"oppoWear".equals(mode)&&!"off".equals(mode))return;
        context.getSharedPreferences("rest",0).edit().putString("watch",mode).apply();
        clear();manager.cancel(FINISH);manager.cancel(TEST);
    }
    boolean allowed(){
        NotificationChannel c=manager.getNotificationChannel("rest1");
        return manager.areNotificationsEnabled()&&(c==null||c.getImportance()!=0);
    }
    boolean channel(String id,String label){
        NotificationChannel c=new NotificationChannel(id,label,NotificationManager.IMPORTANCE_DEFAULT);
        c.setSound(null,null);
        manager.createNotificationChannel(c);
        return manager.areNotificationsEnabled()&&manager.getNotificationChannel(id).getImportance()!=0;
    }
    Notification.Builder base(String id,String title){
        return new Notification.Builder(context,id).setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title).setLocalOnly(false).setOngoing(false)
            .setVisibility(Notification.VISIBILITY_PUBLIC).setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_REMINDER);
    }
    boolean alert(boolean test){
        if(test&&mode().equals("off"))return false;
        if(!test)clear();
        try{
            if(!channel("finish70","休息结束与手表测试"))return false;
            manager.notify(test?TEST:FINISH,base("finish70",test?"律动 · 手表测试":"律动 · 休息结束")
                .setContentText(test?"收到此消息后，请在手机上确认":"准备下一组")
                .setAutoCancel(true).setTimeoutAfter(45000).build());
            return true;
        }catch(RuntimeException e){return false;}
    }
    void clear(){manager.cancel(CONTROLS);}
    void mirror(long end,PendingIntent plus,PendingIntent minus,PendingIntent skip){
        manager.cancel(FINISH);
        String m=mode();
        // OPPO domestic firmware has no assumed support for actionable notifications.
        if(!m.equals("galaxy")&&!m.equals("oppoWear")){clear();return;}
        try{
            if(!channel("wrist70","腕上计时控制"))return;
            Notification.Builder b=base("wrist70","律动 · 组间计时").setWhen(end)
                .setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true)
                .setTimeoutAfter(Math.max(1,end-System.currentTimeMillis()));
            Notification.Action[] actions={
                new Notification.Action.Builder((Icon)null,"＋15 秒",plus).build(),
                new Notification.Action.Builder((Icon)null,"−15 秒",minus).build(),
                new Notification.Action.Builder((Icon)null,"跳过",skip).build()};
            if(m.equals("galaxy")){
                Notification.WearableExtender w=new Notification.WearableExtender();
                for(Notification.Action a:actions)w.addAction(a);
                b.extend(w);
            }else b.setActions(actions);
            manager.notify(CONTROLS,b.build());
        }catch(RuntimeException e){clear();}
    }
}
