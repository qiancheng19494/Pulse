package fit.pulse.wrist;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.hardware.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.Locale;

public abstract class Wrist extends Activity implements SensorEventListener {
    abstract String brand();
    abstract int accent();
    abstract int[] presets();
    SharedPreferences prefs;
    LinearLayout panel;
    ScrollView scroll;
    TextView loadLabel,repLabel,heartLabel,clock;
    int load,reps,sec,step,focus;
    long deadline;
    SensorManager sensors;
    boolean live;
    Handler handler=new Handler(Looper.getMainLooper());
    int px(int dp){return Math.round(dp*getResources().getDisplayMetrics().density);}
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        prefs=getSharedPreferences("wrist",0);
        load=prefs.getInt("load",0);reps=prefs.getInt("reps",10);
        step=prefs.getInt("step",4);sec=prefs.getInt("sec",90);
        deadline=prefs.getLong("end",0);
        sensors=getSystemService(SensorManager.class);
        scroll=new ScrollView(this);scroll.setBackgroundColor(Color.BLACK);
        panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad=getResources().getConfiguration().isScreenRound()?px(18):px(8);
        panel.setPadding(pad,px(26),pad,px(30));
        scroll.addView(panel);setContentView(scroll);home();
    }
    TextView label(String s,int size){
        TextView t=new TextView(this);t.setText(s);t.setGravity(Gravity.CENTER);
        t.setTextSize(size);t.setTextColor(Color.WHITE);t.setPadding(0,px(3),0,px(3));return t;
    }
    TextView btn(String s,Runnable action){
        TextView t=label(s,15);t.setTextColor(accent());t.setMinHeight(px(44));
        t.setFocusable(true);t.setBackgroundResource(android.R.drawable.list_selector_background);
        t.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);action.run();});
        return t;
    }
    void add(View v){panel.addView(v,-1,-2);}
    void line(View... cells){
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
        for(View t:cells)row.addView(t,new LinearLayout.LayoutParams(0,-2,t==loadLabel||t==repLabel?1.8f:1f));
        add(row);
    }
    void change(int field,int direction){
        focus=field;
        if(field==0)load=Math.max(0,Math.min(8000,load+direction*step));
        else reps=Math.max(1,Math.min(999,reps+direction));
        loadLabel.setText(kg(load)+" kg");repLabel.setText(reps+" 次");
        loadLabel.setTextColor(field==0?accent():Color.WHITE);repLabel.setTextColor(field==1?accent():Color.WHITE);
        prefs.edit().putInt("load",load).putInt("reps",reps).apply();
    }
    String kg(int x){return Float.toString(x/4f).replaceAll("\\.0$","");}
    void home(){
        panel.removeAllViews();scroll.scrollTo(0,0);
        add(label("PULSE  /  "+brand(),12));
        clock=label("",23);add(clock);display();
        loadLabel=btn("",()->change(0,0));repLabel=btn("",()->change(1,0));
        line(btn("−",()->change(0,-1)),loadLabel,btn("＋",()->change(0,1)));
        line(btn("−",()->change(1,-1)),repLabel,btn("＋",()->change(1,1)));change(focus,0);
        TextView done=btn("记一组 · 休 "+sec+"s",this::saveSet);
        done.setBackgroundColor(accent());done.setTextColor(Color.BLACK);add(done);
        line(btn("−15s",()->adjust(-15)),btn("跳过",()->setEnd(0)),btn("＋15s",()->adjust(15)));
        add(btn("仅计时 "+sec+" 秒",()->setEnd(System.currentTimeMillis()+sec*1000L)));
        add(btn("休息时长 · "+sec+"s",()->{int[] list=presets();int i=0;while(i<list.length&&list[i]!=sec)i++;sec=list[(i+1)%list.length];prefs.edit().putInt("sec",sec).apply();home();}));
        add(btn("步长 "+kg(step)+" kg",()->{step=step==1?2:step==2?4:step==4?10:step==10?20:1;prefs.edit().putInt("step",step).apply();home();}));
        heartLabel=btn("读取前台心率",this::heart);add(heartLabel);
        if(live)heartLabel.setText("读取中 · 点按停止");
        add(btn("历史 · 传到手机",this::history));
        add(label("计时请保持本页在前台",12));
    }
    long savedAt=-2000;
    void saveSet(){
        long now=SystemClock.elapsedRealtime();
        if(now-savedAt<1200)return;
        savedAt=now;
        int seq=prefs.getInt("seq",0)+1;
        String code=SetCode.encode(load,reps,seq%1000);
        prefs.edit().putInt("seq",seq).putString("r"+seq,code).putLong("t"+seq,System.currentTimeMillis())
            .remove("r"+(seq-30)).remove("t"+(seq-30)).apply();
        setEnd(System.currentTimeMillis()+sec*1000L);
        Toast.makeText(this,"已记 "+kg(load)+" kg × "+reps,Toast.LENGTH_SHORT).show();
    }
    void history(){
        stopHeart();panel.removeAllViews();scroll.scrollTo(0,0);
        add(btn("‹ 返回训练",this::home));add(label("最近 30 组",15));
        int top=prefs.getInt("seq",0);
        add(btn("清空记录",()->new AlertDialog.Builder(this).setMessage("删除手表上的全部组记录？")
            .setNegativeButton("取消",null).setPositiveButton("删除",(dialog,which)->{
                SharedPreferences.Editor edit=prefs.edit();
                for(int i=top;i>Math.max(0,top-30);i--)edit.remove("r"+i).remove("t"+i);
                edit.apply();history();
            }).show()));
        for(int i=top;i>Math.max(0,top-30);i--){
            String code=prefs.getString("r"+i,null);if(code==null)continue;
            String time=android.text.format.DateFormat.format("MM/dd HH:mm",prefs.getLong("t"+i,0)).toString();
            add(btn(time+"\n"+kg(Integer.parseInt(code.substring(2,6)))+" kg × "+Integer.parseInt(code.substring(6,9)),()->barcode(code)));
        }
    }
    void barcode(String code){
        panel.removeAllViews();scroll.scrollTo(0,0);add(btn("‹ 返回历史",this::history));
        String bits=SetCode.bits(code);
        View bars=new View(this){
            protected void onDraw(Canvas c){
                c.drawColor(Color.WHITE);Paint p=new Paint();int unit=Math.max(1,getWidth()/115);
                int start=(getWidth()-95*unit)/2;
                for(int i=0;i<95;i++)if(bits.charAt(i)=='1')c.drawRect(start+i*unit,0,start+(i+1)*unit,getHeight(),p);
            }
        };
        panel.addView(bars,-1,px(48));add(label(code,14));add(label("手机 → 手表 → 导入",12));
    }
    void adjust(int d){
        long now=System.currentTimeMillis();
        if(deadline>now)setEnd(Math.min(now+1800000,Math.max(0,deadline+d*1000L<=now?0:deadline+d*1000L)));
    }
    void setEnd(long end){
        deadline=end;prefs.edit().putLong("end",end).apply();display();
    }
    void display(){
        long left=deadline-System.currentTimeMillis();
        if(left<=0&&deadline!=0){
            deadline=0;prefs.edit().putLong("end",0).apply();
            if(left>-2500)getSystemService(Vibrator.class).vibrate(VibrationEffect.createOneShot(350,VibrationEffect.DEFAULT_AMPLITUDE));
        }
        if(left>0)getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        long s=(left+999)/1000;
        clock.setText(left>0?String.format(Locale.ROOT,"%02d:%02d",s/60,s%60):"准备训练");
    }
    final Runnable pulse=new Runnable(){public void run(){display();handler.postDelayed(this,350);}};
    void heart(){
        if(live){stopHeart();return;}
        if(checkSelfPermission("android.permission.BODY_SENSORS")!=0){requestPermissions(new String[]{"android.permission.BODY_SENSORS"},8);return;}
        Sensor s=sensors.getDefaultSensor(Sensor.TYPE_HEART_RATE);
        try{live=s!=null&&sensors.registerListener(this,s,SensorManager.SENSOR_DELAY_NORMAL);}catch(SecurityException ignored){live=false;}
        heartLabel.setText(live?"读取中 · 点按停止":"设备未提供心率");
    }
    public void onRequestPermissionsResult(int code,String[] names,int[] grants){
        super.onRequestPermissionsResult(code,names,grants);
        if(code==8&&grants.length>0&&grants[0]==0)heart();
        else heartLabel.setText("未授权 · 重试");
    }
    void stopHeart(){sensors.unregisterListener(this);live=false;heartLabel.setText("读取前台心率");}
    public void onSensorChanged(SensorEvent e){
        if(live&&e.values.length>0)heartLabel.setText(e.accuracy>0&&e.values[0]>0?Math.round(e.values[0])+" bpm · 停止":"等待读数");
    }
    public void onAccuracyChanged(Sensor s,int value){}
    @Override public void onResume(){super.onResume();handler.post(pulse);}
    @Override public void onPause(){handler.removeCallbacks(pulse);stopHeart();super.onPause();}
}
