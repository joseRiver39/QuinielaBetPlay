package com.quinielabetplay.ui.components

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.quinielabetplay.data.AdConfig

// Responsabilidad: Gestiona anuncios interstitial — se muestra al cambiar de vista por segunda vez en sesión.
class InterstitialAdManager(private val context: Context) {

    private var interstitialAd: InterstitialAd? = null
    private var cambiosDeVista = 0

    init {
        loadAd()
    }

    fun loadAd() {
        InterstitialAd.load(
            context,
            AdConfig.INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
    }

    /**
     * Llamar cada vez que el usuario cambia entre las pestañas Próximos ↔ Resultados.
     * El anuncio aparece en el segundo cambio de la sesión.
     */
    fun onCambioDeVista(activity: Activity) {
        cambiosDeVista++
        if (cambiosDeVista >= 2 && interstitialAd != null) {
            mostrarAnuncio(activity)
        }
    }

    private fun mostrarAnuncio(activity: Activity) {
        val ad = interstitialAd ?: return

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                cambiosDeVista = 0  // Reset contador
                loadAd()            // Precargar siguiente
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                cambiosDeVista = 0
                loadAd()
            }
        }

        ad.show(activity)
    }

    fun isReady(): Boolean = interstitialAd != null
}
