package fit.pulse;

import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import org.json.*;

/** Native dashboard. The training model owns time and revalidates every action. */
final class TrainingBoard {
    final Main host;
    final Dialog dialog;
    final LinearLayout column,rest,controls;
    final TextView timer,pause,begin,restTitle;
    final Ring ring;
    final int accent,ink,surface,muted;
    int token;
    long end;
    boolean paused;

    TrainingBoard(Main host,boolean light,int theme){
        this.host=host;
        accent=new int[]{0xffc7fa73,0xffffa2b9,0xff77eaff,0xffd0acff}[Math.max(0,Math.min(3,theme))];
        ink=light?0xff15161b:0xfffafafa;
        muted=light?0xff565862:0xffb6b8c2;
        surface=light?0xffffffff:0xff24262b;
        dialog=new Dialog(host,light?android.R.style.Theme_Material_Light_NoActionBar:android.R.style.Theme_Material_NoActionBar);
        ScrollView scroll=new ScrollView(host);
        scroll.setBackgroundColor(light?0xfff2f3f6:0xff101115);
        column=new LinearLayout(host);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(px(16),px(20),px(16),px(36));
        scroll.addView(column);
        dialog.setContentView(scroll);
        dialog.setOnDismissListener(d->{
            if(host.board==this)host.board=null;
            if(!host.isDestroyed()&&!host.isFinishing())
                host.web.evaluateJavascript("dismissBoard71("+token+")",null);
        });
        rest=new LinearLayout(host);
        rest.setOrientation(LinearLayout.VERTICAL);
        rest.setPadding(px(8),px(6),px(8),px(8));
        rest.setBackground(round(surface));
        restTitle=label("组间休息",16,muted);
        restTitle.setGravity(Gravity.CENTER);rest.addView(restTitle);
        timer=label("",60,ink);
        timer.setMaxLines(1);
        timer.setAutoSizeTextTypeUniformWithConfiguration(32,68,2,android.util.TypedValue.COMPLEX_UNIT_SP);
        timer.setFontFeatureSettings("tnum");
        timer.setGravity(Gravity.CENTER);
        timer.setTypeface(Typeface.DEFAULT_BOLD);
        rest.addView(timer,new LinearLayout.LayoutParams(-1,px(92)));
        controls=new LinearLayout(host);rest.addView(controls);
        control("−15 秒",0);
        pause=control("暂停",1);
        control("＋15 秒",2);
        control("跳过",3);
        begin=label("开始下一组 · 记录实际休息",16,0xff132010);
        clickable(begin,accent,()->send(4));
        begin.setGravity(Gravity.CENTER);
        rest.addView(begin);
        ring=new Ring();
    }
    int px(int n){return Math.round(n*host.getResources().getDisplayMetrics().density);}
    GradientDrawable round(int color){
        GradientDrawable bg=new GradientDrawable();bg.setCornerRadius(px(20));bg.setColor(color);return bg;
    }
    TextView label(String title,int size,int color){
        TextView t=new TextView(host);
        t.setText(title);t.setTextSize(size);t.setTextColor(color);
        t.setPadding(px(12),px(10),px(12),px(10));
        return t;
    }
    void add(View t){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.bottomMargin=px(10);column.addView(t,p);
    }
    void clickable(TextView t,int bg,Runnable callback){
        t.setMinHeight(px(50));t.setGravity(Gravity.CENTER_VERTICAL);
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(0x44868b92),round(bg),null));
        t.setFocusable(true);
        t.setOnClickListener(v->{
            if(!dialog.isShowing())return;
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            callback.run();
        });
    }
    TextView control(String name,int id){
        TextView t=label(name,14,ink);
        clickable(t,surface,()->send(id));t.setPadding(0,0,0,0);t.setGravity(Gravity.CENTER);
        controls.addView(t,new LinearLayout.LayoutParams(0,-2,1));return t;
    }
    void send(int id){
        host.web.evaluateJavascript("boardRest71("+token+","+end+","+paused+","+id+")",null);
    }
    void clock(int token,long end,int seconds,boolean paused,boolean record){
        if(token!=this.token)return;
        this.end=end;this.paused=paused;
        rest.setVisibility(seconds>0||record?View.VISIBLE:View.GONE);
        controls.setVisibility(seconds>0?View.VISIBLE:View.GONE);
        begin.setVisibility(record?View.VISIBLE:View.GONE);
        pause.setText(paused?"继续":"暂停");
        restTitle.setText(seconds<0?"已超时":paused?"已暂停":seconds==0?"休息结束":"组间休息");
        timer.setText((seconds<0?"+":"")+RestState.format(Math.abs(seconds)));
    }
    void option(String title,int id,boolean primary){
        TextView t=label(title,17,primary?0xff162010:ink);
        if(primary)t.setTypeface(Typeface.DEFAULT_BOLD);
        clickable(t,primary?accent:surface,()->{
            host.web.evaluateJavascript("boardPick70("+token+","+id+")",null);
            dialog.dismiss();
        });
        add(t);
    }
    final class Ring extends View {
        final Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG);
        int value;
        Ring(){super(host);}
        @Override protected void onDraw(Canvas canvas){
            float c=getWidth()/2f,r=c-px(6);
            brush.setStyle(Paint.Style.STROKE);brush.setStrokeWidth(px(7));brush.setStrokeCap(Paint.Cap.ROUND);
            brush.setColor(0x43808087);canvas.drawCircle(c,c,r,brush);
            brush.setColor(ink==0xfffafafa?accent:0xff356850);
            if(value>0)canvas.drawArc(c-r,c-r,c+r,c+r,-90,value*3.6f,false,brush);
            brush.setStyle(Paint.Style.FILL);brush.setTextAlign(Paint.Align.CENTER);
            brush.setTextSize(px(17));brush.setFakeBoldText(true);brush.setColor(ink);
            canvas.drawText(value+"%",c,c-(brush.ascent()+brush.descent())/2,brush);
        }
    }
    void show(JSONObject o) throws JSONException {
        JSONArray rows=o.getJSONArray("rows");token=o.getInt("token");
        if(rows.length()>100)return;
        LinearLayout header=new LinearLayout(host);header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout info=new LinearLayout(host);info.setOrientation(LinearLayout.VERTICAL);
        info.addView(label(o.getString("day"),14,muted));
        TextView name=label(o.getString("name"),24,ink);name.setTypeface(Typeface.DEFAULT_BOLD);info.addView(name);
        info.addView(label(o.getString("progress"),16,muted));
        header.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        ring.value=o.getInt("percent");ring.setContentDescription("训练进度 "+ring.value+"%");
        header.addView(ring,px(86),px(86));add(header);
        add(rest);clock(token,o.getLong("end"),o.getInt("seconds"),o.getBoolean("paused"),o.getBoolean("record"));
        if(o.has("next"))option(o.getString("next"),-1,true);
        else add(label(rows.length()>0?"计划已完成":"休息日",18,ink));
        if(o.has("repeat"))option(o.getString("repeat"),-9,false);
        if(o.has("undo"))option(o.getString("undo"),-10,false);
        option("单次训练对比  ›",-11,false);
        option("健康与运动  ›",-12,false);
        for(int i=0;i<rows.length();i++)option(rows.getString(i),i,false);
        option("按组训练 · 长按记组  ›",-2,false);
        option("休息计时器  ›",-3,false);
        option("手表与提醒  ›",-4,false);
        option("下一次训练建议  ›",-5,false);
        option("蓝牙与腕上记录  ›",-7,false);
        option("律动 10.0  ›",-8,false);
        option("返回摘要",-6,false);
        dialog.show();
    }
}
