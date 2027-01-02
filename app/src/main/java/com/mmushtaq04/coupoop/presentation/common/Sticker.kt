package com.mmushtaq04.coupoop.presentation.common

import androidx.compose.ui.draw.alpha
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.MaterialTheme
import com.mmushtaq04.coupoop.ui.theme.CoupoopTheme
import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val Ink = Color(0xFF2A1B3D)
val Coral = Color(0xFFFF6B4A)
val Mint = Color(0xFF7DDFC3)

/** Chunky card or button with a thick outline and solid drop shadow. */
@Composable
fun Sticker(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    onClick: (() -> Unit)? = null,
    contentColor: Color = Ink,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val border = BorderStroke(3.dp, Ink)
    val body: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) { content() }
    }
    Box(modifier.padding(bottom = 5.dp).alpha(if (enabled) 1f else 0.5f), propagateMinConstraints = true) {
        Box(Modifier.matchParentSize().offset(y = 5.dp).background(Ink, shape))
        if (onClick != null) {
            Surface(onClick = onClick, enabled = enabled, shape = shape, color = color, contentColor = contentColor, border = border, content = body)
        } else {
            Surface(shape = shape, color = color, contentColor = contentColor, border = border, content = body)
        }
    }
}

@Composable
fun StickerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) = Sticker(modifier, color = color, onClick = onClick, enabled = enabled, content = content)

/** Light and dark preview of the same composable. */
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
annotation class ThemePreviews

@Composable
fun PreviewBox(content: @Composable () -> Unit) {
    CoupoopTheme {
        Surface(color = MaterialTheme.colorScheme.background, content = content)
    }
}
