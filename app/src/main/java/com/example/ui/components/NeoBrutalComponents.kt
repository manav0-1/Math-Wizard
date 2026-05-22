package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrutalBorder
import com.example.ui.theme.BrutalWhite
import com.example.ui.theme.BrutalYellow

private val brutalShape = RoundedCornerShape(8.dp)

@Composable
fun BrutalCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = BrutalWhite,
    shadowColor: Color = BrutalBorder,
    shadowOffset: Dp = 4.dp,
    borderWidth: Dp = 3.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
    ) {
        // Shadow layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(shadowColor, shape = brutalShape)
                .clip(brutalShape)
        )
        // Content layer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor, shape = brutalShape)
                .border(width = borderWidth, color = shadowColor, shape = brutalShape)
                .clip(brutalShape)
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun BrutalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = BrutalYellow,
    shadowColor: Color = BrutalBorder,
    shadowOffset: Dp = 4.dp,
    borderWidth: Dp = 3.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
    ) {
        // Shadow layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(shadowColor, shape = brutalShape)
                .clip(brutalShape)
        )
        // Clickable top layer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor, shape = brutalShape)
                .border(width = borderWidth, color = shadowColor, shape = brutalShape)
                .clip(brutalShape)
                .clickable { onClick() }
                .padding(vertical = 12.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

@Composable
fun BrutalKeyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = BrutalWhite,
    textColor: Color = BrutalBorder,
    shadowOffset: Dp = 3.dp,
    borderWidth: Dp = 2.5.dp,
    fontSize: Float = 18f,
    isSerif: Boolean = false
) {
    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
    ) {
        // Shadow layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(BrutalBorder, shape = brutalShape)
                .clip(brutalShape)
        )
        // Button layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor, shape = brutalShape)
                .border(width = borderWidth, color = BrutalBorder, shape = brutalShape)
                .clip(brutalShape)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = TextStyle(
                    color = textColor,
                    fontSize = fontSize.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = if (isSerif) FontFamily.Serif else FontFamily.SansSerif
                )
            )
        }
    }
}

@Composable
fun BrutalLabel(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = BrutalBorder,
    textColor: Color = BrutalWhite
) {
    Box(
        modifier = modifier
            .background(backgroundColor, shape = brutalShape)
            .border(width = 1.dp, color = BrutalBorder, shape = brutalShape)
            .clip(brutalShape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif
        )
    }
}
