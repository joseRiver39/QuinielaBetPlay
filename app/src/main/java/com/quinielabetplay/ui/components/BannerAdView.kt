package com.quinielabetplay.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.quinielabetplay.data.AdConfig

// Responsabilidad: Composable que muestra un banner de AdMob en la parte inferior de la pantalla.
@SuppressLint("MissingPermission")
@Composable
fun BannerAdView(
    adUnitId: String = AdConfig.BANNER_ID,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    AndroidView(
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                this.adUnitId = adUnitId
                loadAd(AdRequest.Builder().build())
            }
        },
        modifier = modifier,
        update = { adView ->
            // Recargar si el composable se reutiliza
            adView.loadAd(AdRequest.Builder().build())
        }
    )
}
