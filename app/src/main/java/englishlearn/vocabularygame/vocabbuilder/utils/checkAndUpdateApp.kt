package englishlearn.vocabularygame.vocabbuilder.utils


import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability

class AppUpdateUtility(private val context: Context) {

    private val appUpdateManager = AppUpdateManagerFactory.create(context)

    fun checkAndStartAppUpdate(activity: Activity) {
        Log.d(TAG, "checkAndStartAppUpdate: Checking for app update...")

        val appUpdateInfoTask = appUpdateManager.appUpdateInfo
        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
                Log.d(TAG, "checkAndStartAppUpdate: Update available. Starting update flow.")
                // Request the update
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
//                    AppUpdateType.FLEXIBLE,
                    AppUpdateType.IMMEDIATE,
//                    IMMEDIATE
                    activity,
                    APP_UPDATE_REQUEST_CODE
                )
            } else {
                Log.d(TAG, "checkAndStartAppUpdate: No update available or update type not allowed.")
            }
        }
    }

    fun onActivityResult(requestCode: Int, resultCode: Int) {
        if (requestCode == APP_UPDATE_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_CANCELED) {
                Log.d(TAG, "onActivityResult: Update process was canceled by the user.")
                // Update process was canceled by the user
                // Handle as needed
            } else if (resultCode == Activity.RESULT_OK) {
                Log.d(TAG, "onActivityResult: Update was successful.")
                // No action needed in this case
                // Update was successful
            }
        }
    }

    companion object {
        const val TAG = "AppUpdateUtility"
        const val APP_UPDATE_REQUEST_CODE = 123
    }
}
