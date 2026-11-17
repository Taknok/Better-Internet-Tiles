package be.casperverswijvelt.unifiedinternetqs.util

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import be.casperverswijvelt.tiles.shevery.CommandResult
import com.hamondev.shevery.api.SheveryApiConstants
import com.hamondev.shevery.api.SheveryPrivilege
import com.hamondev.shevery.api.SheveryPrivilege.OnPermissionResultListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Convenience functions for handling Shevery API privilege and execution.
 */
object SheveryUtil {

    private fun init(context: Context) {
        try {
            SheveryPrivilege.connectFast(context)
        } catch (e: Exception) {
            Log.e("SheveryUtil", "Failed to connect fast to Shevery: ${e.message}", e)
        }
    }

    val sheveryAvailable: Boolean
        get() = try {
            SheveryPrivilege.isGranted()
        } catch (e: Exception) {
            false
        }

    fun hasSheveryPermission(): Boolean {
        return try {
            SheveryPrivilege.isGranted()
        } catch (e: Exception) {
            false
        }
    }

    fun requestSheveryPermission(callback: (granted: Boolean) -> Unit) {
        try {
            val listener = object : OnPermissionResultListener {
                override fun onPermissionResult(requestCode: Int, grantResult: Int) {
                    SheveryPrivilege.removePermissionResultListener(this)
                    callback(grantResult == PackageManager.PERMISSION_GRANTED)
                }
            }
            SheveryPrivilege.addPermissionResultListener(listener)
            SheveryPrivilege.requestPermission(100)
        } catch (e: Exception) {
            Log.e("SheveryUtil", "Failed to request Shevery permission: ${e.message}", e)
            callback(false)
        }
    }

    suspend fun executeCommand(command: Array<String>, context: Context): CommandResult {
        Log.d("SheveryUtil", "executeCommand via Shevery: ${command.contentToString()}")
        init(context)
        return withContext(Dispatchers.IO) {
            try {
                if (!SheveryPrivilege.isGranted()) {
                    return@withContext CommandResult(-1, emptyList(), listOf("No permission"))
                }
                if (!SheveryPrivilege.hasCapability(SheveryApiConstants.CAP_SHELL_EXEC)) {
                    return@withContext CommandResult(-1, emptyList(), listOf("Shevery CAP_SHELL_EXEC capability not available"))
                }
                Log.d("SheveryUtil", "command: ${command.contentToString()}")
                val res = SheveryPrivilege.execFast(command)
                val timedOut = res.timedOut
                val exitCode = res.exitCode
                val outputText = res.outputText
                val stdout = outputText.lines()
                Log.d("SheveryUtil", "out: $timedOut - $exitCode - $outputText")
                CommandResult(exitCode, stdout, emptyList())
            } catch (e: Exception) {
                Log.e("SheveryUtil", "Shevery remote process failed: ${e.message}", e)
                CommandResult(-1, emptyList(), listOf("Remote error: ${e.message}"))
            }
        }
    }
}
