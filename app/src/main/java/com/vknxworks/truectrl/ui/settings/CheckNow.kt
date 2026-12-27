package com.vknxworks.truectrl.ui.settings

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import androidx.annotation.StringRes
import com.vknxworks.truectrl.R

/** A tap on "Check now": starts [check] and says [started], or says why not on a Wi-Fi that wants you to sign in first. */
internal fun checkNow(context: Context, @StringRes started: Int, check: () -> Unit) {
    val cm = context.getSystemService(ConnectivityManager::class.java)
    if (cm?.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL) == true) {
        Toast.makeText(context, context.getString(R.string.check_sign_in_first), Toast.LENGTH_LONG).show()
        return
    }
    check()
    Toast.makeText(context, context.getString(started), Toast.LENGTH_SHORT).show()
}
