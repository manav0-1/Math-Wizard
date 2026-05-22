package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.SoundEffectConstants
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*
import com.example.ui.components.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                BoxWithConstraints {
                    val isWideScreen = maxWidth > 600.dp
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (isWideScreen) {
                            SideNavRail()
                        }
                        Scaffold(
                            containerColor = BrutalBg,
                            bottomBar = {
                                if (!isWideScreen) {
                                    BottomNavBar()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("app_scaffold")
                        ) { innerPadding ->
                            MainScreen(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== BESPOKE SEAMLESS CUSTOM VECTOR ICONS ====================

@Composable
fun CalculatorIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val density = this.density
        // Draw frame
        drawRoundRect(
            color = color,
            topLeft = Offset(2f * density, 1f * density),
            size = androidx.compose.ui.geometry.Size(18f * density, 20f * density),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f * density),
            style = Stroke(width = 1.5f * density)
        )
        // Draw screen
        drawRect(
            color = color,
            topLeft = Offset(4.5f * density, 3.5f * density),
            size = androidx.compose.ui.geometry.Size(13f * density, 4.5f * density),
            style = Stroke(width = 1.2f * density)
        )
        // Draw discrete small buttons
        val padW = 2.5f * density
        val padH = 1.2f * density
        for (row in 0..2) {
            for (col in 0..2) {
                drawRect(
                    color = color,
                    topLeft = Offset(4.5f * density + col * 4.5f * density, 10f * density + row * 3.2f * density),
                    size = androidx.compose.ui.geometry.Size(padW, padH)
                )
            }
        }
    }
}

@Composable
fun CalculusIcon(color: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(22.dp), contentAlignment = Alignment.Center) {
        Text(
            text = "∫",
            color = color,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
    }
}

@Composable
fun GraphIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val density = this.density
        // Draw axes lines
        drawLine(
            color = color.copy(alpha = 0.4f),
            start = Offset(1f * density, 11f * density),
            end = Offset(21f * density, 11f * density),
            strokeWidth = 1.2f * density
        )
        drawLine(
            color = color.copy(alpha = 0.4f),
            start = Offset(11f * density, 1f * density),
            end = Offset(11f * density, 21f * density),
            strokeWidth = 1.2f * density
        )
        // Draw plotted smooth curve
        val curvePath = Path().apply {
            moveTo(2f * density, 17f * density)
            quadraticTo(9f * density, 5f * density, 13f * density, 13f * density)
            quadraticTo(17f * density, 18f * density, 20f * density, 3f * density)
        }
        drawPath(
            path = curvePath,
            color = color,
            style = Stroke(width = 2f * density)
        )
    }
}

@Composable
fun HistoryIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val density = this.density
        // Draw outer clock circle
        drawCircle(
            color = color,
            radius = 9f * density,
            style = Stroke(width = 1.5f * density)
        )
        // Draw clock hands
        drawLine(
            color = color,
            start = Offset(11f * density, 11f * density),
            end = Offset(11f * density, 6.5f * density),
            strokeWidth = 1.5f * density
        )
        drawLine(
            color = color,
            start = Offset(11f * density, 11f * density),
            end = Offset(14f * density, 13f * density),
            strokeWidth = 1.5f * density
        )
    }
}

@Composable
fun AlgebraIcon(color: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(22.dp), contentAlignment = Alignment.Center) {
        Text(
            text = "[A]",
            color = color,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
    }
}

@Composable
fun LibraryIcon(color: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(22.dp), contentAlignment = Alignment.Center) {
        Text(
            text = "★",
            color = color,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
    }
}

@Composable
fun SideNavRail(viewModel: CalculatorViewModel = viewModel()) {
    val view = LocalView.current
    val playTick = {
        try {
            view.playSoundEffect(SoundEffectConstants.CLICK)
        } catch (e: Exception) {
            // Safe fallback
        }
    }

    val navTabs = listOf(
        "calculator" to ("Calculator" to @Composable { color: Color -> CalculatorIcon(color) }),
        "calculus" to ("Calculus" to @Composable { color: Color -> CalculusIcon(color) }),
        "graph" to ("Plotter" to @Composable { color: Color -> GraphIcon(color) }),
        "algebra" to ("Algebra" to @Composable { color: Color -> AlgebraIcon(color) }),
        "library" to ("Library" to @Composable { color: Color -> LibraryIcon(color) }),
        "history" to ("History" to @Composable { color: Color -> HistoryIcon(color) })
    )

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(88.dp)
            .background(Color.Transparent)
            .navigationBarsPadding()
            .padding(12.dp)
    ) {
        // Shadow drop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = 4.dp, y = 4.dp)
                .background(BrutalBorder, RoundedCornerShape(16.dp))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(BrutalOffWhite)
                .border(width = 3.dp, color = BrutalBorder, shape = RoundedCornerShape(16.dp))
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            navTabs.forEachIndexed { _, (tabKey, tabMeta) ->
                val isSelected = viewModel.currentTab == tabKey
                val tabTitle = tabMeta.first
                val iconRender = tabMeta.second

                val activeColor = BrutalBorder
                val inactiveColor = BrutalBorder.copy(alpha = 0.6f)
                val tabBg = if (isSelected) BrutalYellow else Color.Transparent

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .background(tabBg)
                        .clickable {
                            playTick()
                            viewModel.currentTab = tabKey
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    iconRender(if (isSelected) activeColor else inactiveColor)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tabTitle,
                        fontSize = 9.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                        color = if (isSelected) activeColor else inactiveColor,
                        fontFamily = FontFamily.SansSerif,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ==================== STYLISH BOTTOM NAVIGATION BAR ====================

@Composable
fun BottomNavBar(viewModel: CalculatorViewModel = viewModel()) {
    val view = LocalView.current
    val playTick = {
        try {
            view.playSoundEffect(SoundEffectConstants.CLICK)
        } catch (e: Exception) {
            // Safe fallback
        }
    }

    val navTabs = listOf(
        "calculator" to ("Calculator" to @Composable { color: Color -> CalculatorIcon(color) }),
        "calculus" to ("Calculus" to @Composable { color: Color -> CalculusIcon(color) }),
        "graph" to ("Plotter" to @Composable { color: Color -> GraphIcon(color) }),
        "algebra" to ("Algebra" to @Composable { color: Color -> AlgebraIcon(color) }),
        "library" to ("Library" to @Composable { color: Color -> LibraryIcon(color) }),
        "history" to ("History" to @Composable { color: Color -> HistoryIcon(color) })
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding()
            .padding(12.dp)
    ) {
        // Shadow drop
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = 4.dp, y = 4.dp)
                .background(BrutalBorder, RoundedCornerShape(16.dp))
                .height(64.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BrutalOffWhite)
                .border(width = 3.dp, color = BrutalBorder, shape = RoundedCornerShape(16.dp))
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            navTabs.forEachIndexed { index, (tabKey, tabMeta) ->
                val isSelected = viewModel.currentTab == tabKey
                val tabTitle = tabMeta.first
                val iconRender = tabMeta.second

                val activeColor = BrutalBorder
                val inactiveColor = BrutalBorder.copy(alpha = 0.6f)
                val tabBg = if (isSelected) BrutalYellow else Color.Transparent

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(tabBg)
                        .clickable {
                            playTick()
                            viewModel.currentTab = tabKey
                        }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    iconRender(if (isSelected) activeColor else inactiveColor)
                    if (isSelected) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tabTitle,
                            style = TextStyle(
                                color = activeColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                
                // Add vertical divider between tabs unless it's the last one
                if (index < navTabs.size - 1) {
                    Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(BrutalBorder.copy(alpha = 0.1f)))
                }
            }
        }
    }
}

// ==================== WORKSPACE CONTAINER ====================

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: CalculatorViewModel = viewModel()
) {
    val context = LocalContext.current
    val view = LocalView.current
    val playTick = {
        try {
            view.playSoundEffect(SoundEffectConstants.CLICK)
        } catch (e: Exception) {
            // Safe fallback
        }
    }

    Column(
        modifier = modifier
            .background(BrutalBg) // Bauhaus Light Beige Warm Sand background
    ) {
        // --- Header (Neo-Brutalist / Bauhaus Style) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrutalBg)
                .drawBehind {
                    // Thick bottom line border
                    val strokeWidthPx = 4.dp.toPx()
                    drawLine(
                        color = BrutalBorder,
                        start = Offset(0f, size.height - strokeWidthPx / 2),
                        end = Offset(size.width, size.height - strokeWidthPx / 2),
                        strokeWidth = strokeWidthPx
                    )
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Menu / Start key with solid outline shadow look
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BrutalWhite)
                    .border(width = 2.5.dp, color = BrutalBorder, shape = RoundedCornerShape(8.dp))
                    .clickable { 
                        playTick()
                        Toast.makeText(context, "Math Wizard CAS Lab v1.5", Toast.LENGTH_LONG).show()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("☰", fontWeight = FontWeight.Black, color = BrutalBorder, fontSize = 18.sp)
            }

            // High impact brand title
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "MATH WIZARD",
                    style = TextStyle(
                        color = BrutalBorder,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = (-1).sp
                    )
                )
                Text(
                    text = "NEO-BRUTALIST MATH LAB",
                    color = BrutalBorder.copy(alpha = 0.7f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 0.5.sp
                )
            }

            // Engine status badge
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BrutalYellow)
                    .border(width = 2.5.dp, color = BrutalBorder, shape = RoundedCornerShape(8.dp))
                    .clickable { 
                        playTick()
                        Toast.makeText(context, "Aether CAS AI Engine Online (Powered by Gemini)", Toast.LENGTH_SHORT).show()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("⚡", fontWeight = FontWeight.Bold, color = BrutalBorder, fontSize = 18.sp)
            }
        }

        // --- Active Workspace Content ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (viewModel.currentTab) {
                "calculator" -> CalculatorScreen(viewModel, playTick)
                "calculus" -> CalculusScreen(viewModel, playTick)
                "graph" -> GraphScreen(viewModel, playTick)
                "algebra" -> AlgebraScreen(viewModel, playTick)
                "library" -> LibraryScreen(viewModel, playTick, context)
                "history" -> HistoryScreen(viewModel, playTick, context)
            }
        }
    }
}

