package com.anafthdev.mathbrainiac.foundation.extension

import kotlin.random.Random

/**
 * Get a random boolean with a given chance in percent.
 */
fun Random.nextBoolean(chance: Int = 50): Boolean {
    return nextInt(1, 101) < chance.coerceIn(1..100)
}
