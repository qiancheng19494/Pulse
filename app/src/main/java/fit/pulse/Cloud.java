package fit.pulse;
import android.webkit.JavascriptInterface;
import android.content.Intent;
import android.content.pm.*;
import android.net.Uri;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.Arrays;
import org.json.JSONObject;
import javax.net.ssl.HttpsURLConnection;

public final class Cloud {
    private final Main host;
    private static final String SITE="https://wuyolo.com/pulse/";
    Cloud(Main h){host=h;}
    byte[] fetch(String path,String body,String token,int cap)throws Exception{
        HttpsURLConnection c=(HttpsURLConnection)new URL(SITE+path).openConnection();
        c.setConnectTimeout(8000);c.setReadTimeout(20000);c.setInstanceFollowRedirects(false);c.setUseCaches(false);
        try{
            if(body!=null){
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type","application/json");
                if(token.matches("[a-zA-Z0-9_-]{43}"))c.setRequestProperty("Authorization","Bearer "+token);
                byte[] data=body.getBytes("UTF-8");
                c.setFixedLengthStreamingMode(data.length);
                try(OutputStream o=c.getOutputStream()){o.write(data);}
            }
            int code=c.getResponseCode();
            if(code!=200&&code!=400)throw new IOException();
            try(InputStream in=code==200?c.getInputStream():c.getErrorStream()){
                ByteArrayOutputStream buf=new ByteArrayOutputStream();
                byte[] part=new byte[8192];int n;
                while((n=in.read(part))!=-1){if(buf.size()+n>cap)throw new IOException();buf.write(part,0,n);}
                return buf.toByteArray();
            }
        }finally{c.disconnect();}
    }
    void js(String s){host.runOnUiThread(()->{if(!host.isDestroyed())host.web.evaluateJavascript(s,null);});}
    @JavascriptInterface public void post(int id,String action,String body,String token){
        if(!action.matches("login|register|mail|put|get|logout|note|admin|partners|manage")||body.length()>7210000)return;
        new Thread(()->{
            try{String response=new String(fetch("api/"+action,body,token,7300000),"UTF-8");
                js("remoteReply("+id+","+JSONObject.quote(response)+")");
            }catch(Exception e){js("remoteReply("+id+",'')");}
        }).start();
    }
    private boolean busy;
    @JavascriptInterface public synchronized void check(boolean manual){
        if(busy)return;
        busy=true;
        new Thread(()->{
            try{
                JSONObject m=new JSONObject(new String(fetch("release.json",null,"",2048),"UTF-8"));
                PackageManager pm=host.getPackageManager();
                PackageInfo self=pm.getPackageInfo(host.getPackageName(),PackageManager.GET_SIGNATURES);
                int code=m.getInt("code");
                if(code<=self.versionCode){if(manual)js("alert('已是最新版本')");return;}
                js("updateFound()");
                String file=m.getString("file");
                if(!file.matches("Pulse-[0-9.]+\\.apk"))throw new IOException();
                byte[] apk=fetch(file,null,"",12000000);
                StringBuilder h=new StringBuilder();
                for(byte b:MessageDigest.getInstance("SHA-256").digest(apk))h.append(String.format("%02x",b&255));
                if(!h.toString().equals(m.getString("sha256")))throw new IOException();
                File tmp=new File(host.getCacheDir(),"candidate.apk");
                try(FileOutputStream out=new FileOutputStream(tmp)){out.write(apk);}
                PackageInfo pkg=pm.getPackageArchiveInfo(tmp.getPath(),PackageManager.GET_SIGNATURES);
                if(pkg==null||!self.packageName.equals(pkg.packageName)||pkg.versionCode!=code||
                    self.signatures==null||!Arrays.equals(self.signatures,pkg.signatures))throw new IOException();
                if(!tmp.renameTo(new File(host.getCacheDir(),"verified.apk")))throw new IOException();
                if(manual)host.runOnUiThread(()->{
                    try{
                        if(!pm.canRequestPackageInstalls()){
                            host.toast("允许此来源后，请再次点检查更新");
                            host.startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+host.getPackageName())));
                        }else host.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse("content://"+host.getPackageName()+".update/verified.apk"),"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
                    }catch(Exception e){host.toast("请使用网页版下载安装包");}
                });
            }catch(Exception e){if(manual)js("alert('更新检查或签名验证失败，未安装')");}
            finally{synchronized(this){busy=false;}}
        }).start();
    }
}
