package com.anafthdev.mathbrainiac.foundation.common

import com.anafthdev.mathbrainiac.foundation.util.Replacement
import com.anafthdev.mathbrainiac.foundation.util.replaceMultipleRanges

interface ReplaceableLatex {

    val latex: String

    fun replaceFraction(id: String, numerator: String, denominator: String): String

    fun replaceFraction(id: String, numerator: Int, denominator: Int): String = replaceFraction(id, numerator.toString(), denominator.toString())

}

class ReplaceableLatexBuilder: LatexBuilder() {

    /**
     * Current character position
     */
    private var currPos = 0

    private val replaceableItems = arrayListOf<ReplaceableItem>()

    override fun append(s: String): ReplaceableLatexBuilder {
        currPos += s.length
        super.append(s)
        return this
    }

    override fun append(s: Int): ReplaceableLatexBuilder {
        currPos += s.toString().length
        super.append(s)
        return this
    }

    override fun appendFraction(numerator: String, denominator: String): ReplaceableLatexBuilder {
        val latex = "\\frac{$numerator}{$denominator}"
        currPos += latex.length
        super.appendFraction(numerator, denominator)
        return this
    }

    override fun appendFraction(numerator: Int, denominator: Int): ReplaceableLatexBuilder {
        return appendFraction(numerator.toString(), denominator.toString())
    }

    fun appendReplaceableFraction(
        id: String,
        numeratorPlaceholder: String = "?",
        denominatorPlaceholder: String = "?"
    ): ReplaceableLatexBuilder {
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
        return object : ReplaceableLatex {
            override val latex: String
                get() = this@ReplaceableLatexBuilder.toString()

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
        }
    }

    private interface ReplaceableItem {
        val id: String
    }

    private data class ReplaceableFraction(
        override val id: String,
        val numeratorPlaceholder: String,
        val denominatorPlaceholder: String,
        val numeratorPos: Int,
        val denominatorPos: Int
    ): ReplaceableItem

}
