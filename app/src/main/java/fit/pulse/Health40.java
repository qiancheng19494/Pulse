package fit.pulse;
import android.health.connect.*;
import android.health.connect.datatypes.*;
import android.os.OutcomeReceiver;
import java.time.*;

final class Health40 {
 static final String[] NAMES={"android.permission.health.READ_STEPS","android.permission.health.READ_HEART_RATE","android.permission.health.READ_SLEEP","android.permission.health.READ_EXERCISE"};
 static void ask(Main host){
  try{
   if(host.getSystemService(HealthConnectManager.class)==null){host.toast("本设备没有健康连接服务");return;}
   for(String s:NAMES)if(host.checkSelfPermission(s)!=0){host.requestPermissions(NAMES,91);return;}
   read(host);
  }catch(Exception e){host.toast("无法打开健康连接");}
 }
 static void recent(Main host){
  try{
   if(host.checkSelfPermission(NAMES[1])!=0){
    host.toast("请先在健康连接中授权心率读取");return;
   }
   Instant now=Instant.now();
   Instant midnight=LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant();
   Instant start=now.minusSeconds(900);
   if(start.isBefore(midnight))start=midnight;
   TimeInstantRangeFilter range=new TimeInstantRangeFilter.Builder().setStartTime(start).setEndTime(now).build();
   AggregateRecordsRequest.Builder<Long> b=new AggregateRecordsRequest.Builder<>(range);
   b.addAggregationType(HeartRateRecord.BPM_AVG);
   host.getSystemService(HealthConnectManager.class).aggregate(b.build(),host.getMainExecutor(),new OutcomeReceiver<AggregateRecordsResponse<Long>,HealthConnectException>(){
    public void onError(HealthConnectException e){host.toast("暂未读取到近期心率");}
    public void onResult(AggregateRecordsResponse<Long> r){
     if(!host.isDestroyed())host.web.evaluateJavascript("recentHeart70("+r.get(HeartRateRecord.BPM_AVG)+","+now.toEpochMilli()+")",null);
    }
   });
  }catch(RuntimeException e){host.toast("健康连接不可用");}
 }
 static void read(Main host){
  try{
   java.time.Instant start=LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant();
   AggregateRecordsRequest.Builder<Long> b=new AggregateRecordsRequest.Builder<>(TimeInstantRangeFilter.class.cast(new TimeInstantRangeFilter.Builder().setStartTime(start).setEndTime(Instant.now()).build()));
   boolean steps=host.checkSelfPermission(NAMES[0])==0,heart=host.checkSelfPermission(NAMES[1])==0,sleep=host.checkSelfPermission(NAMES[2])==0;
   boolean exercise=host.checkSelfPermission(NAMES[3])==0;
   if(!steps&&!heart&&!sleep&&!exercise){host.toast("未授予读取权限");return;}
   if(exercise)b.addAggregationType(ExerciseSessionRecord.EXERCISE_DURATION_TOTAL);
   if(steps)b.addAggregationType(StepsRecord.STEPS_COUNT_TOTAL);
   if(heart)b.addAggregationType(HeartRateRecord.BPM_AVG);
   if(sleep)b.addAggregationType(SleepSessionRecord.SLEEP_DURATION_TOTAL);
   host.getSystemService(HealthConnectManager.class).aggregate(b.build(),host.getMainExecutor(),new OutcomeReceiver<AggregateRecordsResponse<Long>,HealthConnectException>(){
    public void onError(HealthConnectException e){host.toast("读取失败，请检查健康连接权限与数据来源");}
    public void onResult(AggregateRecordsResponse<Long> a){
     if(host.isDestroyed())return;
     Long count=steps?a.get(StepsRecord.STEPS_COUNT_TOTAL):null;
     Long bpm=heart?a.get(HeartRateRecord.BPM_AVG):null;
     Long ms=sleep?a.get(SleepSessionRecord.SLEEP_DURATION_TOTAL):null;
     Long exerciseMs=exercise?a.get(ExerciseSessionRecord.EXERCISE_DURATION_TOTAL):null;
     host.web.evaluateJavascript("healthReply40("+count+","+bpm+","+ms+","+exerciseMs+","+start.toEpochMilli()+")",null);
    }
   });
  }catch(Exception e){host.toast("本机暂时无法读取健康连接");}
 }
}
