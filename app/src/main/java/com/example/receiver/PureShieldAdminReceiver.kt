package com.example.receiver

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.data.SecurityPreferences

class PureShieldAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        val prefs = SecurityPreferences.getInstance(context)
        val isBn = prefs.getLanguage() == "bn"
        Toast.makeText(
            context,
            if (isBn) "PureShield ডিভাইস অ্যাডমিনিস্ট্রেটর সক্রিয় হয়েছে।" else "PureShield Device Administrator activated.",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        val prefs = SecurityPreferences.getInstance(context)
        val isBn = prefs.getLanguage() == "bn"
        return if (isBn) {
            "সতর্কতা: PureShield ডিঅ্যাক্টিভেট বা আনইনস্টল করতে হলে অ্যাপে গিয়ে মাস্টার পাসওয়ার্ড দিন।"
        } else {
            "Warning: To deactivate or uninstall PureShield, you must enter your Master Password inside the app."
        }
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        val prefs = SecurityPreferences.getInstance(context)
        val isBn = prefs.getLanguage() == "bn"
        Toast.makeText(
            context,
            if (isBn) "PureShield ডিভাইস অ্যাডমিনিস্ট্রেটর নিষ্ক্রিয় করা হয়েছে।" else "PureShield Device Administrator deactivated.",
            Toast.LENGTH_SHORT
        ).show()
    }

    companion object {
        fun getComponentName(context: Context): ComponentName {
            return ComponentName(context, PureShieldAdminReceiver::class.java)
        }

        fun isDeviceAdminActive(context: Context): Boolean {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
                ?: return false
            return dpm.isAdminActive(getComponentName(context))
        }

        fun getEnableAdminIntent(context: Context): Intent {
            return Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, getComponentName(context))
                val isBn = SecurityPreferences.getInstance(context).getLanguage() == "bn"
                val desc = if (isBn) {
                    "PureShield সক্রিয় থাকলে পাসওয়ার্ড ছাড়া কোনোভাবে এই অ্যাপ আনইনস্টল করা যাবে না।"
                } else {
                    "With PureShield active, this app cannot be uninstalled without the Master Password."
                }
                putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, desc)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        }

        fun removeDeviceAdmin(context: Context) {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            dpm?.removeActiveAdmin(getComponentName(context))
        }
    }
}
