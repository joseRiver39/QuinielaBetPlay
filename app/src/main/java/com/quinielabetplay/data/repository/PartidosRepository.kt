package com.quinielabetplay.data.repository

import android.util.Log
import com.quinielabetplay.data.model.PartidoDTO
import com.quinielabetplay.data.remote.RetrofitClient
import com.quinielabetplay.data.remote.SportsDbService
import com.quinielabetplay.utils.Constants

class PartidosRepository(
    private val service: SportsDbService = RetrofitClient.sportsDbService,
    private val cache: CacheRepository = CacheRepository()
) {
    private val TAG = "QuinielaBetPlay_Repo"

    suspend fun getProximosPartidos(forzarActualizacion: Boolean = false): Result<List<PartidoDTO>> {
        Log.d(TAG, "getProximosPartidos solicitado. forzarActualizacion=$forzarActualizacion")
        return try {
            // 1. Si NO forzar Y cache válido → retornar cache
            if (!forzarActualizacion && cache.isCacheValido("proximos")) {
                Log.d(TAG, "Cache de próximos partidos válido. Intentando leer desde cache...")
                val datosCache = cache.leerPartidos("proximos")
                if (datosCache != null) {
                    Log.d(TAG, "Retornando ${datosCache.size} partidos desde cache Firestore.")
                    return Result.success(datosCache)
                }
                Log.d(TAG, "Cache nulo o vacío en Firestore. Intentando consultar la API...")
            } else {
                Log.d(TAG, "Saltando cache (forzarActualizacion=$forzarActualizacion o cache inválido). Consultando la API...")
            }

            // 2. Intentar llamar la API
            Log.d(TAG, "Consultando API TheSportsDB para liga ID: ${Constants.LIGA_BETPLAY_ID}")
            val respuesta = service.getProximosPartidos(Constants.LIGA_BETPLAY_ID)
            val partidos = respuesta.events ?: emptyList()
            Log.d(TAG, "La API retornó exitosamente ${partidos.size} próximos partidos.")

            // 3. Guardar en cache con expiración de 6 horas
            Log.d(TAG, "Guardando los ${partidos.size} partidos en cache Firestore...")
            cache.guardarPartidos(
                coleccion = "proximos",
                partidos = partidos,
                expiresInHours = Constants.CACHE_PROXIMOS_HORAS.toDouble()
            )

            Result.success(partidos)

        } catch (e: Exception) {
            Log.e(TAG, "Excepción en getProximosPartidos: ${e.localizedMessage}", e)
            // 4. Si API falla → intentar usar cache aunque esté vencido
            Log.d(TAG, "Intentando fallback a cache debido a error en la API...")
            val datosCache = cache.leerPartidos("proximos")
            if (datosCache != null) {
                Log.d(TAG, "Fallback exitoso: retornando ${datosCache.size} partidos expirados de cache.")
                Result.success(datosCache)
            } else {
                Log.e(TAG, "Fallo total: no hay datos de cache de fallback. Retornando error.")
                // 5. No hay cache → fallo total
                Result.failure(e)
            }
        }
    }

    suspend fun getUltimosResultados(forzarActualizacion: Boolean = false): Result<List<PartidoDTO>> {
        Log.d(TAG, "getUltimosResultados solicitado. forzarActualizacion=$forzarActualizacion")
        return try {
            // 1. Si NO forzar Y cache válido → retornar cache (expira en 30 min = 0.5 horas)
            if (!forzarActualizacion && cache.isCacheValido("resultados")) {
                Log.d(TAG, "Cache de resultados válido. Intentando leer desde cache...")
                val datosCache = cache.leerPartidos("resultados")
                if (datosCache != null) {
                    Log.d(TAG, "Retornando ${datosCache.size} resultados desde cache Firestore.")
                    return Result.success(datosCache)
                }
                Log.d(TAG, "Cache de resultados nulo. Consultando la API...")
            } else {
                Log.d(TAG, "Saltando cache resultados (forzarActualizacion=$forzarActualizacion o cache inválido). Consultando la API...")
            }

            // 2. Intentar llamar la API
            Log.d(TAG, "Consultando API TheSportsDB (resultados) para liga ID: ${Constants.LIGA_BETPLAY_ID}")
            val respuesta = service.getUltimosResultados(Constants.LIGA_BETPLAY_ID)
            val partidos = respuesta.events ?: emptyList()
            Log.d(TAG, "La API retornó exitosamente ${partidos.size} resultados pasados.")

            // 3. Guardar en cache con expiración de 30 minutos (0.5 horas)
            val expiresInHours = Constants.CACHE_RESULTADOS_MINUTOS.toDouble() / 60.0
            Log.d(TAG, "Guardando los ${partidos.size} resultados en cache Firestore...")
            cache.guardarPartidos(
                coleccion = "resultados",
                partidos = partidos,
                expiresInHours = expiresInHours
            )

            Result.success(partidos)

        } catch (e: Exception) {
            Log.e(TAG, "Excepción en getUltimosResultados: ${e.localizedMessage}", e)
            // 4. Si API falla → intentar usar cache aunque esté vencido
            Log.d(TAG, "Intentando fallback a cache debido a error en la API...")
            val datosCache = cache.leerPartidos("resultados")
            if (datosCache != null) {
                Log.d(TAG, "Fallback exitoso: retornando ${datosCache.size} resultados expirados de cache.")
                Result.success(datosCache)
            } else {
                Log.e(TAG, "Fallo total: no hay datos de cache de fallback. Retornando error.")
                // 5. No hay cache → fallo total
                Result.failure(e)
            }
        }
    }
}
