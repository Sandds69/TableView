package kz.kbtu.tableview

import android.app.Application
import kz.kbtu.tableview.di.AppContainer

/** Runs once when the process starts: gives the service locator a Context for the location client. */
class TableViewApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}
