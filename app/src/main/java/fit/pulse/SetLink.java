package fit.pulse;

import android.app.*;
import android.bluetooth.*;
import android.os.*;
import android.widget.Toast;
import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** One explicitly selected bonded peer, one 13-digit record. No scanning or advertising. */
public final class SetLink {
    public interface Result { void received(String code); }
    private static final UUID SERVICE=UUID.fromString("89ffa10f-443d-414d-a1f4-14a820614fca");
    private final Activity host;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final Result result;
    private String pending;
    private Job active;
    private AlertDialog retry;
    private static final int REQUEST=902;
    public SetLink(Activity host,Result result){this.host=host;this.result=result;}
    void message(String s){if(!host.isDestroyed()&&!host.isFinishing())Toast.makeText(host,s,Toast.LENGTH_LONG).show();}
    public void permission(int request,int[] grants){
        if(request!=REQUEST)return;
        if(grants.length>0&&grants[0]==0)choose(pending);
        else message("未授权附近的设备，可改用记录码");
    }
    public void choose(String code){
        if(active!=null||host.isDestroyed()||host.isFinishing())return;
        pending=code;
        if(Build.VERSION.SDK_INT>=31&&host.checkSelfPermission("android.permission.BLUETOOTH_CONNECT")!=0){
            host.requestPermissions(new String[]{"android.permission.BLUETOOTH_CONNECT"},REQUEST);return;
        }
        try{
            BluetoothManager manager=host.getSystemService(BluetoothManager.class);
            BluetoothAdapter adapter=manager==null?null:manager.getAdapter();
            if(adapter==null||!adapter.isEnabled()){message("请先开启蓝牙");return;}
            List<BluetoothDevice> list=new ArrayList<>(adapter.getBondedDevices());
            if(list.isEmpty()){message("请先在系统蓝牙中配对手机和手表");return;}
            String[] names=new String[list.size()];
            for(int i=0;i<names.length;i++){
                BluetoothDevice d=list.get(i);
                names[i]=(d.getName()==null?"已配对设备":d.getName())+" · "+d.getAddress().substring(12);
            }
            new AlertDialog.Builder(host).setTitle(code==null?"选择要接收记录的手表":"选择接收记录的手机")
                .setItems(names,(dialog,index)->{
                    start(adapter,list.get(index),code);
                }).setNegativeButton("取消",null).show();
        }catch(RuntimeException e){message("当前设备无法访问蓝牙，请使用记录码");}
    }
    private void start(BluetoothAdapter adapter,BluetoothDevice peer,String code){
        if(active!=null||host.isDestroyed()||host.isFinishing())return;
        try{
            if(!adapter.isEnabled()||peer.getBondState()!=BluetoothDevice.BOND_BONDED){message("请检查蓝牙开关和配对状态");return;}
            active=new Job(adapter,peer,code);active.start();
        }catch(RuntimeException e){stop();message("蓝牙不可用，请检查权限或使用记录码");}
    }
    public void stop(){
        if(retry!=null){retry.dismiss();retry=null;}
        if(active!=null)active.finish(null,null);
    }
    private final class Job {
        final BluetoothAdapter adapter;
        final BluetoothDevice peer;
        final String code;
        final AtomicBoolean closed=new AtomicBoolean();
        volatile BluetoothServerSocket server;
        volatile BluetoothSocket socket;
        AlertDialog dialog;
        long until;
        final Runnable countdown=new Runnable(){
            public void run(){
                if(closed.get()||dialog==null||!dialog.isShowing())return;
                long left=Math.max(0,until-SystemClock.elapsedRealtime());
                dialog.setTitle((code==null?"等待手表":"正在发送")+" · "+((left+999)/1000)+" 秒");
                if(left>0)ui.postDelayed(this,1000);
            }
        };
        final Runnable timeout=()->finish("连接超时",null);
        Job(BluetoothAdapter adapter,BluetoothDevice peer,String code){this.adapter=adapter;this.peer=peer;this.code=code;}
        void start(){
            dialog=new AlertDialog.Builder(host).setTitle(code==null?"等待手表 · 45 秒":"正在发送")
                .setMessage(code==null?"在手表打开历史，选择记录后点「蓝牙发送」。请保持此页打开。":"请保持手机接收页面打开。")
                .setNegativeButton("取消",(d,w)->finish(null,null)).setOnCancelListener(d->finish(null,null)).show();
            long duration=code==null?45000:20000;
            until=SystemClock.elapsedRealtime()+duration;
            ui.postDelayed(timeout,duration);countdown.run();
            new Thread(this::run,"PulseSetLink").start();
        }
        void run(){
            try{
                if(code==null){
                    server=adapter.listenUsingRfcommWithServiceRecord("Pulse Set",SERVICE);
                    if(closed.get())return;
                    socket=server.accept(45000);
                    if(closed.get()||!peer.equals(socket.getRemoteDevice()))throw new IOException();
                    byte[] bytes=new byte[13];
                    new DataInputStream(socket.getInputStream()).readFully(bytes);
                    String value=new String(bytes,java.nio.charset.StandardCharsets.US_ASCII);
                    if(!valid(value))throw new IOException();
                    socket.getOutputStream().write(6);
                    ui.post(()->finish(null,value));
                }else{
                    if(!valid(code))throw new IOException();
                    socket=peer.createRfcommSocketToServiceRecord(SERVICE);
                    if(closed.get())return;
                    socket.connect();
                    socket.getOutputStream().write(code.getBytes(java.nio.charset.StandardCharsets.US_ASCII));
                    if(socket.getInputStream().read()!=6)throw new IOException();
                    ui.post(()->finish("sent",null));
                }
            }catch(IOException|RuntimeException e){
                ui.post(()->finish("连接失败",null));
            }finally{disconnect();}
        }
        void disconnect(){
            try{if(socket!=null)socket.close();}catch(Exception ignored){}
            try{if(server!=null)server.close();}catch(Exception ignored){}
        }
        void finish(String msg,String value){
            if(!closed.compareAndSet(false,true))return;
            ui.removeCallbacks(timeout);ui.removeCallbacks(countdown);disconnect();active=null;
            if(dialog!=null&&dialog.isShowing())dialog.dismiss();
            if(msg!=null&&!host.isDestroyed()&&!host.isFinishing()){
                if("sent".equals(msg))message("已传输，请在手机核对并保存");
                else retry=new AlertDialog.Builder(host)
                    .setTitle(msg+(code==null?" · 未收到":" · 未确认"))
                    .setMessage(code==null?"重试后，请在手表重新发送。也可返回输入 13 位记录码。":"先检查手机是否收到，避免重复。未收到时请先在手机重新接收。")
                    .setPositiveButton("重试",(d,w)->SetLink.this.start(adapter,peer,code))
                    .setNegativeButton("返回",null).show();
            }
            if(value!=null&&!host.isDestroyed()&&!host.isFinishing())result.received(value);
        }
    }
    static boolean valid(String s){
        if(s==null||!s.matches("2[89][0-9]{11}"))return false;
        int sum=0;
        for(int i=0;i<13;i++)sum+=(s.charAt(i)-'0')*(i%2==0?1:3);
        return sum%10==0;
    }
}
