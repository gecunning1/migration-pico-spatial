package com.gecunning.migration.spatial.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.gecunning.migration.spatial.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
