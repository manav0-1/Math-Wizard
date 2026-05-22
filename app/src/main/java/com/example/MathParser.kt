package com.example

import kotlin.math.*

class MathParser {

    /**
     * Preprocesses the math expression string to:
     * - Convert any implicit multiplications like "2x" to "2*x", "x(x+1)" to "x*(x+1)"
     * - Normalize input (lowercase, normalize math symbols)
     */
    fun preprocess(expression: String, varName: String = "x"): String {
        var str = expression.replace(" ", "")
            .replace("π", "pi")
            .replace("×", "*")
            .replace("÷", "/")
            .lowercase()

        val sb = StringBuilder()
        var i = 0
        val functions = listOf("sin", "cos", "tan", "ln", "log", "exp", "sqrt", "abs")
        
        val v = varName.lowercase().firstOrNull() ?: 'x'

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
                    val isLastCharVarOrConstant = lastChar == v || lastChar == 'e' || lastChar == 'i' || lastChar == ')'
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
                    
                    val isLastVarChoice = lastChar == v || lastChar == 'e' || lastChar == 'i' || lastChar == ')'
                    val isCurrVarChoice = curr == v || curr == 'e' || curr == 'p' || curr == '('
                    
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

    sealed class Node {
        abstract fun eval(x: Double): Double
    }

    class NumberNode(private val value: Double) : Node() {
        override fun eval(x: Double) = value
    }

    class VarNode : Node() {
        override fun eval(x: Double) = x
    }

    class ConstNode(private val value: Double) : Node() {
        override fun eval(x: Double) = value
    }

    class UnaryOpNode(private val op: Char, private val node: Node) : Node() {
        override fun eval(x: Double): Double {
            val v = node.eval(x)
            return if (op == '-') -v else v
        }
    }

    class BinOpNode(private val op: Char, private val left: Node, private val right: Node) : Node() {
        override fun eval(x: Double): Double {
            val l = left.eval(x)
            val r = right.eval(x)
            return when (op) {
                '+' -> l + r
                '-' -> l - r
                '*' -> l * r
                '/' -> if (r == 0.0) Double.NaN else l / r
                '^' -> l.pow(r)
                else -> Double.NaN
            }
        }
    }

    class FuncNode(private val name: String, private val arg: Node) : Node() {
        override fun eval(x: Double): Double {
            val v = arg.eval(x)
            return when (name) {
                "sin" -> sin(v)
                "cos" -> cos(v)
                "tan" -> tan(v)
                "ln" -> ln(v)
                "log" -> log10(v)
                "exp" -> exp(v)
                "sqrt" -> if (v < 0.0) Double.NaN else sqrt(v)
                "abs" -> abs(v)
                else -> Double.NaN
            }
        }
    }

    /**
     * Parses the math dynamic expression of a single variable X.
     * Returns a lambda function wrapping the evaluated AST result.
     */
    fun parse(str: String, varName: String = "x"): (Double) -> Double {
        val processed = preprocess(str, varName)
        return try {
            if (processed.isEmpty()) {
                { Double.NaN }
            } else {
                val rootNode = ParserHelper(processed, varName).parse()
                val evaluator: (Double) -> Double = { xVal ->
                    try {
                        rootNode.eval(xVal)
                    } catch (e: Throwable) {
                        Double.NaN
                    }
                }
                evaluator
            }
        } catch (e: Throwable) {
            { Double.NaN }
        }
    }

    private class ParserHelper(val str: String, val varName: String = "x") {
        var pos = -1
        var ch = 0
        var depth = 0 // prevent stack overflow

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

        fun parse(): Node {
            nextChar()
            val x = parseExpression()
            if (pos < str.length) throw RuntimeException("Unexpected character: " + ch.toChar())
            return x
        }

        fun parseExpression(): Node {
            depth++
            if (depth > 200) throw RuntimeException("Expression too complex")
            var x = parseTerm()
            while (true) {
                if (eat('+'.code)) x = BinOpNode('+', x, parseTerm())
                else if (eat('-'.code)) x = BinOpNode('-', x, parseTerm())
                else break
            }
            depth--
            return x
        }

        fun parseTerm(): Node {
            var x = parseFactor()
            while (true) {
                if (eat('*'.code)) x = BinOpNode('*', x, parseFactor())
                else if (eat('/'.code)) x = BinOpNode('/', x, parseFactor())
                else break
            }
            return x
        }

        fun parseFactor(): Node {
            if (eat('+'.code)) return UnaryOpNode('+', parseFactor()) // unary plus
            if (eat('-'.code)) return UnaryOpNode('-', parseFactor()) // unary minus

            var x: Node
            val startPos = pos
            if (eat('('.code)) { // parentheses
                x = parseExpression()
                eat(')'.code)
            } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) { // numbers
                while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                x = NumberNode(str.substring(startPos, pos).toDouble())
            } else if ((ch >= 'a'.code && ch <= 'z'.code) || (ch >= 'A'.code && ch <= 'Z'.code)) { // functions, constants, or variables
                val startNamePos = pos
                while ((ch >= 'a'.code && ch <= 'z'.code) || (ch >= 'A'.code && ch <= 'Z'.code)) nextChar()
                val name = str.substring(startNamePos, pos).lowercase()
                
                val v = varName.lowercase()
                if (name == v) {
                    x = VarNode()
                } else if (name == "pi") {
                    x = ConstNode(Math.PI)
                } else if (name == "e") {
                    x = ConstNode(Math.E)
                } else {
                    val arg = parseFactor()
                    x = FuncNode(name, arg)
                }
            } else {
                throw RuntimeException("Unexpected expression character: " + ch.toChar())
            }

            if (eat('^'.code)) x = BinOpNode('^', x, parseFactor()) // exponentiation

            return x
        }
    }
}
