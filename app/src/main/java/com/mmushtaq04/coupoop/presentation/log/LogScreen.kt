package com.mmushtaq04.coupoop.presentation.log

import com.mmushtaq04.coupoop.presentation.common.StickerButton
import com.mmushtaq04.coupoop.presentation.common.PreviewBox
import com.mmushtaq04.coupoop.presentation.common.ThemePreviews
import androidx.compose.runtime.mutableStateOf
import android.text.format.DateUtils
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import com.mmushtaq04.coupoop.presentation.common.Coral
import com.mmushtaq04.coupoop.presentation.common.Mint
import com.mmushtaq04.coupoop.presentation.common.Sticker
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.google.firebase.Timestamp
import com.mmushtaq04.coupoop.R
import com.mmushtaq04.coupoop.presentation.pairing.PendingInviteCard
import com.mmushtaq04.coupoop.data.firebase.LoggingManager
import com.mmushtaq04.coupoop.data.storage.StorageManager
import com.mmushtaq04.coupoop.presentation.feed.BristolTypePicker
import com.mmushtaq04.coupoop.presentation.feed.CelebrationBanner
import com.mmushtaq04.coupoop.presentation.feed.ConditionsPicker
import com.mmushtaq04.coupoop.presentation.feed.MoodPicker
import com.mmushtaq04.coupoop.presentation.feed.PoopColorPicker
import com.mmushtaq04.coupoop.presentation.feed.PoopFactCard
import com.mmushtaq04.coupoop.presentation.feed.RecapShare
import com.mmushtaq04.coupoop.presentation.feed.SectionLabel
import com.mmushtaq04.coupoop.presentation.feed.StatsStrip
import com.mmushtaq04.coupoop.presentation.feed.VolumePicker
import com.mmushtaq04.coupoop.ui.theme.CoupoopTheme
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit
import com.mmushtaq04.coupoop.ui.theme.LightCoral
import com.google.firebase.auth.FirebaseUser
import android.util.Log

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogScreen(
    user: FirebaseUser?,
    userId: String?,
    pairingId: String?,
    currentStreak: Int,
    weeklyCount: Int,
    logs: List<Map<String, Any>>,
    celebrationVisible: Boolean,
    onSuccess: (String) -> Unit,
    status: MutableState<String?>,
    onJoined: () -> Unit = {}
) {
    var openLogId by remember { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val failedMsg = stringResource(R.string.log_failed)
    val selectedBristol = remember { mutableStateOf<Int?>(null) }
    val selectedColor = remember { mutableStateOf<String?>(null) }
    val selectedMood = remember { mutableStateOf<String?>(null) }
    val selectedVolume = remember { mutableStateOf<String?>(null) }
    val selectedConditions = remember { mutableStateOf<Set<String>>(emptySet()) }
    
    val ctx = LocalContext.current
    val successMessages = listOf(
        R.string.logged_success_1,
        R.string.logged_success_2,
        R.string.logged_success_3,
        R.string.logged_success_4,
        R.string.logged_success_5,
        R.string.logged_success_6
    )
    val haptics = LocalHapticFeedback.current

    status.value?.let { message ->
        LaunchedEffect(message) {
            snackbar.showSnackbar(message)
            status.value = null
        }
    }

    val mine = logs.firstOrNull { it["userId"] == userId }
    val partner = logs.firstOrNull { it["userId"] != userId }
    fun today(log: Map<String, Any>?) =
        (log?.get("timestamp") as? Timestamp)?.let { DateUtils.isToday(it.toDate().time) } == true
    fun ago(log: Map<String, Any>?) = (log?.get("timestamp") as? Timestamp)?.let {
        DateUtils.getRelativeTimeSpanString(
            it.toDate().time, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS
        ).toString()
    }
    val partnerName = partner?.get("displayName") as? String ?: stringResource(R.string.partner)
    val headline = when {
        today(mine) && today(partner) -> stringResource(R.string.home_both)
        today(partner) -> stringResource(R.string.home_partner_first, partnerName)
        today(mine) -> stringResource(R.string.home_you_first, partnerName)
        else -> stringResource(R.string.home_quiet)
    }

    fun clearSelections() {
        selectedBristol.value = null
        selectedColor.value = null
        selectedMood.value = null
        selectedVolume.value = null
        selectedConditions.value = emptySet()
    }

    fun logNow() {
        val pid = pairingId ?: return
        val uid = userId ?: return
        if (openLogId != null) return
        clearSelections()
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        openLogId = LoggingManager.addLog(
            pairingId = pid, userId = uid, displayName = user?.displayName
        ) { success, msg ->
            if (success) {
                com.mmushtaq04.coupoop.data.notification.InactivityScheduler
                    .scheduleInactivityReminder(ctx.applicationContext)
            } else {
                Log.e("Coupoop", "Failed to add log: $msg")
                status.value = failedMsg
            }
        }
    }

    fun saveDetails() {
        val pid = pairingId ?: return
        val id = openLogId ?: return
        LoggingManager.updateDetails(
            pid, id,
            mapOf(
                "bristolType" to selectedBristol.value,
                "volume" to selectedVolume.value,
                "color" to selectedColor.value,
                "mood" to selectedMood.value,
                "conditions" to selectedConditions.value.toList().ifEmpty { null }
            )
        ) { ok -> if (!ok) status.value = failedMsg }
        openLogId = null
        onSuccess(ctx.getString(successMessages.random()))
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Sticker(Modifier.align(Alignment.End), color = Coral) {
                Text(stringResource(R.string.home_streak, currentStreak), fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PersonCard(stringResource(R.string.you), ago(mine), Mint, Modifier.weight(1f))
                PersonCard(partnerName, ago(partner), Coral, Modifier.weight(1f))
            }
            CelebrationBanner(visible = celebrationVisible)
            pairingId?.let { PendingInviteCard(it, onJoined) }
            Text(headline, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            Image(
                painter = painterResource(R.drawable.ic_mascot),
                contentDescription = null,
                modifier = Modifier.size(220.dp)
            )
        }

        SnackbarHost(snackbar)
        Sticker(Modifier.fillMaxWidth().height(82.dp), color = Coral, onClick = { logNow() }) {
            Text(stringResource(R.string.log_poop), style = MaterialTheme.typography.headlineLarge)
        }
        Spacer(Modifier.height(10.dp))
        Sticker(
            Modifier.fillMaxWidth(),
            onClick = { pairingId?.let { RecapShare.shareWeeklyRecap(ctx, it) } }
        ) {
            Text(stringResource(R.string.our_week, weeklyCount), style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(8.dp))
    }

    if (openLogId != null) {
        ModalBottomSheet(
            onDismissRequest = { openLogId = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(stringResource(R.string.logged_title), style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(12.dp))
                SectionLabel(stringResource(R.string.type_optional))
                BristolTypePicker(selectedBristol.value) { selectedBristol.value = it }
                Spacer(modifier = Modifier.height(16.dp))
                SectionLabel(stringResource(R.string.volume_optional))
                VolumePicker(selectedVolume.value) { selectedVolume.value = it }
                Spacer(modifier = Modifier.height(16.dp))
                SectionLabel(stringResource(R.string.color_optional))
                PoopColorPicker(selectedColor.value) { selectedColor.value = it }
                Spacer(modifier = Modifier.height(16.dp))
                SectionLabel(stringResource(R.string.mood_optional))
                MoodPicker(selectedMood.value) { selectedMood.value = it }
                Spacer(modifier = Modifier.height(16.dp))
                SectionLabel(stringResource(R.string.conditions_optional))
                ConditionsPicker(selectedConditions.value) { key ->
                    selectedConditions.value =
                        if (key in selectedConditions.value) selectedConditions.value - key
                        else selectedConditions.value + key
                }
                Spacer(modifier = Modifier.height(20.dp))
                StickerButton(
                color = Coral,
                    onClick = { saveDetails() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.save_log))
                }
                TextButton(onClick = { openLogId = null }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.skip))
                }
            }
        }
    }
}

@Composable
private fun PersonCard(name: String, lastLog: String?, color: Color, modifier: Modifier) {
    Sticker(modifier, color = color) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(name, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(lastLog ?: stringResource(R.string.no_log_yet), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@ThemePreviews
@Composable
private fun HomePreview() = PreviewBox {
    LogScreen(
        user = null,
        userId = "me",
        pairingId = "pair",
        currentStreak = 12,
        weeklyCount = 7,
        logs = listOf(mapOf("userId" to "partner", "displayName" to "Sara", "timestamp" to Timestamp.now())),
        celebrationVisible = false,
        onSuccess = {},
        status = remember { mutableStateOf<String?>(null) }
    )
}
