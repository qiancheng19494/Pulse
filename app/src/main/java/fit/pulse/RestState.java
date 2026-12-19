package fit.pulse;
import android.content.Context;
public final class RestState {
    public static long resolve(Context context,long previous){
        android.content.SharedPreferences p=context.getSharedPreferences("rest",0);
        return p.getLong("active",previous);
    }
    public static String format(long seconds){
        return String.format(java.util.Locale.ROOT,"%d:%02d",seconds/60,seconds%60);
    }
}
