package com.mmushtaq04.coupoop.presentation.common

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mmushtaq04.coupoop.R

/** Two bouncy sticker tabs. The selected one grows and turns coral. */
@Composable
fun FunNavBar(selected: Int, onSelect: (Int) -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NavTab(stringResource(R.string.tab_home), selected == 0, { onSelect(0) }) {
                Image(painterResource(R.drawable.ic_mascot), null, Modifier.size(30.dp))
            }
            NavTab(stringResource(R.string.tab_history), selected == 1, { onSelect(1) }) {
                Icon(Icons.AutoMirrored.Filled.List, null, Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun RowScope.NavTab(label: String, isSelected: Boolean, onClick: () -> Unit, icon: @Composable () -> Unit) {
    val bounce = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
    val width by animateFloatAsState(if (isSelected) 1.7f else 1f, bounce, label = "tabWidth")
    val iconScale by animateFloatAsState(if (isSelected) 1.2f else 1f, bounce, label = "iconScale")

    Sticker(
        modifier = Modifier
            .weight(width.coerceAtLeast(0.5f))
            .height(62.dp)
            .semantics { selected = isSelected },
        color = if (isSelected) Coral else Color.White,
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.scale(iconScale)) { icon() }
            Text(label, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@ThemePreviews
@Composable
private fun FunNavBarPreview() = PreviewBox {
    var tab by remember { mutableIntStateOf(0) }
    FunNavBar(tab) { tab = it }
}
