package fit.pulse
import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.Gravity
import android.widget.*
import android.content.Intent

// Standalone platform implementation for the compact distribution.
class SetScreen : Activity(), View.OnClickListener {
    private var kg = 0
    private var reps = 1
    private var step = 100
    private var effort = 0
    private var weight:TextView?=null
    private var amount:TextView?=null
    private var feel:TextView?=null
    private fun label(box:LinearLayout, value:String?, size:Float, tone:Int):TextView{
        val v=TextView(this)
        v.text=value
        v.setTextColor(tone)
        v.gravity=Gravity.CENTER
        v.textSize=size
        v.setPadding(8,16,8,16)
        box.addView(v,LinearLayout.LayoutParams(-1,-2))
        return v
    }
    private fun row(box:LinearLayout,id:Int):TextView{
        val line=LinearLayout(this)
        line.gravity=Gravity.CENTER
        box.addView(line,LinearLayout.LayoutParams(-1,-2))
        val minus=label(line,"−",32f,0xffbfef72.toInt())
        minus.contentDescription=if(id==1)"减少重量" else "减少次数或秒数"
        minus.id=id
        minus.layoutParams=LinearLayout.LayoutParams(0,-2,1f)
        minus.setOnClickListener(this)
        val value=label(line,"",38f,-1)
        value.layoutParams=LinearLayout.LayoutParams(0,-2,3f)
        val plus=label(line,"+",32f,0xffbfef72.toInt())
        plus.contentDescription=if(id==1)"增加重量" else "增加次数或秒数"
        plus.id=id+1
        plus.layoutParams=LinearLayout.LayoutParams(0,-2,1f)
        plus.setOnClickListener(this)
        return value
    }
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        kg=state?.getInt("kg")?:intent.getIntExtra("kg",0)
        reps=state?.getInt("n")?:intent.getIntExtra("n",1)
        step=intent.getIntExtra("step",100)
        effort=state?.getInt("e")?:0
        val scroll=ScrollView(this)
        val box=LinearLayout(this)
        box.orientation=LinearLayout.VERTICAL
        box.gravity=Gravity.CENTER
        box.setPadding(38,70,38,52)
        scroll.setBackgroundColor(0xff12141e.toInt())
        scroll.isFillViewport=true
        scroll.addView(box)
        label(box,intent.getStringExtra("progress"),16f,0xffbcf669.toInt())
        label(box,intent.getStringExtra("name"),28f,-1)
        label(box,intent.getStringExtra("goal"),16f,0xffc0c3dc.toInt())
        label(box,"实际重量 · kg",15f,0xffbdbed5.toInt())
        weight=row(box,1)
        label(box,intent.getStringExtra("unit"),15f,0xffbdbed5.toInt())
        amount=row(box,3)
        if(intent.getIntExtra("prevN",0)>0){
            val copy=label(box,"沿用"+intent.getStringExtra("label")+"  ·  "+intent.getIntExtra("prevKg",0)/100.0+" kg × "+intent.getIntExtra("prevN",0)+intent.getStringExtra("unit"),16f,0xffbcf669.toInt())
            copy.id=8
            copy.setBackgroundColor(0xff27312a.toInt())
            copy.setOnClickListener(this)
        }
        feel=label(box,"",18f,0xffc6beff.toInt())
        feel?.id=5
        feel?.setOnClickListener(this)
        val done=label(box,"记录本组",22f,0xff131723.toInt())
        done.id=6
        done.setBackgroundColor(0xffbcf669.toInt())
        done.setOnClickListener(this)
        val back=label(box,"取消并返回",17f,-1)
        back.id=7
        back.setOnClickListener(this)
        setContentView(scroll)
        refresh()
    }
    override fun onSaveInstanceState(b:Bundle){
        b.putInt("kg",kg);b.putInt("n",reps);b.putInt("e",effort)
        super.onSaveInstanceState(b)
    }
    private fun refresh(){
        weight?.text=java.lang.Double.toString(kg/100.0)
        amount?.text=Integer.toString(reps)
        feel?.text=when(effort){1->"轻松 · 点击切换";2->"适中 · 点击切换";3->"吃力 · 点击切换";else->"感受未填 · 点击切换"}
    }
    override fun onClick(v:View){
        when(v.id){
            1->kg=Math.max(0,kg-step)
            2->kg=Math.min(200000,kg+step)
            3->reps=Math.max(1,reps-1)
            4->reps=Math.min(7200,reps+1)
            5->effort=(effort+1)%4
            6->{v.isEnabled=false;setResult(RESULT_OK,Intent().putExtra("kg",kg).putExtra("n",reps).putExtra("e",effort));finish();return}
            8->{kg=intent.getIntExtra("prevKg",0);reps=intent.getIntExtra("prevN",1);effort=0}
            7->{finish();return}
        }
        refresh()
    }
}
