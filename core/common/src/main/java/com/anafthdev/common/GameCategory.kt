package com.anafthdev.common

enum class GameCategory {
    FractionSimplification,
    BalancedEquations,
    SequencePatterns,
    RapidCalculations,
    TrueOrFalse,
    Trigonometry,
    Random;

    val icon: Int
        get() = when (this) {
            FractionSimplification -> R.drawable.ic_frac_simple
            RapidCalculations -> R.drawable.ic_flash_circle
            Trigonometry -> R.drawable.ic_trigonometry
            Random -> R.drawable.ic_shuffle
            else -> throw UnsupportedOperationException("The $name category has no icon, create your own icon with composable!")
        }

    val localizedName: Int
        get() = when (this) {
            FractionSimplification -> R.string.fraction_simplification
            BalancedEquations -> R.string.balanced_equations
            SequencePatterns -> R.string.sequence_patterns
            RapidCalculations -> R.string.rapid_calculations
            TrueOrFalse -> R.string.true_or_false
            Trigonometry -> R.string.trigonometry
            Random -> R.string.random
        }

    val shortDescription: Int
        get() = when (this) {
            FractionSimplification -> R.string.short_desc_fraction_simplification
            BalancedEquations -> R.string.short_desc_balanced_equations
            SequencePatterns -> R.string.short_desc_sequence_patterns
            RapidCalculations -> R.string.short_desc_rapid_calculations
            TrueOrFalse -> R.string.short_desc_true_or_false
            Trigonometry -> R.string.short_desc_trigonometry
            Random -> R.string.short_desc_random
        }

    val longDescription: Int
        get() = when (this) {
            FractionSimplification -> R.string.long_desc_fraction_simplification
            BalancedEquations -> R.string.long_desc_balanced_equations
            SequencePatterns -> R.string.long_desc_sequence_patterns
            RapidCalculations -> R.string.long_desc_rapid_calculations
            TrueOrFalse -> R.string.long_desc_true_or_false
            Trigonometry -> R.string.long_desc_trigonometry
            Random -> R.string.long_desc_random
        }
}
