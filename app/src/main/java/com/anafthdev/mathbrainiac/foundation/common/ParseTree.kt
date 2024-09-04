package com.anafthdev.mathbrainiac.foundation.common

enum class Token {
    // Operator
    Plus,
    Minus,
    Multiply,
    Divide,
    Equals,

    // Literal (string or num)
    Literal,

    // Separator/punctuator
    OpenParent,
    ClosedParent,
    NewLine;

    companion object {
        val mathOperators = listOf(Plus, Minus, Multiply, Divide)
    }
}

interface Node

interface Literal<T>: Node {
    val value: T
}

data class IntLiteral(
    override val value: Int
): Literal<Int>

sealed class Expr: Node {
    abstract fun <T> accept(visitor: ExprVisitor<T>): T
}

interface ExprVisitor<T> {
    fun visitBinaryExpr(expr: BinaryExpr): T
    fun visitUnaryExpr(expr: UnaryExpr): T
    fun visitIntExpr(expr: IntExpr): T
}

class BinaryExpr(
    val left: Expr,
    val operator: Token,
    val right: Expr
): Expr() {
    override fun <T> accept(visitor: ExprVisitor<T>): T {
        return visitor.visitBinaryExpr(this)
    }
}

class UnaryExpr(
    val operator: Token,
    val operand: Expr
): Expr() {
    override fun <T> accept(visitor: ExprVisitor<T>): T {
        return visitor.visitUnaryExpr(this)
    }
}

class IntExpr(val value: Int): Expr() {
    override fun <T> accept(visitor: ExprVisitor<T>): T {
        return visitor.visitIntExpr(this)
    }
}

data class TokenInfo(
    val value: Any?,
    /**
     * Token type
     */
    val token: Token,
    /**
     * Line position
     */
    val line: Int,
    /**
     * Start position of the value
     */
    val startPos: Int,
    /**
     * Start position of the value
     */
    val endPos: Int
) {
    fun prettyPrint(): String {
        val valueStr = value?.toString() ?: "null"
        return """
        |Token:
        |  Type:     $token
        |  Value:    $valueStr
        |  Line:     $line
        |  StartPos: $startPos
        |  EndPos:   $endPos
        """.trimMargin()
    }
}

class Lexer(private val input: String) {

    /**
     * Pointer position in [currentLine]
     */
    private var currentPosition = 0

    /**
     * Pointer position from start (`0`) to end of [input] (last index of [input])
     */
    private var currentIndex = 0
    private var currentLine = 0

    private fun parseNumberLiteral(): TokenInfo {
        var num = ""
        val startPos = currentPosition

        do {
            num += input[currentIndex]
            currentIndex++
            currentPosition++

            if (currentIndex >= input.length) break
        } while (input[currentIndex].isDigit())

        return TokenInfo(IntLiteral(num.toInt()), Token.Literal, currentLine, startPos, currentPosition)
    }

    private fun checkWhiteSpace(): TokenInfo? {
        val startPos = currentPosition

        currentIndex++
        currentPosition++
        if (input[currentIndex] == 'n') {
            return TokenInfo(null, Token.NewLine, currentLine, startPos, currentPosition)
        }

        return null
    }

    fun tokenize(): List<TokenInfo> {
        val tokens = mutableListOf<TokenInfo>()

        while (currentIndex < input.length) {
            val currentInput = input[currentIndex]

            when {
                currentInput == '\\' -> checkWhiteSpace()?.let {
                    tokens.add(it)

                    currentLine++
                    currentIndex++
                    currentPosition = 0
                }
                currentInput.isDigit() -> tokens.add(parseNumberLiteral())
                else -> {
                    var token: Token? = null

                    if (currentInput == '+' || currentInput == '-' || currentInput == '*' || currentInput == '/') {
                        token = when (currentInput) {
                            '+' -> Token.Plus
                            '-' -> Token.Minus
                            '*' -> Token.Multiply
                            '/' -> Token.Divide
                            else -> throw UnsupportedOperationException("Unsupported operator $currentInput in index $currentIndex")
                        }
                    }

                    if (currentInput == '(') {
                        token = Token.OpenParent
                    }

                    if (currentInput == ')') {
                        token = Token.ClosedParent
                    }

                    if (currentInput == '=') {
                        token = Token.Equals
                    }

                    if (token != null) tokens.add(
                        TokenInfo(null, token, currentLine, currentPosition, currentPosition)
                    )

                    currentIndex++
                    currentPosition++
                }
            }
        }

        return tokens
    }
}

class Parser(private val tokenInfos: List<TokenInfo>) {
    private var currentIndex = 0

    fun parse(): Expr {
        return expr()
    }

    private fun expr(): Expr {
        var node = term()
        while (currentIndex < tokenInfos.size) {
            val tokenInfo = tokenInfos[currentIndex]

            when {
                tokenInfo.token == Token.Plus || tokenInfo.token == Token.Minus -> {
                    currentIndex++
                    node = BinaryExpr(node, tokenInfo.token, term())
                }
                else -> return node
            }
        }

        return node
    }

    private fun term(): Expr {
        var node = factor()
        while (currentIndex < tokenInfos.size) {
            val tokenInfo = tokenInfos[currentIndex]

            when {
                tokenInfo.token == Token.Divide || tokenInfo.token == Token.Multiply -> {
                    currentIndex++
                    node = BinaryExpr(node, tokenInfo.token, factor())
                }
                else -> return node
            }
        }

        return node
    }

    private fun factor(): Expr {
        val tokenInfo = tokenInfos[currentIndex]

        return when {
            tokenInfo.token == Token.OpenParent -> {
                currentIndex++ // Open braced
                val node = expr()
                currentIndex++ // Close braced
                node
            }
            tokenInfo.token == Token.Minus -> {
                currentIndex++
                UnaryExpr(tokenInfo.token, factor())
            }
            tokenInfo.token == Token.Literal -> {
                currentIndex++
                when (tokenInfo.value) {
                    is IntLiteral -> IntExpr(tokenInfo.value.value)
                    else -> throw Exception("Illegal literal \"${tokenInfo.value}\" in line ${tokenInfo.line} at position ${tokenInfo.startPos} until ${tokenInfo.endPos}")
                }
            }
            else -> throw Exception("Illegal token \"${tokenInfo.token}\" in line ${tokenInfo.line} at position ${tokenInfo.startPos} until ${tokenInfo.endPos}")
        }
    }
}

class CommonVisitor: ExprVisitor<Int> {
    override fun visitBinaryExpr(expr: BinaryExpr): Int {
        val left = expr.left.accept(this)
        val right = expr.right.accept(this)

        return when (expr.operator) {
            Token.Plus -> left + right
            Token.Minus -> left - right
            Token.Multiply -> left * right
            Token.Divide -> left / right
            else -> throw UnsupportedOperationException("Operator ${expr.operator} not supported for binary evaluation")
        }
    }

    override fun visitUnaryExpr(expr: UnaryExpr): Int {
        val operand = expr.operand.accept(this)

        return when (expr.operator) {
            Token.Plus -> operand
            Token.Minus -> -operand
            else -> throw Exception(
                "\"${expr.operator}\" operator not supported for unary expression"
            )
        }
    }

    override fun visitIntExpr(expr: IntExpr): Int {
        return expr.value
    }
}
