package com.anafthdev.mathbrainiac.foundation.extension

import kotlin.random.Random

/**
 * Random the [IntRange]
 *
 * @param exclusion exclusion index
 */
fun IntRange.randomExcluding(vararg exclusion: Int): Int {
    var ran: Int? = null

    while (ran == null || ran in exclusion) {
        ran = this.random(Random)
    }

    return ran
}

/**
 * Random the [IntRange]
 *
 * @param exclusion exclusion index
 * @param attempts attempts to generate a random number, if attempts is reached, return null
 * @return random [Int] or null if the [IntRange] is empty,
 */
fun IntRange.randomExcludingOrNull(attempts: Int, vararg exclusion: Int): Int? {
    var ran: Int? = null
    var n = attempts

    while (ran == null || ran in exclusion) {
        ran = this.random(Random)
        n--
        if (n <= 0) return null
    }

    return ran
}
