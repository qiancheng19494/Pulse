package fit.pulse.wrist;
import android.view.*;
public final class Watch extends Wrist {
    String brand(){return "OPPO";}
    int accent(){return 0xffaef567;}
    int[] presets(){return new int[]{15,30,45,60,75,90,120,180};}
    @Override public boolean onGenericMotionEvent(MotionEvent e){
        if(loadLabel.isAttachedToWindow()&&e.isFromSource(InputDevice.SOURCE_ROTARY_ENCODER)&&e.getAction()==MotionEvent.ACTION_SCROLL){
            float rotation=e.getAxisValue(MotionEvent.AXIS_SCROLL);
            if(rotation!=0)change(focus,rotation>0?1:-1);
            return true;
        }
        return super.onGenericMotionEvent(e);
    }
}
