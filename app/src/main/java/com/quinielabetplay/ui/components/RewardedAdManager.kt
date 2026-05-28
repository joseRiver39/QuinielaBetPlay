package com.quinielabetplay.ui.components

import android.app.Activity
import android.content.Context
import android.widget.Toast
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.quinielabetplay.data.AdConfig

// Responsabilidad: Gestiona la carga y visualización de anuncios Rewarded (ver stats por ver anuncio completo).
class RewardedAdManager(private val context: Context) {

    private var rewardedAd: RewardedAd? = null
    private var isLoading = false

    init {
        loadAd()
    }

    fun loadAd() {
        if (isLoading || rewardedAd != null) return
        isLoading = true

        RewardedAd.load(
            context,
            AdConfig.REWARDED_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    isLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    isLoading = false
                }
            }
        )
    }

    /**
     * Muestra el anuncio rewarded.
     * @param activity Actividad actual requerida por el SDK de AdMob.
     * @param onReward Callback cuando el usuario completa el anuncio → desbloquear estadísticas.
     * @param onDismiss Callback si el usuario cierra antes de completar.
     */
    fun showAd(
        activity: Activity,
        onReward: () -> Unit,
        onDismiss: () -> Unit
    ) {
        val ad = rewardedAd
        if (ad == null) {
            Toast.makeText(context, "⏳ Cargando anuncio, intenta en un momento", Toast.LENGTH_SHORT).show()
            loadAd()
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                loadAd() // Precargar el siguiente
                onDismiss()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                loadAd()
                onDismiss()
            }

            override fun onAdShowedFullScreenContent() {
                // El anuncio está visible
            }
        }

        ad.show(activity) { rewardItem ->
            // El usuario completó el anuncio — desbloquear estadísticas
            onReward()
        }
    }

    fun isReady(): Boolean = rewardedAd != null
}
