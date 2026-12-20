import fit.pulse.wrist.SetCode;

public class SetCodeTest {
    public static void main(String[] args){
        for(int[] row:new int[][]{{161,12,8},{0,1,0},{8000,999,999},{77,2,222}}){
            String code=SetCode.encode(row[0],row[1],row[2]);
            System.out.println(code+" "+SetCode.bits(code)+" "+row[0]+" "+row[1]+" "+row[2]);
        }
        for(int n:new int[]{0,8}){
            String code=SetCode.batch(161,12,10,n);
            assert code.startsWith("2901611210");
            assert SetCode.bits(code).length()==95;
            System.out.println(code+" "+SetCode.bits(code)+" 161 12 "+n);
        }
        try{SetCode.batch(1,100,1,0);throw new AssertionError();}
        catch(IllegalArgumentException expected){}
        for(int[] row:new int[][]{{8001,1,0},{1,0,0},{1,1,1000},{-1,2,2}}){
            try{SetCode.encode(row[0],row[1],row[2]);throw new AssertionError();}
            catch(IllegalArgumentException expected){}
        }
    }
}
