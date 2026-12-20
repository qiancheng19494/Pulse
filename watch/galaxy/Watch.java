package fit.pulse.wrist;
import android.view.*;
public final class Watch extends Wrist {
    String brand(){return "Galaxy";}
    int accent(){return 0xff75dcff;}
    int[] presets(){return new int[]{30,45,60,90,120,150,180};}
    @Override public boolean onGenericMotionEvent(MotionEvent e){
        if(e.isFromSource(InputDevice.SOURCE_ROTARY_ENCODER)&&e.getAction()==MotionEvent.ACTION_SCROLL){
            scroll.smoothScrollBy(0,-Math.round(e.getAxisValue(MotionEvent.AXIS_SCROLL)*px(36)));return true;
        }
        return super.onGenericMotionEvent(e);
    }
}
