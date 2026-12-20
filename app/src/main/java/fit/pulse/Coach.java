package fit.pulse;

import android.app.AlertDialog;
import android.text.InputType;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.widget.EditText;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.net.ssl.HttpsURLConnection;

/** Personal-use adapter. Keys are entered in a native dialog and stay in RAM only. */
public final class Coach {
    private final Main host;
    private String key;
    private final AtomicBoolean running = new AtomicBoolean();
    private volatile HttpsURLConnection active;
    private volatile boolean closed;
    Coach(Main host) { this.host=host; }
    @JavascriptInterface public synchronized boolean ready() {
        return key!=null;
    }
    @JavascriptInterface public synchronized void forget() {
        key=null;
    }
    @JavascriptInterface public void configure() {
        if(closed)return;
        host.runOnUiThread(()->{
            if(closed)return;
            EditText input=new EditText(host);
            input.setSingleLine(true);
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            input.setHint("API Key");
            AlertDialog dialog=new AlertDialog.Builder(host)
                .setTitle("DeepSeek API Key")
                .setMessage("只在本次应用会话中使用。退出进程后需要重新输入。调用按服务商规则计费。")
                .setView(input).setNegativeButton("取消",null)
                .setPositiveButton("使用密钥",(d,w)->{
                    String token=input.getText().toString().trim();
                    input.setText("");
                    if(token.length()<10 || !token.matches("[!-~]+")){
                        android.widget.Toast.makeText(host,"密钥格式无效",android.widget.Toast.LENGTH_SHORT).show();
                        return;
                    }
                    synchronized(Coach.this){key=token;}
                    host.web.evaluateJavascript("keyChanged()",null);
                }).create();
            dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            dialog.show();
        });
    }
    @JavascriptInterface public synchronized void send(int id,String prompt,String photo){
        if(closed)return;
        if(!ready()){reply(id,"","请先配置 API Key");return;}
        if(prompt==null || prompt.length()>12000 || photo==null || photo.length()>1500000 ||
                (!photo.isEmpty()&&!photo.startsWith("data:image/jpeg;base64,"))){
            reply(id,"","请求太大或图片格式无效，请更换图片或缩短问题");return;
        }
        if(!running.compareAndSet(false,true)){reply(id,"","上一条请求仍在处理中");return;}
        String token=key;
        new Thread(()->{
            String result="",error="",usage="null";
            HttpsURLConnection con=null;
            try{
                if(closed)return;
                JSONObject payload=new JSONObject();
                payload.put("model","deepseek-flash");
                JSONArray content=new JSONArray().put(new JSONObject().put("type","text").put("text",prompt));
                if(!photo.isEmpty())content.put(new JSONObject().put("type","image_url")
                        .put("image_url",new JSONObject().put("url",photo)));
                payload.put("messages",new JSONArray().put(new JSONObject().put("role","user").put("content",content)));
                payload.put("max_tokens",1600).put("thinking",new JSONObject().put("type","disabled"));
                if(!photo.isEmpty() && !prompt.startsWith("只分析健身内容"))payload.put("response_format",new JSONObject().put("type","json_object"));
                URL url=new URL("https://api.deepseek.com/chat/completions");
                con=(HttpsURLConnection)url.openConnection();
                active=con;
                con.setInstanceFollowRedirects(false);con.setUseCaches(false);
                con.setConnectTimeout(12000);con.setReadTimeout(60000);
                con.setRequestMethod("POST");con.setDoOutput(true);
                con.setRequestProperty("Content-Type","application/json");
                con.setRequestProperty("Authorization","Bearer "+token);
                byte[] data=payload.toString().getBytes(StandardCharsets.UTF_8);
                con.setFixedLengthStreamingMode(data.length);
                try(OutputStream out=con.getOutputStream()){out.write(data);}
                int status=con.getResponseCode();
                if(status!=200){
                    error=status==401?"密钥无效或已失效":status==402?"账户余额不足":status==429?"请求受限或额度不足":status==403?"无访问权限，请检查账户和服务地区":"服务暂不可用或请求不受支持（"+status+"）";
                }else{
                    ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                    try(InputStream in=con.getInputStream()){
                        byte[] block=new byte[4096];int n;
                        while((n=in.read(block))!=-1){
                            if(bytes.size()+n>500000)throw new org.json.JSONException("size");
                            bytes.write(block,0,n);
                        }
                    }
                    JSONObject body=new JSONObject(bytes.toString("UTF-8"));
                    JSONObject u=body.optJSONObject("usage");
                    if(u!=null && u.has("prompt_tokens") && u.has("completion_tokens")){
                        usage=new JSONArray().put(u.optInt("prompt_tokens",-1))
                            .put(u.optInt("completion_tokens",-1))
                            .put(u.optInt("prompt_cache_hit_tokens",-1)).toString();
                    }
                    result=body.getJSONArray("choices")
                        .getJSONObject(0).getJSONObject("message").optString("content","").trim();
                    if(result.isEmpty()||"null".equals(result))error="没有收到有效内容，请重试";
                }
            }catch(java.net.SocketTimeoutException e){error="请求超时，请稍后再试";}
            catch(org.json.JSONException e){error="无法读取服务返回的内容";}
            catch(Exception e){error="连接失败，请检查网络及服务可用性";}
            finally{if(con!=null)con.disconnect();active=null;running.set(false);}
            reply(id,result,error,usage);
        },"PulseCoach").start();
    }
    private void reply(int id,String text,String error){reply(id,text,error,"null");}
    private void reply(int id,String text,String error,String usage){
        host.runOnUiThread(()->{
            if(!closed)host.web.evaluateJavascript("aiReply("+id+","+JSONObject.quote(text)+","+JSONObject.quote(error)+","+usage+")",null);
        });
    }
    synchronized void close(){
        closed=true;key=null;
        HttpsURLConnection con=active;
        if(con!=null)new Thread(con::disconnect).start();
    }
}
