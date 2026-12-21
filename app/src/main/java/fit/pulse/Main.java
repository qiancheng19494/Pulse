package fit.pulse;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.util.Base64;
import android.webkit.*;
import java.io.ByteArrayOutputStream;

public final class Main extends Activity implements ValueCallback<String> {
    WebView web;
    int weekRequest96;
    private final SetLink setLink=new SetLink(this,value->web.evaluateJavascript("receiveSet90("+org.json.JSONObject.quote(value)+")",null));
    @Override protected void onStop(){setLink.stop();super.onStop();}
    TrainingBoard board;
    private final Coach coach=new Coach(this);
    ValueCallback<Uri[]> chooser;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        restShortcut="fit.pulse.REST".equals(getIntent().getAction());
        shortcut="fit.pulse.WORKOUT".equals(getIntent().getAction());
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setBackgroundColor(0xff000000);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(true);
        web.addJavascriptInterface(new RestAlert(), "Pulse");
        web.addJavascriptInterface(new Cloud(this),"Cloud");
        web.addJavascriptInterface(coach,"Coach");
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest request){return true;}
        });
        web.setWebChromeClient(new Chrome(this));
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }
    PermissionRequest cameraRequest;
    private volatile boolean shortcut,restShortcut;
    private volatile String cue;
    void requestCamera(PermissionRequest p){
        if(cameraRequest!=null||!"file:///android_asset/index.html".equals(web.getUrl())||!"file".equals(p.getOrigin().getScheme())||p.getResources().length!=1||!PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(p.getResources()[0])){p.deny();return;}
        if(checkSelfPermission("android.permission.CAMERA")==0){p.grant(p.getResources());return;}
        cameraRequest=p;requestPermissions(new String[]{"android.permission.CAMERA"},90);
    }
    @Override public void onRequestPermissionsResult(int code,String[] names,int[] granted){
        super.onRequestPermissionsResult(code,names,granted);
        setLink.permission(code,granted);
        if(code==90&&cameraRequest!=null){
            PermissionRequest p=cameraRequest;cameraRequest=null;
            if(granted.length>0&&granted[0]==0&&"file:///android_asset/index.html".equals(web.getUrl()))p.grant(p.getResources());else p.deny();
        }
        if(code==96&&weekRequest96>0&&android.os.Build.VERSION.SDK_INT>=34)Health40.week(this,weekRequest96,false);
        if(code==91&&android.os.Build.VERSION.SDK_INT>=34)Health40.read(this);
        if(code==92){
            if(granted.length>0&&granted[0]==0)launchPhoto();else if(chooser!=null){chooser.onReceiveValue(null);chooser=null;}
        }
    }
    void launchPhoto(){
        try{
            if(checkSelfPermission("android.permission.CAMERA")!=0)requestPermissions(new String[]{"android.permission.CAMERA"},92);
            else startActivityForResult(new Intent("android.media.action.IMAGE_CAPTURE"),1);
        }catch(Exception e){if(chooser!=null)chooser.onReceiveValue(null);chooser=null;toast("相机不可用");}
    }
    
    @Override protected void onNewIntent(Intent in){
        super.onNewIntent(in);
        if("fit.pulse.REST".equals(in.getAction()))
            web.evaluateJavascript("if(typeof return94==='function')return94()",null);
        else if("fit.pulse.WORKOUT".equals(in.getAction()))
            web.evaluateJavascript("if($('mask').hidden){date=new Date();render();train()}",null);
    }
    private String exportText;
    public final class RestAlert {
        @JavascriptInterface public void shareInvite(String text){
            if(text==null||text.trim().isEmpty()||text.length()>240)return;
            runOnUiThread(()->{
                if(isFinishing()||isDestroyed())return;
                Intent invite=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,text);
                try{startActivity(Intent.createChooser(invite,"邀请搭子"));}
                catch(RuntimeException e){toast("未找到分享应用");}
            });
        }
        @JavascriptInterface public void trainingBoard(String json){
            if(json==null||json.length()>30000)return;
            runOnUiThread(()->{
                if(isFinishing()||isDestroyed())return;
                try{
                    org.json.JSONObject data=new org.json.JSONObject(json);
                    if(board!=null)board.dialog.dismiss();
                    board=new TrainingBoard(Main.this,data.optBoolean("light"),data.optInt("theme"));
                    board.show(data);
                }catch(org.json.JSONException e){toast("无法读取训练计划");}
            });
        }
        @JavascriptInterface public void boardClock(int token,long end,int seconds,boolean paused,boolean record){
            runOnUiThread(()->{if(board!=null)board.clock(token,end,seconds,paused,record);});
        }
        @JavascriptInterface public int diagnosticCount(){
            android.content.SharedPreferences p=getSharedPreferences("diagnostics",0);
            return p.getBoolean("on",false)?p.getInt("count",0):-1;
        }
        @JavascriptInterface public void diagnostics(boolean enabled){
            getSharedPreferences("diagnostics",0).edit().clear().putBoolean("on",enabled).apply();
        }
        @JavascriptInterface public void progress50(boolean visible,int done,int total){
            if(done<0||done>total||total>100000)return;
            runOnUiThread(()->{if(!isDestroyed())WorkoutWidget.publish(Main.this,visible,done,total);});
        }
        @JavascriptInterface public void setScreen50(String title,String progress,String goal,String unit,int kg,int n,int step){
            setScreen60(title,progress,goal,unit,kg,n,step,0,0,"");
        }
        @JavascriptInterface public void setScreen60(String title,String progress,String goal,String unit,int kg,int n,int step,int prevKg,int prevN,String label){
            if(prevKg<0||prevKg>200000||prevN<0||prevN>7200||label==null||label.length()>10)return;
            if(title==null||title.length()>150||progress==null||progress.length()>100||goal==null||goal.length()>160||unit==null||unit.length()>8||kg<0||kg>200000||n<1||n>7200||step<1||step>1000)return;
            runOnUiThread(()->{
                if(isDestroyed()||isFinishing())return;
                Intent in=new Intent().setClassName(Main.this,"fit.pulse.SetScreen")
                    .putExtra("name",title).putExtra("progress",progress).putExtra("goal",goal).putExtra("unit",unit)
                    .putExtra("kg",kg).putExtra("n",n).putExtra("step",step).putExtra("prevKg",prevKg).putExtra("prevN",prevN).putExtra("label",label);
                startActivityForResult(in,95);
            });
        }
        @JavascriptInterface public void cue(String s){cue=s==null?null:s.substring(0,Math.min(100,s.length()));}
        @JavascriptInterface public void pip(long end){
            runOnUiThread(()->{if(end>System.currentTimeMillis())try{
                startActivity(new Intent().setClassName(Main.this,"fit.pulse.RestScreen").putExtra("end",end));
            }catch(Exception e){toast("设备暂不支持小窗");}});
        }
        @JavascriptInterface public void listen(){
            runOnUiThread(()->{try{
                Intent i=new Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,"free_form")
                    .putExtra(android.speech.RecognizerIntent.EXTRA_PREFER_OFFLINE,true)
                    .putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE,"zh-CN");
                startActivityForResult(i,93);
            }catch(Exception e){toast("未安装系统语音识别服务");}});
        }
        @JavascriptInterface public void recentHeart(){
            runOnUiThread(()->{if(android.os.Build.VERSION.SDK_INT>=34)Health40.recent(Main.this);else toast("健康连接需要 Android 14 或以上版本");});
        }
        @JavascriptInterface public void receiveSet(){runOnUiThread(()->setLink.choose(null));}
        @JavascriptInterface public void healthWeek96(int id){
            runOnUiThread(()->{
                if(id<=0||isDestroyed())return;
                if(android.os.Build.VERSION.SDK_INT<34){web.evaluateJavascript("weekReply96("+id+",null,0,'unsupported')",null);return;}
                weekRequest96=id;
                Health40.week(Main.this,id,true);
            });
        }
        @JavascriptInterface public void cancelWeek96(int id){
            runOnUiThread(()->{if(id==weekRequest96)weekRequest96=0;});
        }
        @JavascriptInterface public void health(){
            runOnUiThread(()->{if(android.os.Build.VERSION.SDK_INT>=34)Health40.ask(Main.this);else toast("健康连接需要 Android 14 或以上版本");});
        }
        @JavascriptInterface public void poster(String png){
            if(png==null||png.length()>4000000||!png.startsWith("iVBOR"))return;
            runOnUiThread(()->{
                exportText=png;
                try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/png").putExtra(Intent.EXTRA_TITLE,"Pulse.png"),94);}
                catch(Exception e){exportText=null;toast("无法创建图片");}
            });
        }
        @JavascriptInterface public boolean media(int direction){
            if(direction < -1 || direction > 1)return false;
            int key=direction<0?android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS:
                direction>0?android.view.KeyEvent.KEYCODE_MEDIA_NEXT:android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE;
            try{
                android.media.AudioManager audio=getSystemService(android.media.AudioManager.class);
                if(audio==null)return false;
                long now=android.os.SystemClock.uptimeMillis();
                audio.dispatchMediaKeyEvent(new android.view.KeyEvent(now,now,android.view.KeyEvent.ACTION_DOWN,key,0));
                audio.dispatchMediaKeyEvent(new android.view.KeyEvent(now,now,android.view.KeyEvent.ACTION_UP,key,0));
                return true;
            }catch(RuntimeException e){return false;}
        }
        @JavascriptInterface public String wristMode(){return new WatchBridge(Main.this).mode();}
        @JavascriptInterface public boolean alertsAllowed(){return new WatchBridge(Main.this).allowed();}
        @JavascriptInterface public void wristSet(String mode){new WatchBridge(Main.this).configure(mode);}
        @JavascriptInterface public boolean wristTest(){return new WatchBridge(Main.this).alert(true);}
        @JavascriptInterface public void enableNotifications(){
            runOnUiThread(()->{
                if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0){
                    requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},77);
                }else{
                    Intent settings=new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName());
                    try{startActivity(settings);}catch(Exception e){toast("请在系统设置中允许律动显示通知");}
                }
            });
        }
        @JavascriptInterface public boolean openRest94(){boolean value=restShortcut;restShortcut=false;return value;}
        @JavascriptInterface public boolean openWorkout(){boolean value=shortcut;shortcut=false;return value;}
        @JavascriptInterface public String changes(){
            android.content.SharedPreferences prefs=getSharedPreferences("rest",0);
            String delta=prefs.getString("delta","");
            if(!delta.isEmpty())prefs.edit().remove("delta").apply();
            return delta;
        }
        @JavascriptInterface public void schedule(int seconds,boolean sound,boolean buzz){
            schedulePlus(seconds,sound,buzz,false,false,System.currentTimeMillis()+1000L*seconds);
        }
        @JavascriptInterface public void duoBuzz42(int who){
            runOnUiThread(()->{
                if(isDestroyed()||!hasWindowFocus())return;
                android.os.Vibrator motor=getSystemService(android.os.Vibrator.class);
                if(motor!=null&&motor.hasVibrator())motor.vibrate(android.os.VibrationEffect.createWaveform(who==1?new long[]{0,100,80,100}:new long[]{0,160},-1));
            });
        }
        private volatile boolean five41;
        @JavascriptInterface public void countdown41(boolean on){five41=on;}
        @JavascriptInterface public void schedulePlus(int seconds,boolean sound,boolean buzz,boolean early,boolean voice,long end){
            runOnUiThread(()->{
                if(isDestroyed())return;
                Intent timer=new Intent(Main.this,RestService.class);
                getSharedPreferences("rest",0).edit().putLong("active",seconds>0?end:0).apply();
                if(seconds<1||seconds>1800){stopService(timer);return;}
                try{
                    startForegroundService(timer.putExtra("five41",five41).putExtra("cue",cue).putExtra("early",early).putExtra("voice",voice).putExtra("end",end).putExtra("seconds",seconds).putExtra("sound",sound).putExtra("buzz",buzz));
                }catch(RuntimeException e){toast("无法启动锁屏计时，请保持应用在前台");}
            });
        }
        @JavascriptInterface public void exportData(String encrypted){
            if(encrypted==null||encrypted.length()>20000000)return;
            runOnUiThread(()->{
                exportText=encrypted;
                Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("application/octet-stream").putExtra(Intent.EXTRA_TITLE,"Pulse-"+System.currentTimeMillis()+".pulse");
                try{startActivityForResult(intent,80);}catch(Exception e){exportText=null;toast("无法打开文件选择器");}
            });
        }
        @JavascriptInterface public void importData(){
            runOnUiThread(()->{
                Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                try{startActivityForResult(intent,81);}catch(Exception e){toast("无法打开文件选择器");}
            });
        }
    }
    void toast(String message){
        runOnUiThread(()->android.widget.Toast.makeText(this,message,android.widget.Toast.LENGTH_LONG).show());
    }
    private void fileResult(int code,int status,Intent data){
        final String content=exportText;exportText=null;
        if(status!=RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();
        if(!"content".equals(uri.getScheme())){toast("不支持此文件来源");return;}
        new Thread(()->{
            try{
                if(code==80||code==94){
                    if(content==null)throw new java.io.IOException();
                    try(java.io.OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
                        out.write(code==94?Base64.decode(content,Base64.DEFAULT):content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    }
                    toast(code==94?"海报已保存":"加密备份已保存");
                }else{
                    try(java.io.InputStream stream=getContentResolver().openInputStream(uri)){
                        ByteArrayOutputStream buf=new ByteArrayOutputStream();
                        byte[] block=new byte[8192];int n;
                        while((n=stream.read(block))!=-1){
                            if(buf.size()+n>20000000)throw new java.io.IOException();
                            buf.write(block,0,n);
                        }
                        String text=Base64.encodeToString(buf.toByteArray(),Base64.NO_WRAP);
                        runOnUiThread(()->{
                            if(!isDestroyed())web.evaluateJavascript("readBackup(atob('"+text+"'))",null);
                        });
                    }
                }
            }catch(Exception e){toast("文件处理失败，请检查文件大小与存储权限");}
        },"PulseFile").start();
    }
    @Override protected void onDestroy() {
        if(board!=null)board.dialog.dismiss();
        coach.close();

        web.destroy();
        super.onDestroy();
    }
    @Override public void onBackPressed() {
        web.evaluateJavascript("androidBack()",this);
    }
    @Override public void onReceiveValue(String result) {
        if ("false".equals(result)) finish();
    }
    @Override public void onActivityResult(int code,int status,Intent data) {
        super.onActivityResult(code,status,data);
        if(code==95){
            if(status==RESULT_OK&&data!=null){
                web.evaluateJavascript("setResult50("+data.getIntExtra("kg",-1)+","+data.getIntExtra("n",0)+","+data.getIntExtra("e",0)+")",null);
            }else web.evaluateJavascript("setResult50(-1,0,0)",null);
            return;
        }
        if(code==93){
            if(status==RESULT_OK&&data!=null){
                java.util.ArrayList<String> a=data.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);
                if(a!=null&&!a.isEmpty())web.evaluateJavascript("heard40("+org.json.JSONObject.quote(a.get(0))+")",null);
            }
            return;
        }
        if(code==80||code==81||code==94){fileResult(code,status,data);return;}
        if(chooser==null)return;
        ValueCallback<Uri[]> cb=chooser;
        chooser=null;
        if(code==2){
            cb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(status,data));
            return;
        }
        cb.onReceiveValue(null);
        if(status!=RESULT_OK || data==null || data.getExtras()==null)return;
        Bitmap image=(Bitmap)data.getExtras().get("data");
        if(image==null)return;
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        image.compress(Bitmap.CompressFormat.JPEG,85,bytes);
        String url=Base64.encodeToString(bytes.toByteArray(),Base64.NO_WRAP);
        web.evaluateJavascript("receivePhoto('data:image/jpeg;base64,"+url+"')",null);
    }
}
final class Chrome extends WebChromeClient {
    final Main host;
    Chrome(Main activity){host=activity;}
    @Override public void onPermissionRequest(PermissionRequest p){host.requestCamera(p);}
    @Override public void onPermissionRequestCanceled(PermissionRequest p){if(host.cameraRequest==p)host.cameraRequest=null;}
    @Override public boolean onShowFileChooser(WebView view,ValueCallback<Uri[]> cb,FileChooserParams params){
        host.chooser=cb;
        try {
            if(params.isCaptureEnabled()) host.launchPhoto();
            else host.startActivityForResult(params.createIntent(),2);
        } catch(RuntimeException e){
            host.chooser=null;
            cb.onReceiveValue(null);
            view.evaluateJavascript("alert('无法调用相机，请尝试从相册选择。')",null);
        }
        return true;
    }
}
