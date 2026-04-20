package expo.modules.nfcmodule

import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import expo.modules.kotlin.modules.Module
import expo.modules.kotlin.modules.ModuleDefinition
import expo.modules.kotlin.Promise

class NfcModule : Module() {
    override fun definition() = ModuleDefinition {

        Name("NfcModule")

        Events("onNfcRead")

        AsyncFunction("startSharingBytes") { bytes: ByteArray, promise: Promise ->
            val context = appContext.reactContext
            if (context == null) {
                promise.reject("ERR_NO_CONTEXT", "React context is missing", null)
                return@AsyncFunction
            }

            NdefHostApduService.ndefPayload = bytes
            NdefHostApduService.onReadListener = {
                Handler(Looper.getMainLooper()).post {
                    try {
                        sendEvent("onNfcRead")
                    } catch (_: Exception) {

                    }
                }
            }

            // 3. Off HCE service
            try {
                val compName = ComponentName(context, NdefHostApduService::class.java)
                context.packageManager.setComponentEnabledSetting(
                    compName,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
                )
                promise.resolve(null)
            } catch (e: Exception) {
                promise.reject("ERR_SERVICE", "Failed to enable HCE service", e)
            }
        }

        /**
         * Stop streaming NFC.
         */
        AsyncFunction("stopSharing") { promise: Promise ->
            val context = appContext.reactContext
            if (context == null) {
                promise.resolve(null)
                return@AsyncFunction
            }

            NdefHostApduService.onReadListener = null
            
            try {
                val compName = ComponentName(context, NdefHostApduService::class.java)
                context.packageManager.setComponentEnabledSetting(
                    compName,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
                promise.resolve(null)
            } catch (e: Exception) {
                promise.reject("ERR_SERVICE", "Failed to disable HCE service", e)
            }
        }
    }
}