import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback


// only for banner and interestials ads
object AdManager {
    private var interstitialAd: InterstitialAd? = null
    private var isAdLoaded = false

    fun loadInterstitialAd(context: Context, adUnitId: String, onLoad: () -> Unit) {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            context,
            adUnitId,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    super.onAdLoaded(ad)
                    interstitialAd = ad
                    isAdLoaded = true
                    onLoad.invoke()
                }
            }
        )
    }

    fun showInterstitialAd(activity: Activity, position: Int? = null, onDismiss: () -> Unit) {
        if (interstitialAd != null) {
            interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    onDismiss.invoke()
                }
            }
            interstitialAd?.show(activity)
        } else {
            onDismiss.invoke()
        }
    }


}
