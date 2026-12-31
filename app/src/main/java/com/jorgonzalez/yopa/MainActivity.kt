package com.jorgonzalez.yopa

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import java.util.Locale

class MainActivity : ComponentActivity() {

    /** Applies the language chosen in Options before any resource is read. */
    override fun attachBaseContext(newBase: Context) {
        val locale = Locale.forLanguageTag(Settings(newBase).language)
        Locale.setDefault(locale)
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameSounds.init(applicationContext)
        Speech.init(applicationContext)
        CustomContent.init(applicationContext)
        StatsLog.init(applicationContext)
        val settings = Settings(this)
        setContent {
            YopaApp(settings = settings, session = TourSession.current, onLanguageChanged = { recreate() })
        }
    }

    override fun onStart() {
        super.onStart()
        TourSession.current.onReturn(SystemClock.elapsedRealtime())
    }

    override fun onStop() {
        super.onStop()
        TourSession.current.onLeave(SystemClock.elapsedRealtime())
    }

    override fun onDestroy() {
        // Closed by the user, not recreated for a language change: the next opening is a new session.
        if (isFinishing) TourSession.current.reset()
        super.onDestroy()
    }
}
