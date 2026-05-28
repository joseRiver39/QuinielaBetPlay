package com.quinielabetplay.data

// Responsabilidad: IDs de AdMob — usar IDs de prueba durante desarrollo.
// ⚠️ Reemplazar con IDs reales de admob.google.com antes de publicar en Play Store.
object AdConfig {

    // ID de la aplicación AdMob — requerido en AndroidManifest.xml
    // Prueba: ca-app-pub-3940256099942544~3347511713
    const val APP_ID = "ca-app-pub-3940256099942544~3347511713"

    // Banner — aparece en la parte inferior de HomeScreen
    const val BANNER_ID = "ca-app-pub-3940256099942544/6300978111"

    // Interstitial — aparece al cambiar de vista por segunda vez
    const val INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"

    // Rewarded — usuario ve el anuncio completo para desbloquear estadísticas
    const val REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"
}
