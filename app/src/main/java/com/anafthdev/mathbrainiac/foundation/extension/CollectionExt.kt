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
