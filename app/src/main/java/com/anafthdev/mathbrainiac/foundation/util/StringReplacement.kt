package com.anafthdev.mathbrainiac.foundation.util

// A utility class for string replacement

data class Replacement(val position: Int, val length: Int, val replacement: String)

fun String.replaceMultipleRanges(replacements: Collection<Replacement>): String {
    val sortedReplacements = replacements.sortedBy { it.position }
    val result = StringBuilder(this)
    var offset = 0

    for (replacement in sortedReplacements) {
        result.replace(replacement.position + offset, replacement.position + offset + replacement.length, replacement.replacement)
        offset += replacement.replacement.length - replacement.length
    }

    return result.toString()
}
