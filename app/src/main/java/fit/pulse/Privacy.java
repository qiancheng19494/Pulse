package fit.pulse;
public final class Privacy extends android.app.Activity {
 @Override public void onCreate(android.os.Bundle state){
  super.onCreate(state);
  android.widget.TextView v=new android.widget.TextView(this);
  v.setTextSize(18);v.setPadding(50,110,50,50);
  v.setText("律动 · 健康连接\n\n仅在你点击读取时获取今天的步数、平均心率（全天至今或最近 15 分钟内）、睡眠时长与运动时长。默认只在本次使用中预览，健康连接数据不会随训练备份上传或交给 AI。\n\n选择保存快照后，本机保留最近七个自然日的每日汇总，设备上的其他使用者也可能看到。可在「健康与运动」底部清除，系统原始数据不会受到影响。\n\n可随时在系统健康连接中撤销授权。");
  android.widget.ScrollView scroll=new android.widget.ScrollView(this);
  scroll.addView(v);setContentView(scroll);
 }
}
