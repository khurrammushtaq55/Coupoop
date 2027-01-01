package com.mmushtaq04.coupoop.presentation.pairing

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mmushtaq04.coupoop.R
import com.mmushtaq04.coupoop.data.firebase.FirestoreRepository
import com.mmushtaq04.coupoop.data.firebase.PairingManager

/** Shows the invite code (and a join field) for as long as the user has no partner. */
@Composable
fun PendingInviteCard(pairingId: String, onJoined: () -> Unit) {
    if (LocalInspectionMode.current) return
    var waiting by remember(pairingId) { mutableStateOf(false) }
    var code by remember(pairingId) { mutableStateOf<String?>(null) }
    var error by remember(pairingId) { mutableStateOf<String?>(null) }
    var showJoin by remember { mutableStateOf(false) }
    var joinCode by remember { mutableStateOf("") }
    var joining by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }

    DisposableEffect(pairingId) {
        val registration = FirestoreRepository.db().collection("pairings").document(pairingId)
            .addSnapshotListener { snap, _ ->
                val members = snap?.get("memberIds") as? List<*>
                waiting = members != null && members.size < 2
            }
        onDispose { registration.remove() }
    }

    LaunchedEffect(waiting, attempt) {
        if (waiting) {
            PairingManager.createInvite { ok, result, message ->
                if (ok) { code = result; error = null } else error = message
            }
        }
    }

    if (!waiting) return

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        code?.let { InviteTicket(it) }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = { attempt++ }) { Text(stringResource(R.string.retry)) }
        }
        TextButton(onClick = { showJoin = !showJoin }) {
            Text(stringResource(R.string.have_partner_code))
        }
        if (showJoin) {
            JoinPanel(
                joinCode = joinCode,
                onCodeChange = { joinCode = it },
                onJoinClick = {
                    if (!joining) {
                        joining = true
                        PairingManager.acceptPairingByCode(joinCode) { ok, message ->
                            joining = false
                            if (ok) onJoined() else error = message
                        }
                    }
                }
            )
        }
    }
}
