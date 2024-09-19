package com.anafthdev.mathbrainiac.foundation.extension

import kotlin.random.Random

/**
 * Random the [IntRange]
 *
 * @param exclusion exclusion index
 */
fun IntRange.randomExcluding(vararg exclusion: Int): Int {
    val removedRange = toMutableList()

    for (i in exclusion) removedRange.remove(i)

    var ran: Int? = null

    while (ran == null || ran in exclusion) {
        ran = removedRange.random(Random)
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
    val removedRange = toMutableList()

    for (i in exclusion) removedRange.remove(i)

    if (removedRange.isEmpty()) return null

    var ran: Int? = null
    var n = attempts

    while (ran == null || ran in exclusion) {
        ran = removedRange.random(Random)
        n--
        if (n <= 0) return null
    }

    return ran
}

/**
 * Random the [Collection]
 *
 * @param exclusion exclusion index
 */
fun <T> Collection<T>.randomExcluding(vararg exclusion: T): T {
    val removedRange = toMutableList()

    for (t in exclusion) removedRange.remove(t)

    var ran: T? = null

    while (ran == null || ran in exclusion) {
        ran = removedRange.random(Random)
    }

    return ran
}

/**
 * Random the [Collection]
 *
 * @param exclusion exclusion index
 * @param attempts attempts to generate a random number, if attempts is reached, return null
 * @return random [T] or null if the [Collection] is empty,
 */
fun <T> Collection<T>.randomExcludingOrNull(attempts: Int, vararg exclusion: T): T? {
    if (isEmpty()) return null

    val removedRange = toMutableList()

    for (t in exclusion) removedRange.remove(t)

    if (removedRange.isEmpty()) return null

    var ran: T? = null
    var n = attempts

    while (ran == null || ran in exclusion) {
        ran = removedRange.random(Random)
        n--
        if (n <= 0) return null
    }

    return ran
}
