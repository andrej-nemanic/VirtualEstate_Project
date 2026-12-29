package si.feri.virtualestate

import android.app.Application
import android.content.Context
import si.feri.virtualestate.network.SessionManager
import si.feri.virtualestate.network.SharedPreferencesSessionStorage
import si.feri.virtualestate.network.VirtualEstateApiClient

class VirtualEstateApp : Application() {

    lateinit var sessionManager: SessionManager
        private set

    lateinit var apiClient: VirtualEstateApiClient
        private set

    override fun onCreate() {
        super.onCreate()
        val storage = SharedPreferencesSessionStorage(this)
        sessionManager = SessionManager(storage)
        apiClient = VirtualEstateApiClient(
            sessionManager = sessionManager,
            enableHttpLogging = BuildConfig.DEBUG
        )
    }

    companion object {
        fun from(context: Context): VirtualEstateApp =
            context.applicationContext as VirtualEstateApp
    }
}
