package com.anafthdev.mathbrainiac.foundation.common

enum class Operator {
    Plus,
    Minus,
    Multiply,
    Divide;

    /**
     * Return the operator symbol
     */
    val symbol: Char
        get() = when (this) {
            Plus -> '+'
            Minus -> '-'
            Multiply -> '*'
            Divide -> '/'
        }

    val latexStyle: String
        get() = when (this) {
            Plus -> "+"
            Minus -> "-"
            Multiply -> "\\times"
            Divide -> "\\div"
        }

    fun inverse(): Operator {
        return when (this) {
            Plus -> Minus
            Minus -> Plus
            Multiply -> Divide
            Divide -> Multiply
        }
    }

    companion object {
        fun fromChar(char: Char): Operator {
            return when (char) {
                '+' -> Plus
                '-' -> Minus
                '*' -> Multiply
                '/' -> Divide
                else -> throw IllegalArgumentException("Illegal operator: $char")
            }
        }

        fun isOperator(s: String): Boolean {
            if (s.length == 1) {
                try {
                    fromChar(s[0])
                    return true
                } catch (e: IllegalArgumentException) { return false }
            }

            val supportedOperator = listOf(
                "+", "-", "*", "/", "\\times", "\\div"
            )

            return s in supportedOperator
        }
    }
}
