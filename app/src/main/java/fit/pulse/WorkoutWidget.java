package fit.pulse;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
public final class WorkoutWidget extends AppWidgetProvider {
    public static void publish(Context c,boolean visible,int done,int total){
        String stamp=new java.text.SimpleDateFormat("MM/dd",java.util.Locale.ROOT).format(new java.util.Date());
        String label=visible?"律动  ·  "+stamp+"   "+done+" / "+total+" 组  ›":"律动  ·  今日训练  ›";
        SharedPreferences prefs=c.getSharedPreferences("widget50",0);
        if(label.equals(prefs.getString("text","")))return;
        prefs.edit().putString("text",label).apply();
        AppWidgetManager w=AppWidgetManager.getInstance(c);
        if(w!=null)new WorkoutWidget().onUpdate(c,w,w.getAppWidgetIds(new ComponentName(c,WorkoutWidget.class)));
    }
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){
        int layout=c.getResources().getIdentifier("workout","layout",c.getPackageName());
        int view=c.getResources().getIdentifier("start","id",c.getPackageName());
        for(int id:ids){
            RemoteViews rv=new RemoteViews(c.getPackageName(),layout);
            Intent intent=new Intent(c,Main.class).setAction("fit.pulse.WORKOUT").addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP);
            rv.setTextViewText(view,c.getSharedPreferences("widget50",0).getString("text","律动  ·  今日训练  ›"));
            rv.setOnClickPendingIntent(view,PendingIntent.getActivity(c,21,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
            m.updateAppWidget(id,rv);
        }
    }
}
