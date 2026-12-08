package com.arac.medyamerkezi

import com.google.android.apps.auto.sdk.CarActivity
import com.google.android.apps.auto.sdk.CarActivityService

class MyCarActivityService : CarActivityService() {
    override fun getCarActivity(): Class<out CarActivity> {
        return MainCarActivity::class.java
    }
}
