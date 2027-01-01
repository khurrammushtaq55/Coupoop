package com.mmushtaq04.coupoop.data.firebase

import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

object PairingManager {
    private val db: FirebaseFirestore by lazy { FirestoreRepository.db() }

    private val functions: FirebaseFunctions by lazy { FirebaseFunctions.getInstance() }

    /** Returns the pending invite code, creating the pairing or a fresh code if needed. */
    fun createInvite(onResult: (success: Boolean, inviteCode: String?, message: String?) -> Unit) {
        functions.getHttpsCallable("createInvite").call()
            .addOnSuccessListener { res ->
                val code = (res.getData() as? Map<*, *>)?.get("code") as? String
                onResult(code != null, code, null)
            }
            .addOnFailureListener { e -> onResult(false, null, e.localizedMessage) }
    }

    fun acceptPairingByCode(code: String, onResult: (success: Boolean, message: String?) -> Unit) {
        functions.getHttpsCallable("joinPairing").call(mapOf("code" to code))
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.localizedMessage) }
    }

    fun getFirstPairingForUser(userUid: String, onResult: (pairingId: String?) -> Unit) {
        db.collection("pairings")
            .whereArrayContains("memberIds", userUid)
            .limit(1)
            .get()
            .addOnSuccessListener { snap ->
                if (snap.isEmpty) {
                    onResult(null)
                } else {
                    onResult(snap.documents[0].id)
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    fun leavePairing(pairingId: String, userUid: String, onResult: (success: Boolean, message: String?) -> Unit) {
        db.collection("pairings").document(pairingId)
            .update("memberIds", FieldValue.arrayRemove(userUid))
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.localizedMessage) }
    }
}