// ==================== TABS 1: CORE CALCULATOR ====================

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    playTick: () -> Unit
) {
    var angleMode by remember { mutableStateOf("DEG") } // DEG / RAD / HEX indicator toggling visual state
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("calculator_screen_landscape"),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left Column (LCD Display + Mode Toggles)
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Styled LCD White Brutalist panel display with drop offset shadow
                BrutalCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    backgroundColor = BrutalWhite,
                    borderWidth = 3.dp,
                    shadowOffset = 4.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "PROBLEM INPUT",
                                    style = TextStyle(
                                        color = BrutalBorder,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp,
                                        fontFamily = FontFamily.SansSerif
                                    )
                                )
                                BrutalLabel("LCD DISPLAY", backgroundColor = BrutalBorder, textColor = BrutalWhite)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = viewModel.calcInputStr.ifEmpty { "0" },
                                    style = TextStyle(
                                        color = BrutalBorder,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif,
                                        letterSpacing = (-0.5).sp,
                                        textAlign = TextAlign.End
                                    ),
                                    maxLines = 1,
                                    modifier = Modifier.testTag("calculator_input_text")
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End
                        ) {
                            if (viewModel.calcResultStr.isNotEmpty()) {
                                Text(
                                    text = "Evaluation result",
                                    color = BrutalDarkGrey,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = viewModel.calcResultStr,
                                        style = TextStyle(
                                            color = BrutalBorder, 
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Serif,
                                            textAlign = TextAlign.End,
                                            letterSpacing = (-1).sp
                                        ),
                                        maxLines = 1,
                                        modifier = Modifier.testTag("calculator_result_text")
                                    )
                                }
                                
                                if (viewModel.calcResultStr.toDoubleOrNull() != null) {
                                    Text(
                                        text = "≈ Symbolic Evaluated",
                                        color = BrutalDarkGrey.copy(alpha = 0.8f),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif
                                    )
                                }
                            }

                            viewModel.calcErrorMsg?.let { error ->
                                Text(
                                    text = error,
                                    color = BrutalRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.testTag("calculator_error_text")
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tool Mode selection tray capsules
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .border(width = 2.5.dp, color = BrutalBorder)
                            .background(BrutalOffWhite)
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf("DEG", "RAD", "HEX").forEach { mode ->
                            val isSelected = angleMode == mode
                            Box(
                                modifier = Modifier
                                    .background(if (isSelected) BrutalYellow else Color.Transparent)
                                    .then(
                                        if (isSelected) Modifier.border(width = 2.dp, color = BrutalBorder) else Modifier
                                    )
                                    .clickable {
                                        playTick()
                                        angleMode = mode
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode,
                                    color = BrutalBorder,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(BrutalBorder)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "REAL AUTO-CAS",
                            color = BrutalWhite,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                }
            }

            // Right Column (Keypad Grid - dynamically fills height without stretching aspect ratios)
            Column(
                modifier = Modifier
                    .weight(1.8f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val padGrid = listOf(
                    listOf("sin", "cos", "tan", "sqrt", "^"),
                    listOf("ln", "log", "e", "(", ")"),
                    listOf("7", "8", "9", "÷", "C"),
                    listOf("4", "5", "6", "×", "DEL"),
                    listOf("1", "2", "3", "-", "π"),
                    listOf("0", ".", "abs", "+", "=")
                )

                padGrid.forEach { rowKeys ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowKeys.forEach { key ->
                            val isNumX = key in listOf("7", "8", "9", "4", "5", "6", "1", "2", "3", "0", ".")
                            val isOpEqual = key == "="
                            val isBasicOp = key in listOf("÷", "×", "-", "+", "^")
                            val isDeleter = key in listOf("C", "DEL")

                            val bgTint = when {
                                isOpEqual -> BrutalYellow
                                isDeleter -> BrutalRed
                                isBasicOp -> BrutalBlue
                                isNumX -> BrutalWhite
                                else -> BrutalOffWhite
                            }

                            val fontColor = when {
                                isOpEqual -> BrutalBorder
                                isDeleter -> BrutalWhite
                                isBasicOp -> BrutalWhite
                                isNumX -> BrutalBorder
                                else -> BrutalBorder
                            }

                            val fSize = if (key.length > 3) 12f else 16f

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("key_${key}")
                            ) {
                                BrutalKeyButton(
                                    text = key,
                                    onClick = {
                                        playTick()
                                        viewModel.onCalculatorKeyPress(key)
                                    },
                                    backgroundColor = bgTint,
                                    textColor = fontColor,
                                    fontSize = fSize,
                                    isSerif = !isNumX && !isDeleter && !isOpEqual
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Portrait Mobile & Center Restricted Tablet view
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("calculator_screen")
        ) {
            // Styled LCD White Brutalist panel display with drop offset shadow
            BrutalCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.3f),
                backgroundColor = BrutalWhite,
                borderWidth = 3.dp,
                shadowOffset = 6.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PROBLEM INPUT",
                                style = TextStyle(
                                    color = BrutalBorder,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp,
                                    fontFamily = FontFamily.SansSerif
                                )
                            )
                            BrutalLabel("LCD DISPLAY", backgroundColor = BrutalBorder, textColor = BrutalWhite)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        // Horizontally scrollable equation input row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = viewModel.calcInputStr.ifEmpty { "0" },
                                style = TextStyle(
                                    color = BrutalBorder,
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif,
                                    letterSpacing = (-0.5).sp,
                                    textAlign = TextAlign.End
                                ),
                                maxLines = 1,
                                modifier = Modifier.testTag("calculator_input_text")
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End
                    ) {
                        if (viewModel.calcResultStr.isNotEmpty()) {
                            Text(
                                text = "Evaluation result",
                                color = BrutalDarkGrey,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = viewModel.calcResultStr,
                                    style = TextStyle(
                                        color = BrutalBorder, 
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Serif,
                                        textAlign = TextAlign.End,
                                        letterSpacing = (-1).sp
                                    ),
                                    maxLines = 1,
                                    modifier = Modifier.testTag("calculator_result_text")
                                )
                            }
                            
                            // Symbolic helper indicator if result is numerical
                            if (viewModel.calcResultStr.toDoubleOrNull() != null) {
                                Text(
                                    text = "≈ Symbolic Evaluated",
                                    color = BrutalDarkGrey.copy(alpha = 0.8f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif
                                )
                            }
                        }

                        viewModel.calcErrorMsg?.let { error ->
                            Text(
                                text = error,
                                color = BrutalRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.testTag("calculator_error_text")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tool Mode selection tray capsules
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .border(width = 2.5.dp, color = BrutalBorder)
                        .background(BrutalOffWhite)
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf("DEG", "RAD", "HEX").forEach { mode ->
                        val isSelected = angleMode == mode
                        Box(
                            modifier = Modifier
                                .background(if (isSelected) BrutalYellow else Color.Transparent)
                                .then(
                                    if (isSelected) Modifier.border(width = 2.dp, color = BrutalBorder) else Modifier
                                )
                                .clickable {
                                    playTick()
                                    angleMode = mode
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode,
                                color = BrutalBorder,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }

                // Quick mode helper tag in Brutalist design
                Box(
                    modifier = Modifier
                        .background(BrutalBorder)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "REAL AUTO-CAS",
                        color = BrutalWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Scientific Apple Keypad Grid (optimized layouts)
            val padGrid = listOf(
                listOf("sin", "cos", "tan", "sqrt", "^"),
                listOf("ln", "log", "e", "(", ")"),
                listOf("7", "8", "9", "÷", "C"),
                listOf("4", "5", "6", "×", "DEL"),
                listOf("1", "2", "3", "-", "π"),
                listOf("0", ".", "abs", "+", "=")
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(3.4f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                padGrid.forEach { rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowKeys.forEach { key ->
                            val isNumX = key in listOf("7", "8", "9", "4", "5", "6", "1", "2", "3", "0", ".")
                            val isOpEqual = key == "="
                            val isBasicOp = key in listOf("÷", "×", "-", "+", "^")
                            val isDeleter = key in listOf("C", "DEL")

                            // Color-coding match:
                            val bgTint = when {
                                isOpEqual -> BrutalYellow      // primary CAS action yellow
                                isDeleter -> BrutalRed         // clear red alert
                                isBasicOp -> BrutalBlue        // basic maths blue
                                isNumX -> BrutalWhite          // crisp white sheets
                                else -> BrutalOffWhite         // grey math functions
                            }

                            val fontColor = when {
                                isOpEqual -> BrutalBorder
                                isDeleter -> BrutalWhite
                                isBasicOp -> BrutalWhite
                                isNumX -> BrutalBorder
                                else -> BrutalBorder
                            }

                            val fSize = if (key.length > 3) 13f else 18f

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.15f)
                                    .testTag("key_${key}")
                            ) {
                                BrutalKeyButton(
                                    text = key,
                                    onClick = {
                                        playTick()
                                        viewModel.onCalculatorKeyPress(key)
                                    },
                                    backgroundColor = bgTint,
                                    textColor = fontColor,
                                    fontSize = fSize,
                                    isSerif = !isNumX && !isDeleter && !isOpEqual
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
      // ==================== TABS 2: CALCULUS WORKBENCH (BENTO GRID) ====================

@Composable
fun CalculusScreen(
    viewModel: CalculatorViewModel,
    playTick: () -> Unit
) {
    val context = LocalContext.current
    var isStepsExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("calculus_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // Bento Segment 1: Independent variables selector
        BrutalCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = BrutalWhite,
            borderWidth = 3.dp,
            shadowOffset = 4.dp
        ) {
            Column {
                Text(
                    text = "INDEPENDENT VARIABLE",
                    style = TextStyle(
                        color = BrutalBorder,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("x", "y", "t").forEach { variable ->
                        val isSelected = viewModel.calcLabVariable == variable
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .background(if (isSelected) BrutalYellow else BrutalOffWhite)
                                .border(
                                    width = 2.5.dp,
                                    color = BrutalBorder,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    playTick()
                                    viewModel.calcLabVariable = variable
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = variable,
                                style = TextStyle(
                                    color = BrutalBorder,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Serif
                                )
                            )
                        }
                    }
                }
            }
        }

        // Bento Segment 2: Calculus Tool bento list
        BrutalCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = BrutalWhite,
            borderWidth = 3.dp,
            shadowOffset = 4.dp
        ) {
            Column {
                Text(
                    text = "CALCULUS TOOLKIT",
                    style = TextStyle(
                        color = BrutalBorder,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))

                // 3-columns elegant Grid Layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // bento 1: INTEGRAL
                    val isInt = viewModel.calcLabOperation == "integral"
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(if (isInt) BrutalYellow else BrutalOffWhite)
                            .border(
                                width = 2.5.dp,
                                color = BrutalBorder,
                                shape = RoundedCornerShape(0.dp)
                            )
                            .clickable {
                                playTick()
                                viewModel.calcLabOperation = "integral"
                            },
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("∫", color = BrutalBorder, fontSize = 34.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black)
                        Text("Integral", color = BrutalBorder, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }

                    // bento 2: DERIVATIVE
                    val isDeriv = viewModel.calcLabOperation == "derivative"
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(if (isDeriv) BrutalYellow else BrutalOffWhite)
                            .border(
                                width = 2.5.dp,
                                color = BrutalBorder,
                                shape = RoundedCornerShape(0.dp)
                            )
                            .clickable {
                                playTick()
                                viewModel.calcLabOperation = "derivative"
                            },
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("d/d${viewModel.calcLabVariable}", color = BrutalBorder, fontSize = 22.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Derivative", color = BrutalBorder, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }

                    // bento 3: LIMITS
                    val isLimit = viewModel.calcLabOperation == "limit"
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(if (isLimit) BrutalYellow else BrutalOffWhite)
                            .border(
                                width = 2.5.dp,
                                color = BrutalBorder,
                                shape = RoundedCornerShape(0.dp)
                            )
                            .clickable {
                                playTick()
                                viewModel.calcLabOperation = "limit"
                            },
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("lim", color = BrutalBorder, fontSize = 24.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Limit", color = BrutalBorder, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Summatics card
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .background(BrutalOffWhite)
                            .border(width = 2.dp, color = BrutalBorder)
                            .clickable {
                                playTick()
                                Toast.makeText(context, "Summation utility. Enter sum formula below in CAS analyzer.", Toast.LENGTH_SHORT).show()
                            },
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Σ", color = BrutalBorder, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text("Sum", color = BrutalBorder.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    // Products card
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .background(BrutalOffWhite)
                            .border(width = 2.dp, color = BrutalBorder)
                            .clickable {
                                playTick()
                                Toast.makeText(context, "Product utility active.", Toast.LENGTH_SHORT).show()
                            },
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Π", color = BrutalBorder, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text("Product", color = BrutalBorder.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    // Quick tab coordinate navigator card
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .background(BrutalOffWhite)
                            .border(width = 2.dp, color = BrutalBorder)
                            .clickable {
                                playTick()
                                viewModel.currentTab = "graph" // seamlessly jump tabs!
                            },
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📈", fontSize = 18.sp)
                        Text("Plot Canvas", color = BrutalBorder, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // Bento Segment 3: Formula Inputs parameter forms
        BrutalCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = BrutalWhite,
            borderWidth = 3.dp,
            shadowOffset = 4.dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column {
                    Text(
                        text = "Function f(${viewModel.calcLabVariable})",
                        color = BrutalBorder,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    OutlinedTextField(
                        value = viewModel.calcLabExpression,
                        onValueChange = { viewModel.calcLabExpression = it },
                        placeholder = { Text("e.g. 3*${viewModel.calcLabVariable}^2 - cos(${viewModel.calcLabVariable})", color = BrutalBorder.copy(alpha = 0.4f)) },
                        textStyle = TextStyle(color = BrutalBorder, fontFamily = FontFamily.Serif, fontSize = 16.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = BrutalBorder,
                            unfocusedTextColor = BrutalBorder,
                            focusedBorderColor = BrutalBorder,
                            unfocusedBorderColor = BrutalBorder.copy(alpha = 0.5f),
                            focusedContainerColor = BrutalOffWhite,
                            unfocusedContainerColor = BrutalOffWhite
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(width = 2.dp, color = BrutalBorder)
                            .testTag("calculus_expression_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Custom Math Keyboard
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val keys = listOf("sin(", "cos(", "tan(", "ln(", "e^", "π", "√(", "(", ")", "^", "x")
                        for (k in keys) {
                            Box(
                                modifier = Modifier
                                    .background(BrutalOffWhite)
                                    .border(width = 2.dp, color = BrutalBorder)
                                    .clickable {
                                        playTick()
                                        viewModel.calcLabExpression += k
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(k, color = BrutalBorder, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }

                // contextual fields based on choice
                when (viewModel.calcLabOperation) {
                    "integral" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BrutalOffWhite)
                                .border(width = 2.dp, color = BrutalBorder)
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Switch(
                                    checked = viewModel.calcLabIsDefinite,
                                    onCheckedChange = { viewModel.calcLabIsDefinite = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = BrutalWhite,
                                        checkedTrackColor = BrutalYellow,
                                        uncheckedThumbColor = BrutalBorder,
                                        uncheckedTrackColor = BrutalOffWhite
                                    ),
                                    modifier = Modifier.testTag("definite_checkbox")
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Definite Integral Limits",
                                    color = BrutalBorder,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }

                            if (viewModel.calcLabIsDefinite) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = viewModel.calcLabLowerBound,
                                        onValueChange = { viewModel.calcLabLowerBound = it },
                                        label = { Text("Lower Bound (a)", color = BrutalBorder, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                        textStyle = TextStyle(color = BrutalBorder, fontFamily = FontFamily.Serif),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BrutalBorder,
                                            unfocusedBorderColor = BrutalBorder.copy(alpha = 0.5f),
                                            focusedContainerColor = BrutalWhite,
                                            unfocusedContainerColor = BrutalWhite
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).border(width = 2.dp, color = BrutalBorder).testTag("lower_bound_input")
                                    )
                                    OutlinedTextField(
                                        value = viewModel.calcLabUpperBound,
                                        onValueChange = { viewModel.calcLabUpperBound = it },
                                        label = { Text("Upper Bound (b)", color = BrutalBorder, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                        textStyle = TextStyle(color = BrutalBorder, fontFamily = FontFamily.Serif),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BrutalBorder,
                                            unfocusedBorderColor = BrutalBorder.copy(alpha = 0.5f),
                                            focusedContainerColor = BrutalWhite,
                                            unfocusedContainerColor = BrutalWhite
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).border(width = 2.dp, color = BrutalBorder).testTag("upper_bound_input")
                                    )
                                }
                            }
                        }
                    }
                    "limit" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth().background(BrutalOffWhite).border(width = 2.dp, color = BrutalBorder).padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = viewModel.calcLabLimitPoint,
                                onValueChange = { viewModel.calcLabLimitPoint = it },
                                label = { Text("Approaching Point (a)", color = BrutalBorder, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                textStyle = TextStyle(color = BrutalBorder, fontFamily = FontFamily.Serif),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrutalBorder,
                                    unfocusedBorderColor = BrutalBorder.copy(alpha = 0.5f),
                                    focusedContainerColor = BrutalWhite,
                                    unfocusedContainerColor = BrutalWhite
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).border(width = 2.dp, color = BrutalBorder).testTag("limit_point_input")
                            )
                        }
                    }
                }

                // Big gorgeous trigger CTA
                BrutalButton(
                    onClick = {
                        playTick()
                        viewModel.solveCalculusSymbolically()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("solve_calculus_button"),
                    backgroundColor = BrutalYellow
                ) {
                    Text(
                        text = "SOLVE SYMBOLICALLY",
                        color = BrutalBorder,
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                    )
                }
            }
        }

        // Output solution monitoring glass card
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            when (val state = viewModel.calcLabSolvingState) {
                is SolvingState.Idle -> {
                    BrutalCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = BrutalWhite,
                        borderWidth = 3.dp,
                        shadowOffset = 4.dp
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "CAS Engine Ready",
                                color = BrutalBorder,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Enter formulas and click solve to generate exact derivations.",
                                color = BrutalBorder.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
                is SolvingState.Solving -> {
                    BrutalCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = BrutalWhite,
                        borderWidth = 3.dp,
                        shadowOffset = 4.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = BrutalYellow,
                                trackColor = BrutalOffWhite,
                                strokeWidth = 4.dp,
                                modifier = Modifier.size(36.dp).testTag("calculus_loader")
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Analyzing symbolic solution...",
                                color = BrutalBorder,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
                is SolvingState.Error -> {
                    BrutalCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = BrutalRed,
                        shadowColor = BrutalBorder
                    ) {
                        Column {
                            Text(
                                text = "ANALYSIS EXCEPTION",
                                color = BrutalWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = state.message,
                                color = BrutalWhite,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.SansSerif,
                                modifier = Modifier.testTag("calculus_error_message")
                            )
                        }
                    }
                }
                is SolvingState.Solved -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Local numerical approximation card
                        viewModel.calcLabNumericalResult?.let { numStr ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(BrutalYellow.copy(alpha = 0.15f))
                                    .border(width = 2.dp, color = BrutalBorder)
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = numStr,
                                    color = BrutalBorder,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                        }

                        // Exact symbolic card
                        BrutalCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = BrutalWhite,
                            borderWidth = 3.dp,
                            shadowOffset = 5.dp
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "EXACT SOLUTION",
                                        color = BrutalBorder,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp,
                                        fontFamily = FontFamily.SansSerif
                                    )

                                    BrutalLabel("CAS VERIFIED", backgroundColor = BrutalYellow, textColor = BrutalBorder)
                                }

                                Text(
                                    text = state.symbolic,
                                    style = TextStyle(
                                        color = BrutalBorder,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Serif,
                                        letterSpacing = (-0.5).sp
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("calculus_symbolic_result")
                                )

                                HorizontalDivider(color = BrutalBorder, thickness = 2.dp)

                                // Step expander triggers
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            playTick()
                                            isStepsExpanded = !isStepsExpanded
                                        },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Mathematical derivation steps",
                                        color = BrutalBlue,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif
                                    )
                                    Text(
                                        text = if (isStepsExpanded) "[ - Hide ]" else "[ + Show Details ]",
                                        color = BrutalBorder,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.SansSerif
                                    )
                                }

                                if (isStepsExpanded) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(BrutalOffWhite)
                                            .border(width = 2.dp, color = BrutalBorder)
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = state.steps,
                                            style = TextStyle(
                                                color = BrutalBorder,
                                                fontSize = 13.sp,
                                                lineHeight = 20.sp,
                                                fontFamily = FontFamily.SansSerif
                                            ),
                                            modifier = Modifier.testTag("calculus_derivation_steps")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ==================== TABS 3: 2D PLOTTER ====================

@Composable
fun GraphScreen(
    viewModel: CalculatorViewModel,
    playTick: () -> Unit
) {
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("graph_screen_landscape"),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left Column: Equations parameters bound form
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BrutalCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = BrutalWhite,
                    borderWidth = 3.dp,
                    shadowOffset = 4.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "EQUATION OVERLAYS",
                            style = TextStyle(
                                color = BrutalBorder,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp,
                                fontFamily = FontFamily.SansSerif
                            )
                        )

                        // Slot 1 f(x) (Blue)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Checkbox(
                                checked = viewModel.graph1Enabled,
                                onCheckedChange = { viewModel.graph1Enabled = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = BrutalBlue,
                                    uncheckedColor = BrutalBorder,
                                    checkmarkColor = BrutalWhite
                                ),
                                modifier = Modifier.testTag("graph1_check").size(24.dp)
                            )
                            Text("f(x)=", color = BrutalBlue, fontWeight = FontWeight.Black, fontFamily = FontFamily.Serif, fontSize = 13.sp)
                            OutlinedTextField(
                                value = viewModel.graphFormula1,
                                onValueChange = { viewModel.graphFormula1 = it },
                                textStyle = TextStyle(color = BrutalBorder, fontFamily = FontFamily.Serif, fontSize = 13.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = BrutalBorder,
                                    unfocusedTextColor = BrutalBorder,
                                    focusedBorderColor = BrutalBorder,
                                    unfocusedBorderColor = BrutalBorder.copy(alpha = 0.5f),
                                    focusedContainerColor = BrutalOffWhite,
                                    unfocusedContainerColor = BrutalOffWhite
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(40.dp).border(width = 2.dp, color = BrutalBorder).testTag("graph1_input")
                            )
                        }

                        // Slot 2 g(x) (Red)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Checkbox(
                                checked = viewModel.graph2Enabled,
                                onCheckedChange = { viewModel.graph2Enabled = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = BrutalRed,
                                    uncheckedColor = BrutalBorder,
                                    checkmarkColor = BrutalWhite
                                ),
                                modifier = Modifier.testTag("graph2_check").size(24.dp)
                            )
                            Text("g(x)=", color = BrutalRed, fontWeight = FontWeight.Black, fontFamily = FontFamily.Serif, fontSize = 13.sp)
                            OutlinedTextField(
                                value = viewModel.graphFormula2,
                                onValueChange = { viewModel.graphFormula2 = it },
                                textStyle = TextStyle(color = BrutalBorder, fontFamily = FontFamily.Serif, fontSize = 13.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = BrutalBorder,
                                    unfocusedTextColor = BrutalBorder,
                                    focusedBorderColor = BrutalBorder,
                                    unfocusedBorderColor = BrutalBorder.copy(alpha = 0.5f),
                                    focusedContainerColor = BrutalOffWhite,
                                    unfocusedContainerColor = BrutalOffWhite
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(40.dp).border(width = 2.dp, color = BrutalBorder).testTag("graph2_input")
                            )
                        }

                        // Slot 3 h(x) (DarkGrey)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Checkbox(
                                checked = viewModel.graph3Enabled,
                                onCheckedChange = { viewModel.graph3Enabled = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = BrutalBorder,
                                    uncheckedColor = BrutalBorder,
                                    checkmarkColor = BrutalYellow
                                ),
                                modifier = Modifier.testTag("graph3_check").size(24.dp)
                            )
                            Text("h(x)=", color = BrutalBorder, fontWeight = FontWeight.Black, fontFamily = FontFamily.Serif, fontSize = 13.sp)
                            OutlinedTextField(
                                value = viewModel.graphFormula3,
                                onValueChange = { viewModel.graphFormula3 = it },
                                textStyle = TextStyle(color = BrutalBorder, fontFamily = FontFamily.Serif, fontSize = 13.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = BrutalBorder,
                                    unfocusedTextColor = BrutalBorder,
                                    focusedBorderColor = BrutalBorder,
                                    unfocusedBorderColor = BrutalBorder.copy(alpha = 0.5f),
                                    focusedContainerColor = BrutalOffWhite,
                                    unfocusedContainerColor = BrutalOffWhite
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(40.dp).border(width = 2.dp, color = BrutalBorder).testTag("graph3_input")
                            )
                        }
                    }
                }
            }

            // Right Column: Plot Canvas on top, Navigation console below
            Column(
                modifier = Modifier
                    .weight(1.8f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Grid canvas container
                BrutalCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("graph_canvas_container"),
                    backgroundColor = BrutalOffWhite,
                    borderWidth = 3.dp,
                    shadowOffset = 4.dp
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        GraphCanvas(
                            formula1 = viewModel.graphFormula1,
                            formula2 = viewModel.graphFormula2,
                            formula3 = viewModel.graphFormula3,
                            enabled1 = viewModel.graph1Enabled,
                            enabled2 = viewModel.graph2Enabled,
                            enabled3 = viewModel.graph3Enabled,
                            viewRange = viewModel.graphViewRange,
                            offsetX = viewModel.graphOffsetX,
                            offsetY = viewModel.graphOffsetY,
                            onPan = { deltaMathX, deltaMathY ->
                                viewModel.graphOffsetX += deltaMathX
                                viewModel.graphOffsetY += deltaMathY
                            },
                            onZoom = { zoomFactor ->
                                val newRange = viewModel.graphViewRange / zoomFactor
                                if (newRange > 0.001) {
                                    viewModel.graphViewRange = newRange
                                }
                            }
                        )

                        // Scale tag
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            BrutalLabel(
                                text = String.format(java.util.Locale.US, "Scale: ±%.1f", viewModel.graphViewRange),
                                backgroundColor = BrutalYellow,
                                textColor = BrutalBorder
                            )
                        }
                    }
                }

                // Coordinate control console
                BrutalCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = BrutalWhite,
                    borderWidth = 3.dp,
                    shadowOffset = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp, horizontal = 8.dp)
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "←" to "LEFT",
                            "→" to "RIGHT",
                            "↑" to "UP",
                            "↓" to "DOWN",
                            "Zoom In" to "ZOOM_IN",
                            "Zoom Out" to "ZOOM_OUT",
                            "Reset" to "RESET"
                        ).forEach { (dialLabel, directionAction) ->
                            val isReset = directionAction == "RESET"
                            val isZoomIn = directionAction == "ZOOM_IN"
                            val isZoomOut = directionAction == "ZOOM_OUT"
                            
                            val bgColor = when {
                                isReset -> BrutalYellow
                                isZoomIn -> BrutalBlue
                                isZoomOut -> BrutalRed
                                else -> BrutalOffWhite
                            }
                            val textColor = when {
                                isZoomIn || isZoomOut -> BrutalWhite
                                else -> BrutalBorder
                            }
                            
                            Box(
                                modifier = Modifier
                                    .height(36.dp)
                                    .background(bgColor, RoundedCornerShape(6.dp))
                                    .border(width = 2.dp, color = BrutalBorder, RoundedCornerShape(6.dp))
                                    .clickable {
                                        playTick()
                                        when (directionAction) {
                                            "ZOOM_IN" -> viewModel.zoomIn()
                                            "ZOOM_OUT" -> viewModel.zoomOut()
                                            else -> viewModel.pan(directionAction)
                                        }
                                    }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dialLabel,
                                    color = textColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Portrait Mobile & Center Restricted Tablet view
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("graph_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Equation overlays slots card
            BrutalCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = BrutalWhite,
                borderWidth = 3.dp,
                shadowOffset = 4.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "EQUATION BOUND COORDS",
                        style = TextStyle(
                            color = BrutalBorder,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                    )

                    // Slot 1 f(x) (Blue)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Checkbox(
                            checked = viewModel.graph1Enabled,
                            onCheckedChange = { viewModel.graph1Enabled = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = BrutalBlue,
                                uncheckedColor = BrutalBorder,
                                checkmarkColor = BrutalWhite
                            ),
                            modifier = Modifier.testTag("graph1_check")
                        )

                        Text(
                            text = "f(x) =",
                            color = BrutalBlue,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Serif,
                            fontSize = 14.sp
                        )

                        OutlinedTextField(
                            value = viewModel.graphFormula1,
                            onValueChange = { viewModel.graphFormula1 = it },
                            textStyle = TextStyle(color = BrutalBorder, fontFamily = FontFamily.Serif, fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = BrutalBorder,
                                unfocusedTextColor = BrutalBorder,
                                focusedBorderColor = BrutalBorder,
                                unfocusedBorderColor = BrutalBorder.copy(alpha = 0.5f),
                                focusedContainerColor = BrutalOffWhite,
                                unfocusedContainerColor = BrutalOffWhite
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(48.dp).border(width = 2.dp, color = BrutalBorder).testTag("graph1_input")
                        )
                    }

                    // Slot 2 g(x) (Red)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Checkbox(
                            checked = viewModel.graph2Enabled,
                            onCheckedChange = { viewModel.graph2Enabled = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = BrutalRed,
                                uncheckedColor = BrutalBorder,
                                checkmarkColor = BrutalWhite
                            ),
                            modifier = Modifier.testTag("graph2_check")
                        )

                        Text(
                            text = "g(x) =",
                            color = BrutalRed,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Serif,
                            fontSize = 14.sp
                        )

                        OutlinedTextField(
                            value = viewModel.graphFormula2,
                            onValueChange = { viewModel.graphFormula2 = it },
                            textStyle = TextStyle(color = BrutalBorder, fontFamily = FontFamily.Serif, fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = BrutalBorder,
                                unfocusedTextColor = BrutalBorder,
                                focusedBorderColor = BrutalBorder,
                                unfocusedBorderColor = BrutalBorder.copy(alpha = 0.5f),
                                focusedContainerColor = BrutalOffWhite,
                                unfocusedContainerColor = BrutalOffWhite
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(48.dp).border(width = 2.dp, color = BrutalBorder).testTag("graph2_input")
                        )
                    }

                    // Slot 3 h(x) (Yellow/DarkGrey)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Checkbox(
                            checked = viewModel.graph3Enabled,
                            onCheckedChange = { viewModel.graph3Enabled = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = BrutalBorder,
                                uncheckedColor = BrutalBorder,
                                checkmarkColor = BrutalYellow
                            ),
                            modifier = Modifier.testTag("graph3_check")
                        )

                        Text(
                            text = "h(x) =",
                            color = BrutalBorder,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Serif,
                            fontSize = 14.sp
                        )

                        OutlinedTextField(
                            value = viewModel.graphFormula3,
                            onValueChange = { viewModel.graphFormula3 = it },
                            textStyle = TextStyle(color = BrutalBorder, fontFamily = FontFamily.Serif, fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = BrutalBorder,
                                unfocusedTextColor = BrutalBorder,
                                focusedBorderColor = BrutalBorder,
                                unfocusedBorderColor = BrutalBorder.copy(alpha = 0.5f),
                                focusedContainerColor = BrutalOffWhite,
                                unfocusedContainerColor = BrutalOffWhite
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(48.dp).border(width = 2.dp, color = BrutalBorder).testTag("graph3_input")
                        )
                    }
                }
            }

            // Grid canvas container - utilizing elegant GraphCard
            BrutalCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("graph_canvas_container"),
                backgroundColor = BrutalOffWhite,
                borderWidth = 3.dp,
                shadowOffset = 5.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    GraphCanvas(
                        formula1 = viewModel.graphFormula1,
                        formula2 = viewModel.graphFormula2,
                        formula3 = viewModel.graphFormula3,
                        enabled1 = viewModel.graph1Enabled,
                        enabled2 = viewModel.graph2Enabled,
                        enabled3 = viewModel.graph3Enabled,
                        viewRange = viewModel.graphViewRange,
                        offsetX = viewModel.graphOffsetX,
                        offsetY = viewModel.graphOffsetY,
                        onPan = { deltaMathX, deltaMathY ->
                            viewModel.graphOffsetX += deltaMathX
                            viewModel.graphOffsetY += deltaMathY
                        },
                        onZoom = { zoomFactor ->
                            val newRange = viewModel.graphViewRange / zoomFactor
                            if (newRange > 0.001) {
                                viewModel.graphViewRange = newRange
                            }
                        }
                    )

                    // Scale tag styled like a soft floating ticket badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        BrutalLabel(
                            text = String.format(java.util.Locale.US, "Scale: ±%.1f", viewModel.graphViewRange),
                            backgroundColor = BrutalYellow,
                            textColor = BrutalBorder
                        )
                    }
                }
            }

            // Coordinate control console scrolling inputs
            BrutalCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = BrutalWhite,
                borderWidth = 3.dp,
                shadowOffset = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "←" to "LEFT",
                        "→" to "RIGHT",
                        "↑" to "UP",
                        "↓" to "DOWN",
                        "Zoom In" to "ZOOM_IN",
                        "Zoom Out" to "ZOOM_OUT",
                        "Reset" to "RESET"
                    ).forEach { (dialLabel, directionAction) ->
                        val isReset = directionAction == "RESET"
                        val isZoomIn = directionAction == "ZOOM_IN"
                        val isZoomOut = directionAction == "ZOOM_OUT"
                        
                        val bgColor = when {
                            isReset -> BrutalYellow
                            isZoomIn -> BrutalBlue
                            isZoomOut -> BrutalRed
                            else -> BrutalOffWhite
                        }
                        val textColor = when {
                            isZoomIn || isZoomOut -> BrutalWhite
                            else -> BrutalBorder
                        }
                        
                        Box(
                            modifier = Modifier
                                .height(42.dp)
                                .background(bgColor, RoundedCornerShape(6.dp))
                                .border(width = 2.dp, color = BrutalBorder, RoundedCornerShape(6.dp))
                                .clickable {
                                    playTick()
                                    when (directionAction) {
                                        "ZOOM_IN" -> viewModel.zoomIn()
                                        "ZOOM_OUT" -> viewModel.zoomOut()
                                        else -> viewModel.pan(directionAction)
                                    }
                                }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dialLabel,
                                color = textColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== TABS 4: ROOM ARCHIVE HISTORY ====================

@Composable
fun HistoryScreen(
    viewModel: CalculatorViewModel,
    playTick: () -> Unit,
    context: Context
) {
    val historyItems by viewModel.calculationHistory.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("history_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SAVED CALCULATIONS",
                color = BrutalBorder,
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp,
                    fontFamily = FontFamily.SansSerif
                )
            )

            if (historyItems.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .background(BrutalYellow)
                        .border(width = 2.dp, color = BrutalBorder)
                        .clickable {
                            playTick()
                            viewModel.clearAllHistory()
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("clear_history_btn")
                ) {
                    Text(
                        text = "Clear All",
                        color = BrutalBorder,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        }

        if (historyItems.isEmpty()) {
            BrutalCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = BrutalWhite,
                borderWidth = 3.dp,
                shadowOffset = 4.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Archive is empty",
                        color = BrutalBorder,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your evaluations from classical standard calc and CAS labs reside here.",
                        color = BrutalBorder.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(historyItems) { item ->
                    BrutalCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_item_${item.id}"),
                        backgroundColor = BrutalWhite,
                        borderWidth = 2.5.dp,
                        shadowOffset = 4.dp
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Category tagging indicators badge
                                val isCalculusSymbolic = item.type == "calculus"
                                val badgeColor = BrutalBorder
                                val badgeBg = if (isCalculusSymbolic) BrutalYellow else BrutalBlue
                                val labelTag = if (isCalculusSymbolic) "∫ CALC" else "± NUM"

                                BrutalLabel(text = labelTag, backgroundColor = badgeBg, textColor = badgeColor)

                                // Quick operational triggers
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Text(
                                        text = "Copy",
                                        color = BrutalBorder,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        modifier = Modifier.clickable {
                                            playTick()
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("SymCalcAnswer", "${item.expression} = ${item.result}")
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                        }
                                    )

                                    Text(
                                        text = "Restore",
                                        color = BrutalBorder,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        modifier = Modifier.clickable {
                                            playTick()
                                            if (isCalculusSymbolic) {
                                                // Extract expression from formatted label or set directly
                                                val cleanFormula = item.expression
                                                    .removePrefix("d/dx(").removePrefix("d/dy(").removePrefix("d/dt(")
                                                    .removeSuffix(")")
                                                    .removePrefix("∫ (").split(" d").first()
                                                    .removePrefix("∫").trim()
                                                
                                                viewModel.calcLabExpression = if (cleanFormula.length <= 1) item.expression else cleanFormula
                                                viewModel.currentTab = "calculus"
                                            } else {
                                                viewModel.calcInputStr = item.expression
                                                viewModel.currentTab = "calculator"
                                            }
                                            Toast.makeText(context, "Loaded into workspace", Toast.LENGTH_SHORT).show()
                                        }
                                    )

                                    Text(
                                        text = "Save ★",
                                        color = BrutalBlue,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        modifier = Modifier.clickable {
                                            playTick()
                                            viewModel.saveFormulaToLibrary(
                                                name = "Formula ${item.id}",
                                                formula = item.expression
                                            )
                                            Toast.makeText(context, "Saved to Library", Toast.LENGTH_SHORT).show()
                                        }
                                    )

                                    Text(
                                        text = "Delete",
                                        color = BrutalRed,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.SansSerif,
                                        modifier = Modifier
                                            .clickable {
                                                playTick()
                                                viewModel.deleteHistoryItem(item.id)
                                            }
                                            .testTag("delete_${item.id}")
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = item.expression,
                                color = BrutalBorder,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Serif
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Show standard output evaluation directly
                            Text(
                                text = item.result,
                                color = BrutalBorder.copy(alpha = 0.8f),
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== TABS 5: LINEAR ALGEBRA ====================
@Composable
fun AlgebraScreen(
    viewModel: CalculatorViewModel,
    playTick: () -> Unit
) {
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .testTag("algebra_screen_landscape"),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left Column (Matrix Lab core inputs & tool belt)
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BrutalCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = BrutalWhite,
                    borderWidth = 3.dp,
                    shadowOffset = 4.dp
                ) {
                    Column {
                        Text(
                            text = "MATRIX LAB",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = BrutalBorder
                        )
                        Text(
                            text = "Aether CAS Engine",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrutalBorder.copy(alpha=0.6f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = viewModel.algebraLabExpression,
                            onValueChange = { viewModel.algebraLabExpression = it },
                            placeholder = { Text("e.g. Find determinant of [[1, 2], [3, 4]]", color = BrutalBorder.copy(alpha = 0.4f), fontSize = 12.sp) },
                            textStyle = TextStyle(color = BrutalBorder, fontFamily = FontFamily.Serif, fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = BrutalBorder,
                                unfocusedTextColor = BrutalBorder,
                                focusedBorderColor = BrutalBorder,
                                unfocusedBorderColor = BrutalBorder.copy(alpha = 0.5f),
                                focusedContainerColor = BrutalOffWhite,
                                unfocusedContainerColor = BrutalOffWhite
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp)
                                .border(width = 2.dp, color = BrutalBorder)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Matrix Tool Belt (horizontal scrollable)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val templates = listOf(
                                "Determinant" to "Find determinant of [[1, 2], [3, 4]]",
                                "Inverse" to "Find inverse of [[2, 1], [1, 2]]",
                                "Eigenvalues" to "Find eigenvalues of [[0, 1], [-2, -3]]",
                                "Eigenvectors" to "Find eigenvectors of [[2, 1], [1, 2]]",
                                "Ax=b" to "Solve system [[2,1],[1,-1]] * x = [[5],[1]]",
                                "Multiply" to "Multiply [[1, 2], [3, 4]] and [[2, 0], [1, 2]]",
                                "Dot Product" to "Find the dot product of [1, 2, 3] and [4, 5, 6]",
                                "Cross Product" to "Find the cross product of [1, 2, 3] and [4, 5, 6]",
                                "RREF" to "RREF of [[1, 2, 3], [4, 5, 6]]",
                                "SVD" to "Singular Value Decomposition of [[1, 0], [0, -2]]",
                                "LU Factorization" to "LU Decomposition of [[2, 3], [5, 4]]"
                            )
                            
                            templates.forEach { (label, prompt) ->
                                Box(
                                    modifier = Modifier
                                        .background(BrutalOffWhite, shape = RoundedCornerShape(8.dp))
                                        .border(width = 2.dp, color = BrutalBorder, shape = RoundedCornerShape(8.dp))
                                        .clickable {
                                            playTick()
                                            viewModel.algebraLabExpression = prompt
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = label,
                                        color = BrutalBorder,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.SansSerif
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        BrutalButton(
                            onClick = {
                                playTick()
                                viewModel.solveAlgebraSymbolically()
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            backgroundColor = BrutalBlue,
                            shadowColor = BrutalBorder
                        ) {
                            Text("COMPUTE", color = BrutalWhite, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }
                    }
                }
            }

            // Right Column (Results outputs or friendly quick guide info)
            Column(
                modifier = Modifier
                    .weight(1.8f)
                    .fillMaxHeight()
            ) {
                if (viewModel.algebraLabSolvingState !is SolvingState.Idle) {
                    BrutalCard(
                        modifier = Modifier.fillMaxSize(),
                        backgroundColor = BrutalYellow,
                        borderWidth = 3.dp,
                        shadowOffset = 4.dp
                    ) {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()).padding(12.dp)
                        ) {
                            when (val state = viewModel.algebraLabSolvingState) {
                                is SolvingState.Solving -> {
                                    CircularProgressIndicator(color = BrutalBorder, modifier = Modifier.align(Alignment.CenterHorizontally).padding(20.dp))
                                }
                                is SolvingState.Error -> {
                                    Text(text = state.message, color = BrutalRed, fontWeight = FontWeight.Bold)
                                }
                                is SolvingState.Solved -> {
                                    Text("RESULT", fontSize = 10.sp, fontWeight = FontWeight.Black, color = BrutalBorder)
                                    Text(state.symbolic, fontSize = 20.sp, fontWeight = FontWeight.Black, color = BrutalBorder)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("STEPS", fontSize = 10.sp, fontWeight = FontWeight.Black, color = BrutalBorder)
                                    Text(state.steps, fontSize = 13.sp, fontFamily = FontFamily.Monospace, color = BrutalBorder)
                                }
                                else -> {}
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(BrutalOffWhite, RoundedCornerShape(12.dp))
                            .border(width = 3.dp, color = BrutalBorder, RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Awaiting computation inputs.\nUse templates on the left side or input systems dynamically.",
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = BrutalBorder.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    } else {
        // Portrait Mobile & Tablet center bounded
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BrutalCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = BrutalWhite,
                borderWidth = 3.dp,
                shadowOffset = 4.dp
            ) {
                Column {
                    Text(
                        text = "MATRIX LAB",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif,
                        color = BrutalBorder
                    )
                    Text(
                        text = "Aether CAS Engine",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrutalBorder.copy(alpha=0.6f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = viewModel.algebraLabExpression,
                        onValueChange = { viewModel.algebraLabExpression = it },
                        placeholder = { Text("e.g. Find determinant of [[1, 2], [3, 4]]", color = BrutalBorder.copy(alpha = 0.4f)) },
                        textStyle = TextStyle(color = BrutalBorder, fontFamily = FontFamily.Serif, fontSize = 16.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = BrutalBorder,
                            unfocusedTextColor = BrutalBorder,
                            focusedBorderColor = BrutalBorder,
                            unfocusedBorderColor = BrutalBorder.copy(alpha = 0.5f),
                            focusedContainerColor = BrutalOffWhite,
                            unfocusedContainerColor = BrutalOffWhite
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .border(width = 2.dp, color = BrutalBorder)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Matrix Tool Belt
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val templates = listOf(
                            "Determinant" to "Find determinant of [[1, 2], [3, 4]]",
                            "Inverse" to "Find inverse of [[2, 1], [1, 2]]",
                            "Eigenvalues" to "Find eigenvalues of [[0, 1], [-2, -3]]",
                            "Eigenvectors" to "Find eigenvectors of [[2, 1], [1, 2]]",
                            "Ax=b" to "Solve system [[2,1],[1,-1]] * x = [[5],[1]]",
                            "Multiply" to "Multiply [[1, 2], [3, 4]] and [[2, 0], [1, 2]]",
                            "Dot Product" to "Find the dot product of [1, 2, 3] and [4, 5, 6]",
                            "Cross Product" to "Find the cross product of [1, 2, 3] and [4, 5, 6]",
                            "RREF" to "RREF of [[1, 2, 3], [4, 5, 6]]",
                            "SVD" to "Singular Value Decomposition of [[1, 0], [0, -2]]",
                            "LU Factorization" to "LU Decomposition of [[2, 3], [5, 4]]"
                        )
                        
                        templates.forEach { (label, prompt) ->
                            Box(
                                modifier = Modifier
                                    .background(BrutalOffWhite, shape = RoundedCornerShape(8.dp))
                                    .border(width = 2.dp, color = BrutalBorder, shape = RoundedCornerShape(8.dp))
                                    .clickable {
                                        playTick()
                                        viewModel.algebraLabExpression = prompt
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    color = BrutalBorder,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    BrutalButton(
                        onClick = {
                            playTick()
                            viewModel.solveAlgebraSymbolically()
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        backgroundColor = BrutalBlue,
                        shadowColor = BrutalBorder
                    ) {
                        Text("COMPUTE", color = BrutalWhite, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                }
            }

            // Result Container
            if (viewModel.algebraLabSolvingState !is SolvingState.Idle) {
                BrutalCard(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    backgroundColor = BrutalYellow,
                    borderWidth = 3.dp,
                    shadowOffset = 4.dp
                ) {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()).padding(12.dp)
                    ) {
                        when (val state = viewModel.algebraLabSolvingState) {
                            is SolvingState.Solving -> {
                                CircularProgressIndicator(color = BrutalBorder, modifier = Modifier.align(Alignment.CenterHorizontally).padding(20.dp))
                            }
                            is SolvingState.Error -> {
                                Text(text = state.message, color = BrutalRed, fontWeight = FontWeight.Bold)
                            }
                            is SolvingState.Solved -> {
                                Text("RESULT", fontSize = 10.sp, fontWeight = FontWeight.Black, color = BrutalBorder)
                                Text(state.symbolic, fontSize = 22.sp, fontWeight = FontWeight.Black, color = BrutalBorder)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("STEPS", fontSize = 10.sp, fontWeight = FontWeight.Black, color = BrutalBorder)
                                Text(state.steps, fontSize = 14.sp, fontFamily = FontFamily.Monospace, color = BrutalBorder)
                            }
                            else -> {}
                        }
                    }
                }
            }
        }
    }
}

// ==================== TABS 6: SAVED FORMULAS LIBRARY ====================
@Composable
fun LibraryScreen(
    viewModel: CalculatorViewModel,
    playTick: () -> Unit,
    context: android.content.Context
) {
    val formulas by viewModel.savedFormulas.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (formulas.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Library is empty.\nSave favorites from Calculus and History.", color = BrutalBorder, textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontWeight = FontWeight.Bold)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(formulas, key = { it.id }) { item ->
                    BrutalCard(
                        modifier = Modifier.fillMaxWidth().animateItem(),
                        backgroundColor = BrutalWhite,
                        borderWidth = 3.dp,
                        shadowOffset = 4.dp
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(item.name, color = BrutalBlue, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                Text(
                                    "Delete",
                                    color = BrutalRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.clickable { playTick(); viewModel.deleteSavedFormula(item.id) }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(item.formula, color = BrutalBorder, fontWeight = FontWeight.Black, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier.background(BrutalOffWhite).border(width=2.dp, color=BrutalBorder).clickable {
                                        playTick()
                                        viewModel.calcLabExpression = item.formula
                                        viewModel.currentTab = "calculus"
                                        android.widget.Toast.makeText(context, "Loaded in Lab", android.widget.Toast.LENGTH_SHORT).show()
                                    }.padding(horizontal=10.dp, vertical=6.dp)
                                ) {
                                    Text("Analyze", fontWeight = FontWeight.Black, fontSize = 11.sp, color = BrutalBorder)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

