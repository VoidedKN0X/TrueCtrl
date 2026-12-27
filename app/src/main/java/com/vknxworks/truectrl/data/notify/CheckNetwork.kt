package com.vknxworks.truectrl.data.notify

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.work.Constraints
import androidx.work.NetworkType
import kotlinx.coroutines.delay

/**
 * The network a background check waits for. Android's usual one ("connected") has reached the internet. A server at home is
 * still there when the internet isn't, and that may be just what a check has to tell. Through a VPN counts too.
 */
internal object CheckNetwork {
    /** So long after connecting Android may still be finding out whether there's a sign-in page. */
    private const val FINDING_OUT_S = 20

    val constraints: Constraints = Constraints.Builder()
        .setRequiredNetworkRequest(
            NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
                .build(),
            NetworkType.CONNECTED,
        )
        .build()

    /** The phone is on a network with a sign-in page of its own (a hotel, a train) that you haven't been through yet. */
    suspend fun asksToSignIn(context: Context): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        repeat(FINDING_OUT_S) {
            val now = cm.getNetworkCapabilities(cm.activeNetwork)
            if (now?.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL) == true) return true
            if (now?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true) return false
            delay(1_000)
        }
        return false
    }
}
