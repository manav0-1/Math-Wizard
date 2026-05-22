package com.example

import kotlin.math.*

class MathParser {

    /**
     * Preprocesses the math expression string to:
     * - Convert any implicit multiplications like "2x" to "2*x", "x(x+1)" to "x*(x+1)"
     * - Normalize input (lowercase, normalize math symbols)
     */
    fun preprocess(expression: String): String {
        var str = expression.replace(" ", "")
            .replace("π", "pi")
            .replace("×", "*")
            .replace("÷", "/")
            .lowercase()

        val sb = StringBuilder()
        var i = 0
        val functions = listOf("sin", "cos", "tan", "ln", "log", "exp", "sqrt", "abs")
        
        while (i < str.length) {
            // Check if a known function name starts at index i
            var matchedFunc: String? = null
            for (f in functions) {
                if (str.startsWith(f, i)) {
                    matchedFunc = f
                    break
                }
            }
            
            if (matchedFunc != null) {
                // If there's a preceding digit/variable/rparen, insert explicit '*'
                if (sb.isNotEmpty()) {
                    val lastChar = sb.last()
                    val isLastCharDigit = lastChar.isDigit() || lastChar == '.'
                    val isLastCharVarOrConstant = lastChar == 'x' || lastChar == 'e' || lastChar == 'i' || lastChar == ')'
                    if (isLastCharDigit || isLastCharVarOrConstant) {
                        sb.append('*')
                    }
                }
                sb.append(matchedFunc)
                i += matchedFunc.length
            } else {
                val curr = str[i]
                
                // If there's a preceding character, check for implicit multiplication
                if (sb.isNotEmpty()) {
                    val lastChar = sb.last()
                    val isLastDigit = lastChar.isDigit() || lastChar == '.'
                    val isCurrDigit = curr.isDigit() || curr == '.'
                    
                    val isLastVarChoice = lastChar == 'x' || lastChar == 'e' || lastChar == 'i' || lastChar == ')'
                    val isCurrVarChoice = curr == 'x' || curr == 'e' || curr == 'p' || curr == '('
                    
                    if (isLastDigit && isCurrVarChoice) {
                        sb.append('*')
                    } else if (isLastVarChoice && (isCurrDigit || isCurrVarChoice)) {
                        sb.append('*')
                    }
                }
                sb.append(curr)
                i++
            }
        }
        return sb.toString()
    }

    /**
     * Parses the math dynamic expression of a single variable X.
     * Returns a lambda function wrapping the evaluated result.
     */
    fun parse(str: String): (Double) -> Double {
        val processed = preprocess(str)
        return { xVal ->
            try {
                if (processed.isEmpty()) {
                    Double.NaN
                } else {
                    ParserHelper(processed, xVal).parse()
                }
            } catch (e: Exception) {
                Double.NaN
            }
        }
    }

    private class ParserHelper(val str: String, val xVal: Double) {
        var pos = -1
        var ch = 0

        fun nextChar() {
            pos++
            ch = if (pos < str.length) str[pos].code else -1
        }

        fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < str.length) throw RuntimeException("Unexpected character: " + ch.toChar())
            return x
        }

        // expression = term | expression `+` term | expression `-` term
        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                if (eat('+'.code)) x += parseTerm() // addition
                else if (eat('-'.code)) x -= parseTerm() // subtraction
                else break
            }
            return x
        }

        // term = factor | term `*` factor | term `/` factor
        fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                if (eat('*'.code)) x *= parseFactor() // multiplication
                else if (eat('/'.code)) {
                    val divisor = parseFactor()
                    x = if (divisor == 0.0) Double.NaN else x / divisor // division
                } else break
            }
            return x
        }

        // factor = `+` factor | `-` factor | `(` expression `)` | number | functionName factor | factor `^` factor
        fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor() // unary plus
            if (eat('-'.code)) return -parseFactor() // unary minus

            var x: Double
            val startPos = pos
            if (eat('('.code)) { // parentheses
                x = parseExpression()
                eat(')'.code)
            } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) { // numbers
                while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                x = str.substring(startPos, pos).toDouble()
            } else if ((ch >= 'a'.code && ch <= 'z'.code) || (ch >= 'A'.code && ch <= 'Z'.code)) { // functions, constants, or variables
                while ((ch >= 'a'.code && ch <= 'z'.code) || (ch >= 'A'.code && ch <= 'Z'.code)) nextChar()
                val name = str.substring(startPos, pos).lowercase()
                if (name == "x") {
                    x = xVal
                } else if (name == "pi") {
                    x = Math.PI
                } else if (name == "e") {
                    x = Math.E
                } else {
                    val arg = parseFactor()
                    x = when (name) {
                        "sin" -> sin(arg)
                        "cos" -> cos(arg)
                        "tan" -> tan(arg)
                        "ln" -> ln(arg)
                        "log" -> log10(arg)
                        "exp" -> exp(arg)
                        "sqrt" -> {
                            if (arg < 0.0) Double.NaN else sqrt(arg)
                        }
                        "abs" -> abs(arg)
                        else -> throw RuntimeException("Unknown function: $name")
                    }
                }
            } else {
                throw RuntimeException("Unexpected expression character: " + ch.toChar())
            }

            if (eat('^'.code)) x = x.pow(parseFactor()) // exponentiation

            return x
        }
    }
}
