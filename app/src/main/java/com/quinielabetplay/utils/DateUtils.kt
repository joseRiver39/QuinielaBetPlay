package com.quinielabetplay.utils

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {

    private val bogotaZone = ZoneId.of("America/Bogota")
    private val utcZone = ZoneId.of("UTC")

    /**
     * Convierte "2026-05-25" + "20:00:00" (UTC) a "Dom 25 May · 3:00 PM" (Colombia UTC-5)
     */
    fun formatFechaPartido(fecha: String, hora: String): String {
        return try {
            val localDate = LocalDate.parse(fecha)
            val localTime = LocalTime.parse(hora.take(8)) // "20:00:00"
            val utcDateTime = ZonedDateTime.of(LocalDateTime.of(localDate, localTime), utcZone)
            val bogotaDateTime = utcDateTime.withZoneSameInstant(bogotaZone)

            val diaSemana = bogotaDateTime.dayOfWeek.getDisplayName(
                java.time.format.TextStyle.SHORT,
                Locale("es", "CO")
            ).replaceFirstChar { it.uppercase() }

            val mes = bogotaDateTime.month.getDisplayName(
                java.time.format.TextStyle.SHORT,
                Locale("es", "CO")
            ).replaceFirstChar { it.uppercase() }

            val horaFormateada = bogotaDateTime.format(
                DateTimeFormatter.ofPattern("h:mm a", Locale("es", "CO"))
            ).uppercase()

            "$diaSemana ${bogotaDateTime.dayOfMonth} $mes · $horaFormateada"
        } catch (e: Exception) {
            "$fecha · $hora"
        }
    }

    /**
     * Retorna true si el partido ya pasó (fecha/hora en zona Colombia)
     */
    fun partidoFinalizado(fecha: String, hora: String): Boolean {
        return try {
            val localDate = LocalDate.parse(fecha)
            val localTime = LocalTime.parse(hora.take(8))
            val utcDateTime = ZonedDateTime.of(LocalDateTime.of(localDate, localTime), utcZone)
            val bogotaDateTime = utcDateTime.withZoneSameInstant(bogotaZone)
            ZonedDateTime.now(bogotaZone).isAfter(bogotaDateTime)
        } catch (e: Exception) {
            false
        }
    }
}
