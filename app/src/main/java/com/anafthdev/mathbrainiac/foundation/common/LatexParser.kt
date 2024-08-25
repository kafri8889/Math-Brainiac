package com.anafthdev.mathbrainiac.foundation.common

object LatexParser {

    /**
     * Parse simple fraction, e.g: `\frac{1}{2}` or `frac{21}{3}`
     *
     * @return numerator and denominator, null if can't parse
     */
    fun parseFraction(latex: String): Pair<Int, Int>? {
        if (latex.isBlank()) return null

        // Menghapus spasi dan escape character di awal
        val cleanedLatex = if (latex[0] == '\\') {
            latex.trim().removePrefix("\\frac")
        } else latex.trim().removePrefix("frac")

        // Memastikan string dimulai dengan tanda '{'
        if (!cleanedLatex.startsWith("{")) return null

        var openBraces = 0
        var numerator = ""
        var denominator = ""

        var index = 0

        // Parsing numerator
        while (index < cleanedLatex.length) {
            val char = cleanedLatex[index]
            if (char == '{') {
                openBraces++
            } else if (char == '}') {
                openBraces--
                if (openBraces == 0) {
                    index++
                    break
                }
            }
            numerator += char
            index++
        }

        // Memastikan string setelah numerator dimulai dengan '{'
        if (index >= cleanedLatex.length || cleanedLatex[index] != '{') return null

        // Parsing denominator
        openBraces = 0
        while (index < cleanedLatex.length) {
            val char = cleanedLatex[index]
            if (char == '{') {
                openBraces++
            } else if (char == '}') {
                openBraces--
                if (openBraces == 0) {
                    break
                }
            }
            denominator += char
            index++
        }

        // Menghapus tanda '{' dan '}' dari numerator dan denominator
        numerator = numerator.removePrefix("{").removeSuffix("}")
        denominator = denominator.removePrefix("{").removeSuffix("}")

        return try {
            Pair(numerator.toInt(), denominator.toInt())
        } catch (e: NumberFormatException) { null }
    }

}
