package com.quinielabetplay.utils

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object ConfigManager {

    private var cachedAdminEmails: Set<String>? = null

    suspend fun getAdminEmails(): Set<String> {
        if (cachedAdminEmails == null) {
            cachedAdminEmails = try {
                val db = FirebaseFirestore.getInstance()
                val doc = db.collection("config").document("admin").get().await()
                (doc.get("emails") as? List<*>)?.map { it.toString() }?.toSet()
                    ?: Constants.ADMIN_EMAILS.toSet()
            } catch (_: Exception) {
                Constants.ADMIN_EMAILS.toSet()
            }
        }
        return cachedAdminEmails!!
    }

    fun invalidateCache() {
        cachedAdminEmails = null
    }
}
