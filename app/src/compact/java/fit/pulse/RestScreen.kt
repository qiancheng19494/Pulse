package fit.pulse

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

// Compact distribution uses the platform widget toolkit and no AndroidX runtime.
class RestScreen : Activity(), Runnable, View.OnClickListener {
    private val ui = Handler(Looper.getMainLooper())
    private var label: TextView? = null
    private var end = 0L
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        end = intent.getLongExtra("end",0L)
        val box = LinearLayout(this)
        box.gravity = Gravity.CENTER
        box.orientation = LinearLayout.VERTICAL
        box.setBackgroundColor(0xff151625.toInt())
        val title = TextView(this)
        title.text = "PULSE    /    组间休息"
        title.setTextColor(0xffbebed6.toInt())
        title.textSize = 15f
        box.addView(title)
        val face = TextView(this)
        face.textSize = 62f
        face.setTextColor(0xffc1fa65.toInt())
        label = face
        box.addView(face)
        val hint = TextView(this)
        hint.text = "轻触返回训练"
        hint.setTextColor(0xffffffff.toInt())
        box.addView(hint)
        box.setOnClickListener(this)
        setContentView(box)
        window.addFlags(128)
        if (packageManager.hasSystemFeature("android.software.picture_in_picture")) {
            try { enterPictureInPictureMode(android.app.PictureInPictureParams.Builder().build()) }
            catch (_: RuntimeException) {}
        }
    }
    override fun onStart(){super.onStart();run()}
    override fun onStop(){ui.removeCallbacks(this);super.onStop()}
    override fun onClick(view: View?){finish()}
    override fun run(){
        end = RestState.resolve(this,end)
        val s = (end-System.currentTimeMillis()+999)/1000
        if(s<=0){finish();return}
        label?.text = RestState.format(s)
        ui.postDelayed(this,250)
    }
}
