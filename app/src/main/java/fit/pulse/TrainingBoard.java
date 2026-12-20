package fit.pulse;
import android.app.Dialog;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import org.json.*;

/** Built-in Android training list. Callbacks carry a snapshot token, never raw user data. */
final class TrainingBoard {
    final Main host;
    final Dialog dialog;
    final LinearLayout column;
    final int lime=0xffc7fa73,white=0xfffafafa;
    TrainingBoard(Main host){
        this.host=host;
        dialog=new Dialog(host,android.R.style.Theme_Material_NoActionBar);
        ScrollView scroll=new ScrollView(host);
        scroll.setBackgroundColor(0xff101115);
        column=new LinearLayout(host);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(px(20),px(35),px(20),px(36));
        scroll.addView(column);
        dialog.setContentView(scroll);
    }
    int px(int n){return Math.round(n*host.getResources().getDisplayMetrics().density);}
    TextView row(String title,int size,int color){
        TextView t=new TextView(host);
        t.setText(title);t.setTextSize(size);t.setTextColor(color);
        t.setPadding(px(14),px(10),px(14),px(10));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.bottomMargin=px(9);column.addView(t,p);return t;
    }
    void option(String title,int token,int id,boolean primary){
        TextView t=row(title,17,primary?0xff162010:white);
        t.setMinHeight(px(54));t.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg=new GradientDrawable();
        bg.setCornerRadius(px(19));bg.setColor(primary?lime:0xff24262b);t.setBackground(bg);
        t.setFocusable(true);
        t.setOnClickListener(v->{
            if(!dialog.isShowing())return;
            dialog.dismiss();
            host.web.evaluateJavascript("boardPick70("+token+","+id+")",null);
        });
    }
    void show(String raw){
        try{
            JSONObject o=new JSONObject(raw);
            JSONArray rows=o.getJSONArray("rows");
            int token=o.getInt("token");
            if(rows.length()>100)return;
            row("PULSE   /   "+o.getString("day"),14,lime);
            row(o.getString("name"),30,white);
            row(o.getString("progress"),18,lime);
            ProgressBar bar=new ProgressBar(host,null,android.R.attr.progressBarStyleHorizontal);
            bar.setProgressTintList(android.content.res.ColorStateList.valueOf(lime));
            bar.setProgress(o.getInt("percent"));column.addView(bar,-1,px(26));
            if(o.has("next"))option(o.getString("next"),token,-1,true);
            else row(rows.length()>0?"今天的计划已完成":"今天是休息日",17,white);
            for(int i=0;i<rows.length();i++)option(rows.getString(i),token,i,false);
            option("完整训练与计划  ›",token,-2,false);
            option("休息计时器  ›",token,-3,false);
            option("手表与提醒  ›",token,-4,false);
            dialog.show();
        }catch(JSONException e){host.toast("无法读取训练计划");}
    }
}
