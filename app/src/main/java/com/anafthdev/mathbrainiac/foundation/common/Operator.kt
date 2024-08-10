package com.anafthdev.mathbrainiac.foundation.common

enum class Operator {
    Plus,
    Minus,
    Multiply,
    Divide;

    val latexStyle: String
        get() = when (this) {
            Plus -> "+"
            Minus -> "-"
            Multiply -> "\\times"
            Divide -> "\\div"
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
    }
}
