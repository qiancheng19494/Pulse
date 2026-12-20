package fit.pulse;
public final class Privacy extends android.app.Activity {
 @Override public void onCreate(android.os.Bundle state){
  super.onCreate(state);
  android.widget.TextView v=new android.widget.TextView(this);
  v.setTextSize(18);v.setPadding(50,110,50,50);
  v.setText("律动 · 健康连接\n\n仅在你点击读取时获取今天的步数、平均心率（全天至今或最近 15 分钟内）和睡眠时长，用于当日预览。不会保存在律动数据库，不会上传、分享或交给 AI。可随时在系统健康连接中撤销授权。");
  setContentView(v);
 }
}
