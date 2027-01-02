package com.mmushtaq04.coupoop.presentation.pairing

import android.content.Intent
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mmushtaq04.coupoop.presentation.common.Ink
import com.mmushtaq04.coupoop.presentation.common.PreviewBox
import com.mmushtaq04.coupoop.presentation.common.Sticker
import com.mmushtaq04.coupoop.presentation.common.ThemePreviews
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
        code?.let { CompactInvite(it) }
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

/** One-row version of the invite code, for Home and Settings. */
@Composable
private fun CompactInvite(code: String) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val shareText = stringResource(R.string.share_text, code)
    val buttonColors = ButtonDefaults.textButtonColors(contentColor = Ink)

    Sticker(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.your_invite_code), style = MaterialTheme.typography.labelSmall)
                Text(code, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, maxLines = 1)
            }
            TextButton(onClick = { clipboard.setText(AnnotatedString(code)) }, colors = buttonColors) {
                Text(stringResource(R.string.copy))
            }
            TextButton(
                onClick = {
                    val send = Intent(Intent.ACTION_SEND)
                        .putExtra(Intent.EXTRA_TEXT, shareText)
                        .setType("text/plain")
                    context.startActivity(Intent.createChooser(send, null))
                },
                colors = buttonColors
            ) {
                Text(stringResource(R.string.share))
            }
        }
    }
}

@ThemePreviews
@Composable
private fun CompactInvitePreview() = PreviewBox {
    Box(Modifier.padding(20.dp)) { CompactInvite("ABC234") }
}
