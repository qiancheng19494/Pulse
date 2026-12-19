package fit.pulse
import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class SetScreen:ComponentActivity(){
    private var kg=0
    private var reps=1
    private var effort=0
    override fun onSaveInstanceState(b:Bundle){
        b.putInt("kg",kg);b.putInt("n",reps);b.putInt("e",effort)
        super.onSaveInstanceState(b)
    }
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        kg=state?.getInt("kg")?:intent.getIntExtra("kg",0)
        reps=state?.getInt("n")?:intent.getIntExtra("n",1)
        effort=state?.getInt("e")?:0
        val step=intent.getIntExtra("step",100)
        setContent{
            var load by remember{mutableIntStateOf(kg)}
            var count by remember{mutableIntStateOf(reps)}
            var mood by remember{mutableIntStateOf(effort)}
            MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xffc1fa65))){
                Column(Modifier.fillMaxSize().background(Color(0xff12141e)).verticalScroll(rememberScrollState()).padding(26.dp),verticalArrangement=Arrangement.spacedBy(16.dp,Alignment.CenterVertically),horizontalAlignment=Alignment.CenterHorizontally){
                    Text(intent.getStringExtra("progress").orEmpty(),color=Color(0xffc1fa65))
                    Text(intent.getStringExtra("name").orEmpty(),color=Color.White,fontSize=28.sp)
                    Text(intent.getStringExtra("goal").orEmpty(),color=Color.LightGray)
                    Adjust("${load/100.0} kg"){load=(load+it*step).coerceIn(0,200000);kg=load}
                    Adjust("$count "+intent.getStringExtra("unit").orEmpty()){count=(count+it).coerceIn(1,7200);reps=count}
                    val previous=intent.getIntExtra("prevN",0)
                    val weight=intent.getIntExtra("prevKg",0)
                    if(previous>0)TextButton(onClick={load=weight;kg=weight;count=previous;reps=previous;mood=0;effort=0}){
                        Text("沿用"+intent.getStringExtra("label")+" · "+weight/100.0+" kg × "+previous+intent.getStringExtra("unit"))
                    }
                    TextButton(onClick={mood=(mood+1)%4;effort=mood}){Text(listOf("感受未填","轻松","适中","吃力")[mood]+" · 点击切换")}
                    Button(onClick={setResult(RESULT_OK,Intent().putExtra("kg",load).putExtra("n",count).putExtra("e",mood));finish()}){Text("记录本组")}
                    TextButton(onClick={finish()}){Text("取消并返回")}
                }
            }
        }
    }
    @Composable private fun Adjust(label:String,change:(Int)->Unit){
        Row(verticalAlignment=Alignment.CenterVertically){
            TextButton(onClick={change(-1)}){Text("−",fontSize=26.sp)}
            Text(label,color=Color.White,fontSize=28.sp)
            TextButton(onClick={change(1)}){Text("+",fontSize=26.sp)}
        }
    }
}
