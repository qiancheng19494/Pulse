package fit.pulse;
public final class RestCommandTest {
 public static void main(String[] args){
    long t=50000, end=t+30000;
    assert RestCommand.apply("extend",end,end,t)==end+15000;
    assert RestCommand.apply("shorter",end,end,t)==end-15000;
    assert RestCommand.apply("skip",end,end,t)==0;
    assert RestCommand.apply("skip",end,end+15000,t)==-1;
    assert RestCommand.apply("extend",end,end,end)==-1;
    assert RestCommand.apply("shorter",end,end,end-500)==end;
    assert RestCommand.apply("extend",t+1800000,t+1800000,t)==t+1800000;
    assert RestCommand.apply("invalid",end,end,t)==-1;
    System.out.println("PASS 7.0 rest actions, expiration, stale deadline and bounds");
 }
}
