package kz.kbtu.tableview

import android.app.Application
import kz.kbtu.tableview.di.appModule
import kz.kbtu.tableview.di.firebaseModule
import kz.kbtu.tableview.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

/** Runs once when the process starts. This is where Koin is started. */
class TableViewApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@TableViewApp)
            modules(networkModule, firebaseModule, appModule)
        }
    }
}
