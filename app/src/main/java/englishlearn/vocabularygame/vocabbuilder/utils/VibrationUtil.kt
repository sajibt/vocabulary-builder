package  englishlearn.vocabularygame.vocabbuilder.utils

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

object VibrationUtil {

    //use it like his
    //VibrationUtil.vibrate(this, 50)
    // VibrationUtil.vibrate(context, 50)
    // context?.let { it1 -> VibrationUtil.vibrate(it1, 50) }

    /**
     * Vibrates the device for the specified duration.
     *
     * @param context The context to retrieve the system service.
     * @param durationMillis The duration of the vibration in milliseconds.
     */
    @Suppress("DEPRECATION")
    fun vibrate(context: Context, durationMillis: Long) {
        // Get the system vibrator service
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

        // Check if vibrator is not null before using it
        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // For API level 26 and above, use VibrationEffect.createOneShot() method
                it.vibrate(
                    VibrationEffect.createOneShot(
                        durationMillis, VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )
            } else {
                // For older API levels, use the deprecated vibrate() method
                @Suppress("DEPRECATION") it.vibrate(durationMillis)
            }
        }
    }
}
