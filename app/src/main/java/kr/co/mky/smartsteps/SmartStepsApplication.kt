package kr.co.mky.smartsteps

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.module.Module

/** 각 모듈의 Koin 정의를 여기에서만 조립한다. */
private val koinModules: List<Module> = emptyList()

class SmartStepsApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@SmartStepsApplication)
            modules(koinModules)
        }
    }
}
