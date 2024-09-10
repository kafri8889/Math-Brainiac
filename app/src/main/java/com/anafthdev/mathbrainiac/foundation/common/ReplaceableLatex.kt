package com.anafthdev.mathbrainiac.foundation.common

import com.anafthdev.mathbrainiac.data.MatrixStyle
import com.anafthdev.mathbrainiac.foundation.util.Replacement
import com.anafthdev.mathbrainiac.foundation.util.replaceMultipleRanges

abstract class ReplaceableLatex {

    abstract val latex: String

    abstract fun replaceFraction(id: String, numerator: String, denominator: String): String

    abstract fun replaceInt(id: String, num: String): String

    fun replaceFraction(id: String, numerator: Int, denominator: Int): String = replaceFraction(id, numerator.toString(), denominator.toString())

    /**
     * Merge two [ReplaceableLatex] to one
     */
    fun merge(other: ReplaceableLatex): ReplaceableLatex {
        val currentLatexLength = latex.length
        return Builder().apply {
            append(latex)
            append(other.latex)

            replaceableItems.forEach { addReplaceableItem(it) }
            other.replaceableItems.forEach { addReplaceableItem(it.adjustPosition(currentLatexLength)) }
        }.build()
    }

    protected abstract val replaceableItems: List<ReplaceableItem>

    class Builder : LatexBuilder() {
        /**
         * Current character position
         */
        private var currPos = 0

        private val replaceableItems = arrayListOf<ReplaceableItem>()

        override fun append(vararg s: String): Builder {
            for (ss in s) currPos += ss.length
            super.append(*s)
            return this
        }

        override fun append(vararg n: Int): Builder {
            for (num in n) currPos += num.toString().length
            super.append(*n)
            return this
        }

        override fun appendFraction(numerator: String, denominator: String): Builder {
            val latex = "\\frac{$numerator}{$denominator}"
            currPos += latex.length
            super.appendFraction(numerator, denominator)
            return this
        }

        override fun appendFraction(numerator: Int, denominator: Int): Builder {
            return appendFraction(numerator.toString(), denominator.toString())
        }

        override fun appendMatrix(matrix: List<List<String>>, style: MatrixStyle): Builder {
            super.appendMatrix(matrix, style)
            return this
        }

        fun appendReplaceableInt(
            id: String,
            numPlaceholder: String = "?"
        ): Builder {
            replaceableItems.add(ReplaceableInt(id, numPlaceholder, currPos))
            append(numPlaceholder)
            return this
        }

        fun appendReplaceableFraction(
            id: String,
            numeratorPlaceholder: String = "?",
            denominatorPlaceholder: String = "?"
        ): Builder {
            currPos += "\\frac{".length
            val numeratorPos = currPos
            currPos += "$numeratorPlaceholder}{".length
            val denominatorPos = currPos
            currPos += "$denominatorPlaceholder}".length

            replaceableItems.add(ReplaceableFraction(id, numeratorPlaceholder, denominatorPlaceholder, numeratorPos, denominatorPos))

            appendFraction(numeratorPlaceholder, denominatorPlaceholder)

            return this
        }

        fun build(): ReplaceableLatex {
            return object : ReplaceableLatex() {
                override val latex: String
                    get() = this@Builder.toString()

                override val replaceableItems: List<ReplaceableItem>
                    get() = this@Builder.replaceableItems

                override fun replaceFraction(id: String, numerator: String, denominator: String): String {
                    replaceableItems
                        .find { it.id == id }
                        ?.let {
                            if (it is ReplaceableFraction) {
                                return latex
                                    .replaceMultipleRanges(
                                        listOf(
                                            Replacement(it.numeratorPos, it.numeratorPlaceholder.length, numerator),
                                            Replacement(it.denominatorPos, it.denominatorPlaceholder.length, denominator),
                                        )
                                    )
                            }
                        }

                    return latex
                }

                override fun replaceInt(id: String, num: String): String {
                    replaceableItems
                        .find { it.id == id }
                        ?.let {
                            if (it is ReplaceableInt) {
                                return latex
                                    .replaceMultipleRanges(
                                        listOf(Replacement(it.pos, it.numPlaceholder.length, num))
                                    )
                            }
                        }

                    return latex
                }
            }
        }

        fun addReplaceableItem(item: ReplaceableItem) {
            replaceableItems.add(item)
        }
    }

    interface ReplaceableItem {
        val id: String
        fun adjustPosition(offset: Int): ReplaceableItem
    }

    private data class ReplaceableFraction(
        override val id: String,
        val numeratorPlaceholder: String,
        val denominatorPlaceholder: String,
        val numeratorPos: Int,
        val denominatorPos: Int
    ) : ReplaceableItem {
        override fun adjustPosition(offset: Int): ReplaceableItem {
            return copy(numeratorPos = numeratorPos + offset, denominatorPos = denominatorPos + offset)
        }
    }

    private data class ReplaceableInt(
        override val id: String,
        val numPlaceholder: String,
        val pos: Int
    ) : ReplaceableItem {
        override fun adjustPosition(offset: Int): ReplaceableItem {
            return copy(pos = pos + offset)
        }
    }
}

fun main() {
    val rep1 = ReplaceableLatex.Builder()
        .append("2 + ")
        .appendReplaceableInt("X", "X")
        .build()

    val rep2 = ReplaceableLatex.Builder()
        .append(" = ")
        .build()

    val rep3 = ReplaceableLatex.Builder()
        .appendReplaceableInt("YZ", "YdasdfdsZ")
        .build()

    val merged = rep1.merge(rep2).merge(rep3)

    // Expected: 2 + X = YZ
    println(merged.latex)

    // Expected: 2 + 1 = YZ
    println(merged.replaceInt("X", "1"))

    // Expected: 2 + X = 3
    // Got: 3+ X = YZ
    println(merged.replaceInt("YZ", "3"))

    println()

    val fr1 = ReplaceableLatex.Builder()
        .appendReplaceableFraction("fr1", "X", "Y")
        .build()

    val fr2 = ReplaceableLatex.Builder()
        .append(" => ")
        .build()

    val fr3 = ReplaceableLatex.Builder()
        .appendReplaceableFraction("fr3", "Song xinran", "Ju Jingyi")
        .build()

    val mergedFr = fr1.merge(fr2).merge(fr3)

    println(mergedFr.latex)
    println(mergedFr.replaceFraction("fr1", "2", "4"))
    println(mergedFr.replaceFraction("fr3", "1", "2"))
}
