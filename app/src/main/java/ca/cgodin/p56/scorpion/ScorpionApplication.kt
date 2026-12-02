package ca.cgodin.p56.scorpion

import android.app.Application
import ca.cgodin.p56.scorpion.data.AppContainer
import ca.cgodin.p56.scorpion.data.DefaultAppContainer

class ScorpionApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
