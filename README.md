<div align="center">
  <br>
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.webp" width="120" height="120" alt="QuinielaBetPlay">
  <br>
  <h1>⚽ QuinielaBetPlay</h1>
  <p><strong>App Android de predicciones futbolísticas · Liga BetPlay Colombia</strong></p>
  <p>
    <img src="https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
    <img src="https://img.shields.io/badge/Compose_BOM-2024.05.00-4285F4?logo=jetpackcompose&logoColor=white" alt="Compose">
    <img src="https://img.shields.io/badge/Min_SDK-26-brightgreen" alt="Min SDK">
    <img src="https://img.shields.io/badge/Target_SDK-34-brightgreen" alt="Target SDK">
    <img src="https://img.shields.io/badge/Firebase-FFCA28?logo=firebase&logoColor=black" alt="Firebase">
    <img src="https://img.shields.io/badge/AdMob-23.3.0-4285F4?logo=googleads&logoColor=white" alt="AdMob">
  </p>
  <br>
</div>

---

## 📋 Índice

- [Descripción](#-descripción)
- [Arquitectura](#-arquitectura)
- [Pantallas](#-pantallas)
- [Tech Stack](#-tech-stack)
- [Especificaciones técnicas](#-especificaciones-técnicas)
- [Flujo de datos](#-flujo-de-datos)
- [Seguridad](#-seguridad)
- [Monetización](#-monetización)
- [Cómo compilar](#-cómo-compilar)
- [Estructura del proyecto](#-estructura-del-proyecto)

---

## 📖 Descripción

QuinielaBetPlay es una aplicación Android nativa que permite a los usuarios **predecir los resultados** de los partidos de la **Liga BetPlay Colombia**, acumular **puntos por aciertos** y **competir** en rankings globales y grupos privados con amigos.

Cada acierto otorga **3 puntos**. Los puntajes se actualizan automáticamente vía Cloud Function al finalizar cada partido.

---

## 🏗️ Arquitectura

```
MVVM + Repository Pattern + Jetpack Compose
```

| Capa | Rol |
|------|-----|
| **📱 View** (`ui/screens/`, `ui/components/`) | Componibles Compose + Material 3. UI reactiva con `StateFlow` |
| **🧠 ViewModel** (`viewmodel/`) | Estado de UI por pantalla, orquesta repositorios |
| **🗄️ Repository** (`data/repository/`) | Lógica de negocio, acceso a Firestore, APIs externas |
| **🌐 Remote** (`data/remote/`) | Retrofit + OkHttp → TheSportsDB API |
| **📦 Model** (`data/model/`) | Data classes (`Voto`, `Grupo`, `RankingItem`, etc.) |

**Navegación:** `Jetpack Navigation Compose` con `BottomNavigation` (4 tabs) + rutas modales (Admin, Ranking Grupo, Onboarding).

---

## 🖥️ Pantallas

| Pantalla | Descripción | Ruta |
|----------|-------------|------|
| **Splash** | Logo animado con balón pulsante + gradiente verde | `start` |
| **Onboarding** | Tutorial 4 slides con `HorizontalPager` (primera vez) | `onboarding` |
| **Login** | Google Sign-In con Firebase Auth. Logo dibujado en Canvas | `login` |
| **Home** | Partidos próximos/resultados (toggle). Pull-to-refresh. Ads banner + interstitial + rewarded | `home` |
| **Ranking global** | Top 50 jugadores. Usuario actual destacado en amarillo | `ranking` |
| **Grupos** | CRUD de grupos privados (código 6 chars). Compartir por WhatsApp | `grupos` |
| **Ranking grupo** | Ranking interno del grupo. Podio visual top 3 | `ranking_grupo/{id}/{nombre}` |
| **Perfil** | Foto + nombre + email + estadísticas reales desde Firestore | `profile` |
| **Admin** | Panel oculto: ingresar resultados, enviar notificaciones FCM | `admin` |

---

## 🛠️ Tech Stack

### Lenguaje y UI
| Tecnología | Versión | Uso |
|-----------|---------|-----|
| **Kotlin** | 1.9.24 | Lenguaje principal |
| **Jetpack Compose** | BOM 2024.05.00 | UI declarativa |
| **Material 3** | — | Componentes y temas |
| **Navigation Compose** | 2.7.7 | Navegación entre pantallas |
| **Coil** | 2.6.0 | Carga de imágenes (fotos de perfil Google) |
| **Lifecycle ViewModel Compose** | 2.8.2 | Integración ViewModel + Compose |

### Firebase
| Tecnología | Uso |
|-----------|-----|
| **Firebase Auth** (Google Sign-In) | Autenticación de usuarios |
| **Cloud Firestore** | Base de datos: votos, rankings, grupos, caché, notificaciones |
| **Firebase Cloud Messaging** | Notificaciones push desde panel admin |
| **Cloud Functions** (1ª gen) | Auto-cálculo de puntuación cada 60 min |

### Red y datos
| Tecnología | Versión | Uso |
|-----------|---------|-----|
| **Retrofit** | 2.9.0 | Cliente HTTP para TheSportsDB API |
| **OkHttp** | 4.12.0 | Transporte HTTP + logging interceptor |
| **Gson** | 2.10.1 | Serialización JSON |
| **Coroutines** + **StateFlow** | — | Async y estado reactivo |

### Monetización
| Tecnología | Versión | Formato |
|-----------|---------|---------|
| **Google AdMob** | 23.3.0 | Banner, Interstitial, Rewarded |

---

## 📐 Especificaciones técnicas

### Build system
```
AGP            8.5.0
Kotlin Plugin  1.9.24
Gradle         8.7
Min SDK        26 (Android 8.0)
Target SDK     34 (Android 14)
Compile SDK    34
```

### Dependencias clave
```kotlin
// Compose BOM
implementation(platform("androidx.compose:compose-bom:2024.05.00"))
implementation("androidx.compose.material3:material3")
implementation("androidx.compose.material:material-icons-extended")

// Firebase
implementation(platform("com.google.firebase:firebase-bom:33.1.0"))
implementation("com.google.firebase:firebase-auth-ktx")
implementation("com.google.firebase:firebase-firestore-ktx")
implementation("com.google.firebase:firebase-messaging-ktx")

// Networking
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")
implementation("com.squareup.okhttp3:okhttp:4.12.0")

// Ads
implementation("com.google.android.gms:play-services-ads:23.3.0")
```

### APIs externas
| API | Endpoint | Límite |
|-----|----------|--------|
| **TheSportsDB** | `api/v1/json/123/` (test key) | ~100 req/día free tier |
| **Google Sign-In** | Play Services Auth | Ilimitado |
| **AdMob** | Play Services Ads | Según tráfico |

### Liga BetPlay
- **League ID:** `4497`
- **Cache próximos:** 6 horas
- **Cache resultados:** 30 minutos
- **Cache equipos:** 7 días

### Puntuación
```
Acierto simple:    +3 pts
Jornada perfecta:  +5 pts bonus
```

---

## 🔄 Flujo de datos

```
TheSportsDB API
      ↓ (Retrofit)
Cache Firestore (cache_partidos/)
      ↓
App lee caché + muestra partidos
      ↓
Usuario vota → Firestore (votos/)
      ↓
Cloud Function (cada 60 min)
      ↓
Lee cache_partidos/resultados
      ↓
Compara vs resultados_procesados/
      ↓
Procesa votos → marca esCorrecta
      ↓
Actualiza ranking/ con +3 pts
```

---

## 🔒 Seguridad

### Firestore Rules
```
votos/        → solo dueño lee/escribe (admin puede leer todo)
ranking/      → todos leen, solo admin escribe
grupos/       → crea cualquiera, solo miembros se unen/salen
config/       → todos leen, solo admin escribe
cache_partidos/ → todos leen, solo admin escribe
```

### Admin dinámico
- Los emails de admin se leen desde `config/admin` en Firestore
- Fallback al hardcodeado en `Constants.kt`
- Sin emails sensibles expuestos en el APK

### Release hardening
- **R8** full mode con ofuscación
- **Shrink resources** activado
- **ProGuard rules** para Retrofit, Firebase, Gson, Coil, Coroutines

---

## 💰 Monetización

| Formato | Ubicación | ID actual |
|---------|-----------|-----------|
| **Banner** | Home (top) + Perfil (bottom) | `ca-app-pub-3940256099942544/6300978111` |
| **Interstitial** | Cambio de tab en BottomNav | `ca-app-pub-3940256099942544/1033173712` |
| **Rewarded** | Botón en HomeScreen | `ca-app-pub-3940256099942544/5224354917` |

⚠️ **Todos los IDs son de prueba.** Reemplazar por IDs reales de [AdMob](https://admob.google.com) antes de publicar.

---

## 🚀 Cómo compilar

```bash
# Debug
./gradlew assembleDebug

# Release (con R8 + ofuscación)
./gradlew assembleRelease

# Deploy Cloud Function (requiere Blaze)
# firebase deploy --only functions

# Ver logs de la Function
# firebase functions:log
```

### Requisitos
- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- `google-services.json` en `app/` (desde Firebase Console)
- API key de TheSportsDB (opcional, funciona con test key `123`)

---

## 📁 Estructura del proyecto

```
QuinielaBetPlay/
├── app/
│   ├── src/main/java/com/quinielabetplay/
│   │   ├── data/
│   │   │   ├── model/          # Data classes
│   │   │   ├── remote/         # Retrofit API
│   │   │   └── repository/     # Firestore + lógica
│   │   ├── navigation/         # AppNavigation
│   │   ├── ui/
│   │   │   ├── components/     # Componentes reutilizables
│   │   │   ├── screens/        # 9 pantallas
│   │   │   └── theme/          # Tema Material 3
│   │   ├── utils/              # Constants, ConfigManager, etc.
│   │   ├── viewmodel/          # AuthViewModel, etc.
│   │   └── service/            # FCM Service
│   └── build.gradle.kts
├── functions/
│   ├── index.js                # Cloud Function auto-scoring
│   └── package.json
├── firestore.rules             # Reglas de seguridad
├── firebase.json
└── build.gradle.kts            # Root + resolution strategy
```

---

> **QuinielaBetPlay** — app Android MVVM con Jetpack Compose, Firebase y AdMob para la Liga BetPlay Colombia.
