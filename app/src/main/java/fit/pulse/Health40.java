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
  Instant now=Instant.now();
  fetch(host,LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant(),now,(row,mask)->{
   if(row==null){host.toast(mask==0?"未授予读取权限":"读取失败，请检查健康连接权限与数据来源");return;}
   host.web.evaluateJavascript("healthReply40("+row[0]+","+row[2]+","+row[1]+","+row[3]+","+row[4]+")",null);
  });
 }
 private interface Day { void done(Long[] row,int mask); }
 // Native rows use the same metric order as the dashboard, with local midnight last.
 private static void fetch(Main host,Instant start,Instant end,Day callback){
  try{
   boolean steps=host.checkSelfPermission(NAMES[0])==0,heart=host.checkSelfPermission(NAMES[1])==0,
           sleep=host.checkSelfPermission(NAMES[2])==0,exercise=host.checkSelfPermission(NAMES[3])==0;
   int mask=(steps?1:0)|(sleep?2:0)|(heart?4:0)|(exercise?8:0);
   if(mask==0){callback.done(null,0);return;}
   TimeInstantRangeFilter range=new TimeInstantRangeFilter.Builder().setStartTime(start).setEndTime(end).build();
   AggregateRecordsRequest.Builder<Long> b=new AggregateRecordsRequest.Builder<>(range);
   if(exercise)b.addAggregationType(ExerciseSessionRecord.EXERCISE_DURATION_TOTAL);
   if(steps)b.addAggregationType(StepsRecord.STEPS_COUNT_TOTAL);
   if(heart)b.addAggregationType(HeartRateRecord.BPM_AVG);
   if(sleep)b.addAggregationType(SleepSessionRecord.SLEEP_DURATION_TOTAL);
   host.getSystemService(HealthConnectManager.class).aggregate(b.build(),host.getMainExecutor(),new OutcomeReceiver<AggregateRecordsResponse<Long>,HealthConnectException>(){
    public void onError(HealthConnectException e){if(!host.isDestroyed())callback.done(null,mask);}
    public void onResult(AggregateRecordsResponse<Long> a){
     if(host.isDestroyed())return;
     callback.done(new Long[]{steps?a.get(StepsRecord.STEPS_COUNT_TOTAL):null,
      sleep?a.get(SleepSessionRecord.SLEEP_DURATION_TOTAL):null,heart?a.get(HeartRateRecord.BPM_AVG):null,
      exercise?a.get(ExerciseSessionRecord.EXERCISE_DURATION_TOTAL):null,start.toEpochMilli()},mask);
    }
   });
  }catch(RuntimeException e){callback.done(null,-1);}
 }
 static void week(Main host,int id,boolean ask){
  try{
   if(host.getSystemService(HealthConnectManager.class)==null){finish(host,id,null,0,"unsupported");return;}
   if(ask)for(String permission:NAMES)if(host.checkSelfPermission(permission)!=0){
    host.requestPermissions(NAMES,96);return;
   }
   ZonedDateTime now=ZonedDateTime.now();
   day(host,id,now,0,new org.json.JSONArray(),15);
  }catch(RuntimeException e){finish(host,id,null,0,"error");}
 }
 private static void day(Main host,int id,ZonedDateTime now,int index,org.json.JSONArray rows,int permissions){
  if(host.weekRequest96!=id||host.isDestroyed())return;
  LocalDate date=now.toLocalDate().minusDays(6-index);
  Instant start=date.atStartOfDay(now.getZone()).toInstant();
  Instant end=index==6?now.toInstant():date.plusDays(1).atStartOfDay(now.getZone()).toInstant();
  fetch(host,start,end,(row,mask)->{
   if(row==null){finish(host,id,null,0,mask==0?"denied":"error");return;}
   org.json.JSONArray values=new org.json.JSONArray();
   for(Long v:row)values.put(v==null?org.json.JSONObject.NULL:v);
   rows.put(values);
   if(index==6)finish(host,id,rows,permissions&mask,"ok");
   else day(host,id,now,index+1,rows,permissions&mask);
  });
 }
 private static void finish(Main host,int id,org.json.JSONArray rows,int mask,String status){
  if(host.weekRequest96!=id||host.isDestroyed())return;
  host.weekRequest96=0;
  host.web.evaluateJavascript("weekReply96("+id+","+rows+","+mask+",'"+status+"')",null);
 }
}
