package com.bloom.fitness

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.bloom.fitness.data.BloomRepository
import com.bloom.fitness.notify.Notifications

/** Application holder for the single repository instance (manual DI). */
class BloomApp : Application() {
    lateinit var repo: BloomRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repo = BloomRepository(this)
        Notifications.ensureChannel(this)
    }
}

/** Base ViewModel giving every feature easy access to the repository. */
abstract class BloomViewModel(app: Application) : AndroidViewModel(app) {
    protected val repo: BloomRepository get() = (getApplication() as BloomApp).repo
}
