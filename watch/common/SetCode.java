package fit.pulse.wrist;

public final class SetCode {
    static final String[] LEFT={"0001101","0011001","0010011","0111101","0100011","0110001","0101111","0111011","0110111","0001011"};
    // Private EAN-13 layout: 28 | quarter-kilos | reps | sequence | check digit.
    public static String encode(int load,int reps,int seq){
        if(load<0||load>8000||reps<1||reps>999||seq<0||seq>999)throw new IllegalArgumentException();
        String head=String.format(java.util.Locale.ROOT,"28%04d%03d%03d",load,reps,seq);
        return check(head);
    }
    public static String batch(int load,int a,int b,int c){
        if(load<0||load>8000||a<1||a>99||b<1||b>99||c<0||c>99)throw new IllegalArgumentException();
        return check(String.format(java.util.Locale.ROOT,"29%04d%02d%02d%02d",load,a,b,c));
    }
    private static String check(String head){
        int sum=0;
        for(int i=0;i<12;i++)sum+=(head.charAt(i)-48)*(i%2==0?1:3);
        return head+(10-sum%10)%10;
    }
    public static String bits(String code){
        StringBuilder out=new StringBuilder("101");
        for(int i=1;i<=12;i++){
            if(i==7)out.append("01010");
            boolean g=i<=6&&"LLGGLG".charAt(i-1)=='G';
            String pattern=LEFT[code.charAt(i)-48];
            for(int j=0;j<7;j++){
                char v=pattern.charAt(g?6-j:j);
                out.append(g||i>6?(v=='1'?'0':'1'):v);
            }
        }
        return out.append("101").toString();
    }
}
