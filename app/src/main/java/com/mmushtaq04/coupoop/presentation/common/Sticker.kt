package com.mmushtaq04.coupoop.presentation.common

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
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val border = BorderStroke(3.dp, Ink)
    val body: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) { content() }
    }
    Box(modifier.padding(bottom = 5.dp), propagateMinConstraints = true) {
        Box(Modifier.matchParentSize().offset(y = 5.dp).background(Ink, shape))
        if (onClick != null) {
            Surface(onClick = onClick, shape = shape, color = color, contentColor = Ink, border = border, content = body)
        } else {
            Surface(shape = shape, color = color, contentColor = Ink, border = border, content = body)
        }
    }
}
