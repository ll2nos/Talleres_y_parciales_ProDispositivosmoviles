package com.sebastianllano.holocron

import android.app.Application
import com.sebastianllano.holocron.di.AppContainer

class HolocronApp : Application() {
    val container = AppContainer()
}
