package com.my.purplevision

import android.app.Application
import com.google.android.material.color.DynamicColors
import com.my.purplevision.feature_crash_handler.CrashHandlerConfig
import com.my.purplevision.feature_logs.LoggerProvider
import com.my.purplevision.preference.PreferenceConfig
import com.my.purplevision.feature_rpc_base.AppUtils
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class App: Application() {

    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)
        CrashHandlerConfig.apply()
        PreferenceConfig.apply(this)
        LoggerProvider.init()
        AppUtils.init(this)
    }
}