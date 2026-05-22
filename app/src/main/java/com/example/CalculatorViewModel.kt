package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.*
import java.math.BigDecimal

sealed interface SolvingState {
    object Idle : SolvingState
    object Solving : SolvingState
    data class Solved(val symbolic: String, val steps: String) : SolvingState
    data class Error(val message: String) : SolvingState
}

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {
    private val historyDao = HistoryDatabase.getDatabase(application).historyDao
    private val mathParser = MathParser()

    // Active screen Navigation tabs
    var currentTab by mutableStateOf("calculator") // "calculator", "calculus", "graph", "history"

    // --- STANDARD CALCULATOR STATE ---
    var calcInputStr by mutableStateOf("")
    var calcResultStr by mutableStateOf("")
    var calcErrorMsg by mutableStateOf<String?>(null)

    // --- CALCULUS LAB STATE ---
    var calcLabExpression by mutableStateOf("3*x^2 - 4*x")
    var calcLabOperation by mutableStateOf("derivative") // "derivative", "integral", "limit"
    var calcLabVariable by mutableStateOf("x")
    var calcLabLimitPoint by mutableStateOf("0")
    var calcLabIsDefinite by mutableStateOf(false)
    var calcLabLowerBound by mutableStateOf("0")
    var calcLabUpperBound by mutableStateOf("2")
    var calcLabSolvingState by mutableStateOf<SolvingState>(SolvingState.Idle)
    
    // Calculated local numerical results
    var calcLabNumericalResult by mutableStateOf<String?>(null)

    // --- 2D GRAPHING VIEWPORT STATE ---
    var graphFormula1 by mutableStateOf("x^2 - 3")
    var graphFormula2 by mutableStateOf("sin(x)")
    var graphFormula3 by mutableStateOf("cos(2*x)")
    var graph1Enabled by mutableStateOf(true)
    var graph2Enabled by mutableStateOf(true)
    var graph3Enabled by mutableStateOf(false)

    // Range from -viewRange to +viewRange for X and Y in the math grid
    var graphViewRange by mutableStateOf(10.0)
    var graphOffsetX by mutableStateOf(0.0) // Translation of graph origin horizontally
    var graphOffsetY by mutableStateOf(0.0) // Translation of graph origin vertically

    // --- ROOM DATABASE Reactive History List ---
    val calculationHistory: StateFlow<List<HistoryItem>> = historyDao.getAllHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val savedFormulas: StateFlow<List<SavedFormula>> = historyDao.getSavedFormulas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveFormulaToLibrary(name: String, formula: String) {
        viewModelScope.launch {
            historyDao.insertSavedFormula(SavedFormula(name = name, formula = formula))
        }
    }

    fun deleteSavedFormula(id: Long) {
        viewModelScope.launch {
            historyDao.deleteSavedFormulaById(id)
        }
    }

    // --- STANDARD CALCULATOR ACTIONS ---
    fun onCalculatorKeyPress(key: String) {
        calcErrorMsg = null
        when (key) {
            "C" -> {
                calcInputStr = ""
                calcResultStr = ""
            }
            "DEL" -> {
                if (calcInputStr.isNotEmpty()) {
                    calcInputStr = calcInputStr.dropLast(1)
                }
            }
            "=" -> {
                evaluateStandardCalculator()
            }
            "sin", "cos", "tan", "ln", "log", "exp", "sqrt", "abs" -> {
                calcInputStr += "$key("
            }
            "π" -> {
                calcInputStr += "π"
            }
            "e" -> {
                calcInputStr += "e"
            }
            else -> {
                calcInputStr += key
            }
        }
    }

    private fun evaluateStandardCalculator() {
        if (calcInputStr.isEmpty()) return
        try {
            val evaluator = mathParser.parse(calcInputStr)
            val result = evaluator(0.0) // standard calc evaluates directly
            
            if (result.isNaN()) {
                calcResultStr = "Error"
                calcErrorMsg = "Invalid mathematical operation."
            } else {
                // Round to maximum 6 decimal places for cleaner visual display
                calcResultStr = formatValue(result)
                calcErrorMsg = null
                
                // Automatically persist calculation to SQL History
                saveToHistory(calcInputStr, calcResultStr, "standard")
            }
        } catch (e: Throwable) {
            calcResultStr = "Error"
            calcErrorMsg = e.localizedMessage ?: "Syntax error"
        }
    }

    // --- LOCAL NUMERICAL SOLVER ---
    fun runLocalNumericalCalculus() {
        calcLabNumericalResult = null
        val expr = calcLabExpression
        val variable = calcLabVariable
        if (expr.isEmpty() || variable.isEmpty()) return

        try {
            val evaluator = mathParser.parse(expr, variable)
            
            when (calcLabOperation) {
                "derivative" -> {
                    // Estimate derivative of f(x) at x = 2 as a solid mathematical standard sample point
                    val pointVal = 2.0
                    val h = 1e-5
                    val fPlus = evaluator(pointVal + h)
                    val fMinus = evaluator(pointVal - h)
                    val derivNum = (fPlus - fMinus) / (2.0 * h)
                    
                    if (!derivNum.isNaN() && !derivNum.isInfinite()) {
                        calcLabNumericalResult = "Numerical Estimate f'(2) ≈ ${formatValue(derivNum)}"
                    }
                }
                "integral" -> {
                    if (calcLabIsDefinite) {
                        val lower = calcLabLowerBound.toDoubleOrNull() ?: 0.0
                        val upper = calcLabUpperBound.toDoubleOrNull() ?: 1.0
                        
                        // Simpson's rule integration with N = 1000 intervals
                        val n = 1000
                        val h = (upper - lower) / n
                        var sum = evaluator(lower) + evaluator(upper)
                        
                        for (i in 1 until n) {
                            val x = lower + i * h
                            val weight = if (i % 2 == 0) 2.0 else 4.0
                            val fVal = evaluator(x)
                            if (fVal.isNaN() || fVal.isInfinite()) {
                                sum = Double.NaN
                                break
                            }
                            sum += weight * fVal
                        }
                        val integralNum = (h / 3.0) * sum
                        if (!integralNum.isNaN() && !integralNum.isInfinite()) {
                            calcLabNumericalResult = "Definite Numerical Int ≈ ${formatValue(integralNum)} [bounds: $lower, $upper]"
                        }
                    }
                }
            }
        } catch (e: Throwable) {
            // Suppress local parser syntax errors from logging, as Gemini API handles it
        }
    }

    // --- ALGEBRA LAB STATE ---
    var algebraLabExpression by mutableStateOf("")
    var algebraLabSolvingState: SolvingState by mutableStateOf(SolvingState.Idle)

    fun solveAlgebraSymbolically() {
        if (algebraLabExpression.isBlank()) {
            algebraLabSolvingState = SolvingState.Error("Please enter a mathematical expression.")
            return
        }

        algebraLabSolvingState = SolvingState.Solving
        viewModelScope.launch {
            val result = GeminiSolver.solveMath(
                operation = "generic",
                expression = "Solve the following linear algebra problem: ${algebraLabExpression}. Provide operations on vectors/matrices, determinants, eigenvalues, etc.",
                variable = "x"
            )

            if (result.first == "Error" || result.first == "API Key Error") {
                algebraLabSolvingState = SolvingState.Error(result.second)
            } else {
                algebraLabSolvingState = SolvingState.Solved(result.first, result.second)
                
                saveToHistory(
                    expression = "Matrix Math",
                    resultValue = "${result.first}\n\n${result.second}",
                    type = "algebra"
                )
            }
        }
    }

    fun solveCalculusSymbolically() {
        if (calcLabExpression.isBlank()) {
            calcLabSolvingState = SolvingState.Error("Please enter a mathematical expression.")
            return
        }

        // Run local numerical analysis simultaneously for advanced lab insights
        runLocalNumericalCalculus()

        calcLabSolvingState = SolvingState.Solving
        viewModelScope.launch {
            val bounds = if (calcLabOperation == "integral" && calcLabIsDefinite) {
                Pair(calcLabLowerBound, calcLabUpperBound)
            } else {
                null
            }

            val limitPoint = if (calcLabOperation == "limit") {
                calcLabLimitPoint
            } else {
                null
            }

            val result = GeminiSolver.solveMath(
                operation = calcLabOperation,
                expression = calcLabExpression,
                variable = calcLabVariable,
                bounds = bounds,
                limitPoint = limitPoint
            )

            if (result.first == "Error" || result.first == "API Key Error") {
                calcLabSolvingState = SolvingState.Error(result.second)
            } else {
                calcLabSolvingState = SolvingState.Solved(result.first, result.second)
                
                // Construct a beautiful formula representation for local History
                val formattedLabel = when (calcLabOperation) {
                    "derivative" -> "d/d${calcLabVariable}(${calcLabExpression})"
                    "integral" -> {
                        if (calcLabIsDefinite) {
                            "∫(${calcLabLowerBound} to ${calcLabUpperBound}) (${calcLabExpression}) d${calcLabVariable}"
                        } else {
                            "∫ (${calcLabExpression}) d${calcLabVariable}"
                        }
                    }
                    "limit" -> "lim(${calcLabVariable}→${calcLabLimitPoint}) (${calcLabExpression})"
                    else -> calcLabExpression
                }
                
                saveToHistory(
                    expression = formattedLabel,
                    resultValue = "${result.first}\n\n${result.second}",
                    type = "calculus"
                )
            }
        }
    }

    // --- GRAPH CONTROLLER ACTIONS ---
    fun zoomIn() {
        if (graphViewRange > 0.5) {
            graphViewRange *= 0.7
        }
    }

    fun zoomOut() {
        if (graphViewRange < 1000.0) {
            graphViewRange *= 1.4
        }
    }

    fun pan(direction: String) {
        val multiplier = graphViewRange * 0.15
        when (direction) {
            "LEFT" -> graphOffsetX -= multiplier
            "RIGHT" -> graphOffsetX += multiplier
            "UP" -> graphOffsetY += multiplier
            "DOWN" -> graphOffsetY -= multiplier
            "RESET" -> {
                graphOffsetX = 0.0
                graphOffsetY = 0.0
                graphViewRange = 10.0
            }
        }
    }

    // --- HISTORY ACTIONS ---
    fun saveToHistory(expression: String, resultValue: String, type: String) {
        viewModelScope.launch {
            historyDao.insertHistory(
                HistoryItem(
                    expression = expression,
                    result = resultValue,
                    type = type
                )
            )
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            historyDao.clearHistory()
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            historyDao.deleteHistoryById(id)
        }
    }

    // Helper formatter
    private fun formatValue(v: Double): String {
        if (v.isNaN()) return "NaN"
        if (v.isInfinite()) return if (v > 0) "Infinity" else "-Infinity"
        val exact = BigDecimal(v).setScale(6, java.math.RoundingMode.HALF_UP).toDouble()
        // If it's effectively a whole integer, drop trailing .0
        return if (exact % 1.0 == 0.0) {
            exact.toLong().toString()
        } else {
            exact.toString()
        }
    }
}
