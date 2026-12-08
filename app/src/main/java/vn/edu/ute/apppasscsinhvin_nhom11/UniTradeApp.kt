package vn.edu.ute.apppasscsinhvin_nhom11

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DatabaseSeeder
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.UniTradeDatabase

class UniTradeApp : Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        FavoriteManager.init(this)
        val db = UniTradeDatabase.getInstance(this)
        applicationScope.launch {
            DatabaseSeeder.ensureSeeded(this@UniTradeApp, db)
            FavoriteManager.refreshFromDb(this@UniTradeApp)
        }
    }
}
