package fit.pulse
import android.os.Bundle
import android.app.PictureInPictureParams
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class RestScreen: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val end=intent.getLongExtra("end",0L)
        window.addFlags(128)
        setContent {
            var left by remember { mutableLongStateOf(0L) }
            LaunchedEffect(end) {
                while (true){
                    left=(RestState.resolve(this@RestScreen,end)-System.currentTimeMillis()+999)/1000
                    if(left<=0){finish();break}
                    delay(250)
                }
            }
            Column(Modifier.fillMaxSize().background(Color(0xff151625)),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
                Text("PULSE   /   组间休息",color=Color.White)
                Text(RestState.format(left),color=Color(0xffc1fa65),fontSize=56.sp)
                TextButton(onClick={finish()}) { Text("返回训练",color=Color.White) }
            }
        }
        if(packageManager.hasSystemFeature("android.software.picture_in_picture")){
            runCatching { enterPictureInPictureMode(PictureInPictureParams.Builder().build()) }
        }
    }
}
