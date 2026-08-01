package com.kusa.virtualgooglehomedevice

import android.app.Application
import androidx.appfunctions.service.AppFunctionConfiguration

class MainApplication : Application(), AppFunctionConfiguration.Provider {
    override val appFunctionConfiguration: AppFunctionConfiguration =
        AppFunctionConfiguration.Builder()
            .addEnclosingClassFactory(DeviceFunctions::class.java) { DeviceFunctions() }
            .build()
}
