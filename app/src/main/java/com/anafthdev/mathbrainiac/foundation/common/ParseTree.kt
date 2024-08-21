package com.anafthdev.mathbrainiac.foundation.common

interface Node

class BinaryOp(
    val left: Node,
    val op: Operator,
    val right: Node
): Node

class UnaryOp(
    val op: Operator,
    val operand: Node
): Node

class IntLiteral(
    val value: Int
): Node

class Tokenizer(private val input: String) {

    private var currentIndex = 0

    private fun parseNumber(): String {
        var num = ""

        do {
            num += input[currentIndex]
            currentIndex++

            if (currentIndex >= input.length) break
        } while (input[currentIndex].isDigit())

        return num
    }

    fun tokenize(): List<String> {
        val tokens = mutableListOf<String>()

        while (currentIndex < input.length) {
            val currentInput = input[currentIndex]

            when {
                currentInput.isWhitespace() -> currentIndex++
                currentInput.isDigit() -> tokens.add(parseNumber())
                else -> {
                    tokens.add(currentInput.toString())
                    currentIndex++
                }
            }
        }

        return tokens
    }
}

class ParseTree {

    fun calculate(node: Node): Int {
        return when (node) {
            is IntLiteral -> node.value
            is UnaryOp -> -calculate(node.operand)
            is BinaryOp -> when (node.op) {
                Operator.Plus -> calculate(node.left) + calculate(node.right)
                Operator.Minus -> calculate(node.left) - calculate(node.right)
                Operator.Multiply -> calculate(node.left) * calculate(node.right)
                Operator.Divide -> calculate(node.left) / calculate(node.right)
            }
            else -> throw IllegalStateException("Unknown node type: $node")
        }
    }
}

class Parser(private val tokens: List<String>) {

    private var currentIndex = 0

    fun parse(): Node {
        return expr()
    }

    private fun expr(): Node {
        var node = term()
        while (currentIndex < tokens.size) {
            when (val token = tokens[currentIndex]) {
                "+", "-" -> {
                    currentIndex++
                    node = BinaryOp(node, Operator.fromChar(token[0]), term())
                }
                else -> return node
            }
        }

        return node
    }

    private fun term(): Node {
        var node = factor()
        while (currentIndex < tokens.size) {
            when (val token = tokens[currentIndex]) {
                "*", "/" -> {
                    currentIndex++
                    node = BinaryOp(node, Operator.fromChar(token[0]), factor())
                }
                else -> return node
            }
        }

        return node
    }

    private fun factor(): Node {
        val token = tokens[currentIndex]

        return when {
            token == "(" -> {
                currentIndex++ // Open braced
                val node = expr()
                currentIndex++ // Close braced
                node
            }
            token == "-" -> {
                currentIndex++
                UnaryOp(Operator.fromChar(token[0]), factor())
            }
            token.all { it.isDigit() } -> {
                currentIndex++
                IntLiteral(token.toInt())
            }
            else -> throw IllegalArgumentException("Illegal token in index $currentIndex: $token")
        }
    }
}
