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
    long deadline,paused;
    TextView pauseButton;
    View timeControls;
    final fit.pulse.SetLink link=new fit.pulse.SetLink(this,value->{});
    @Override protected void onStop(){link.stop();super.onStop();}
    android.graphics.drawable.GradientDrawable capsule(int color){
        android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();
        g.setCornerRadius(px(24));g.setColor(color);return g;
    }
    final class Dial extends TextView {
        final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
        Dial(){super(Wrist.this);setTextColor(Color.WHITE);setGravity(Gravity.CENTER);setTextSize(20);setTypeface(Typeface.DEFAULT_BOLD);}
        @Override protected void onDraw(Canvas c){
            int pad=px(4);float r=Math.min(getHeight(),getWidth())/2f-pad,x=getWidth()/2f,y=getHeight()/2f;
            pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(px(5));pen.setStrokeCap(Paint.Cap.ROUND);
            pen.setColor(0xff28282c);c.drawCircle(x,y,r,pen);
            float fraction=Math.min(1f,Math.max(0L,paused>0?paused:deadline-System.currentTimeMillis())/(1000f*sec));
            pen.setColor(paused>0?0xffff9f0a:accent());
            c.drawArc(x-r,y-r,x+r,y+r,-90,360*fraction,false,pen);
            super.onDraw(c);
        }
    }
    SensorManager sensors;
    boolean live;
    Handler handler=new Handler(Looper.getMainLooper());
    int px(int dp){return Math.round(dp*getResources().getDisplayMetrics().density);}
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        prefs=getSharedPreferences("wrist",0);
        load=prefs.getInt("load",0);reps=prefs.getInt("reps",10);
        step=prefs.getInt("step",4);sec=prefs.getInt("sec",90);
        paused=prefs.getLong("paused",0);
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
        t.setFocusable(true);t.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x44ffffff),capsule(0xff1c1c1e),null));
        t.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);action.run();});
        return t;
    }
    void add(View v){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=px(4);panel.addView(v,lp);}
    void line(View... cells){
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
        for(View t:cells){
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,t==loadLabel||t==repLabel?1.8f:1f);
            lp.setMargins(px(1),0,px(1),0);row.addView(t,lp);
        }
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
        TextView title=label("律动   ·   "+brand(),13);
        title.setTextColor(accent());title.setTypeface(Typeface.DEFAULT_BOLD);add(title);
        clock=new Dial();panel.addView(clock,-1,px(96));
        pauseButton=btn("暂停",()->{
            if(paused>0)setEnd(System.currentTimeMillis()+paused);
            else if(deadline>0)storeTime(0,Math.max(0,deadline-System.currentTimeMillis()));
        });
        add(pauseButton);
        line(btn("−15s",()->adjust(-15)),btn("跳过",()->setEnd(0)),btn("＋15s",()->adjust(15)));
        timeControls=panel.getChildAt(panel.getChildCount()-1);display();
        loadLabel=btn("",()->change(0,0));repLabel=btn("",()->change(1,0));
        line(btn("−",()->change(0,-1)),loadLabel,btn("＋",()->change(0,1)));
        line(btn("−",()->change(1,-1)),repLabel,btn("＋",()->change(1,1)));change(focus,0);
        TextView done=btn("记一组 · 休 "+sec+"s",this::saveSet);
        done.setBackground(capsule(accent()));done.setTextColor(Color.BLACK);add(done);
        add(btn("仅计时 "+sec+" 秒",()->setEnd(System.currentTimeMillis()+sec*1000L)));
        add(btn("休息时长 · "+sec+"s",()->{int[] list=presets();int i=0;while(i<list.length&&list[i]!=sec)i++;sec=list[(i+1)%list.length];prefs.edit().putInt("sec",sec).apply();home();}));
        add(btn("步长 "+kg(step)+" kg",()->{step=step==1?2:step==2?4:step==4?10:step==10?20:1;prefs.edit().putInt("step",step).apply();home();}));
        heartLabel=btn("读取前台心率",this::heart);add(heartLabel);
        if(live)heartLabel.setText("读取中 · 点按停止");
        add(btn("历史 · 传到手机",this::history));
        add(label("后台振动可能延迟，心率仅在前台读取",12));
    }
    long savedAt=-2000;
    void saveSet(){
        long now=SystemClock.elapsedRealtime();
        if(now-savedAt<1200)return;
        savedAt=now;
        if(deadline>System.currentTimeMillis()||paused>0){
            new AlertDialog.Builder(this).setMessage("结束休息并记录新的一组？")
                .setNegativeButton("取消",null).setPositiveButton("记组",(d,w)->commitSet()).show();
        }else commitSet();
    }
    void commitSet(){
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
        String last=prefs.getString("r"+top,null);
        if(last!=null)add(btn("发送最近一组",()->barcode(last)));
        for(int n=3;n>=2;n--){
            String batch=recentBatch(top,n);
            if(batch!=null)add(btn("合并最近 "+n+" 组",()->barcode(batch)));
        }
        add(label("合并前请确认是同一动作",12));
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
    String recentBatch(int top,int n){
        int weight=-1;int[] counts=new int[3];long previous=0;
        for(int j=0;j<n;j++){
            int id=top-n+1+j;
            String row=prefs.getString("r"+id,null);
            long at=prefs.getLong("t"+id,0);
            if(row==null||at<previous||(j>0&&at-previous>1800000L))return null;
            previous=at;
            int value=Integer.parseInt(row.substring(2,6));
            if(j>0&&weight!=value)return null;
            weight=value;counts[j]=Integer.parseInt(row.substring(6,9));
            if(counts[j]>99)return null;
        }
        return SetCode.batch(weight,counts[0],counts[1],counts[2]);
    }
    void barcode(String code){
        panel.removeAllViews();scroll.scrollTo(0,0);add(btn("‹ 返回历史",this::history));
        if(code.startsWith("29")){
            String counts=code.substring(6,8)+" / "+code.substring(8,10);
            if(!code.substring(10,12).equals("00"))counts+=" / "+code.substring(10,12);
            add(label(kg(Integer.parseInt(code.substring(2,6)))+" kg · "+counts+" 次",13));
        }
        if(code.startsWith("28"))add(label(kg(Integer.parseInt(code.substring(2,6)))+" kg × "+Integer.parseInt(code.substring(6,9))+" 次",15));
        add(btn("蓝牙发送",()->link.choose(code)));
        String bits=SetCode.bits(code);
        View bars=new View(this){
            protected void onDraw(Canvas c){
                c.drawColor(Color.WHITE);Paint p=new Paint();int unit=Math.max(1,getWidth()/115);
                int start=(getWidth()-95*unit)/2;
                for(int i=0;i<95;i++)if(bits.charAt(i)=='1')c.drawRect(start+i*unit,0,start+(i+1)*unit,getHeight(),p);
            }
        };
        panel.addView(bars,-1,px(48));add(label(code,14));add(label("手机先开启接收",12));
    }
    void adjust(int d){
        long now=System.currentTimeMillis();
        if(paused>0){storeTime(0,Math.max(0,Math.min(1800000L,paused+d*1000L)));return;}
        if(deadline>now)setEnd(Math.min(now+1800000,Math.max(0,deadline+d*1000L<=now?0:deadline+d*1000L)));
    }
    void setEnd(long end){
        storeTime(end,0);
        if(end>0)scroll.post(()->scroll.fullScroll(View.FOCUS_UP));
    }
    void storeTime(long end,long remaining){
        deadline=end;paused=remaining;
        prefs.edit().putLong("end",end).putLong("paused",remaining).apply();
        if(!RestWake.arm(this,end)&&end>0)Toast.makeText(this,"无法安排后台提醒，请保持前台",Toast.LENGTH_LONG).show();
        display();
    }
    void display(){
        long left=deadline-System.currentTimeMillis();
        if(left<=0&&deadline!=0){RestWake.finish(this,deadline);deadline=0;}
        int visibility=left>0||paused>0?View.VISIBLE:View.GONE;
        clock.setVisibility(visibility);pauseButton.setVisibility(visibility);timeControls.setVisibility(visibility);
        pauseButton.setText(paused>0?"继续":"暂停");
        long s=(Math.max(left,paused)+999)/1000;
        clock.setText(s>0?String.format(Locale.ROOT,"%02d:%02d",s/60,s%60):"就绪");
        clock.invalidate();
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
        if(code==902){link.permission(code,grants);return;}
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
