package fit.pulse;

final class RestCommand {
    static long apply(String action,long stamp,long end,long now){
        if(stamp!=end||end<=now)return -1;
        if("skip".equals(action))return 0;
        if("shorter".equals(action))return Math.min(end,Math.max(now+1000,end-15000));
        if("extend".equals(action))return Math.min(end+15000,now+1800000);
        return -1;
    }
}
