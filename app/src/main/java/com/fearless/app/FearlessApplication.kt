package com.fearless.app

import android.app.Application
import com.fearless.app.data.provider.HeartRateProvider
import com.fearless.app.data.provider.TecnoWatchBleProvider
import com.fearless.app.data.repository.FearlessRepository

class FearlessApplication : Application() {

    lateinit var repository: FearlessRepository
        private set

    lateinit var heartRateProvider: HeartRateProvider
        private set

    override fun onCreate() {
        super.onCreate()
        repository = FearlessRepository(this)
        heartRateProvider = TecnoWatchBleProvider(this)
    }
}
