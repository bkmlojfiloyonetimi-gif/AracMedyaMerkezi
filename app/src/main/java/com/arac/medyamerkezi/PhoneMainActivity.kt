package com.arac.medyamerkezi

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class PhoneMainActivity : AppCompatActivity() {

    private var controller: KokpitController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.layout_tvbox_kokpit)
        controller = KokpitController(this, window.decorView.rootView)
        controller?.setup()
    }

    override fun onDestroy() {
        super.onDestroy()
        controller?.release()
    }
}
