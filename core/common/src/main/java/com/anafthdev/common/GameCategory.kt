package com.anafthdev.common

enum class GameCategory {
    FractionSimplification,
    BalancedEquations,
    SequencePatterns,
    RapidCalculations,
    Trigonometry,
    Random;

    val icon: Int
        get() = when (this) {
            FractionSimplification -> R.drawable.ic_frac_simple
            BalancedEquations -> R.drawable.ic_balanced_equations
            SequencePatterns -> R.drawable.ic_sequence_patterns
            RapidCalculations -> R.drawable.ic_flash_circle
            Trigonometry -> R.drawable.ic_trigonometry
            Random -> R.drawable.ic_shuffle
        }

    val localizedName: Int
        get() = when (this) {
            FractionSimplification -> R.string.fraction_simplification
            BalancedEquations -> R.string.balanced_equations
            SequencePatterns -> R.string.sequence_patterns
            RapidCalculations -> R.string.rapid_calculations
            Trigonometry -> R.string.trigonometry
            Random -> R.string.random
        }

    val shortDescription: Int
        get() = when (this) {
            FractionSimplification -> R.string.short_desc_fraction_simplification
            BalancedEquations -> R.string.short_desc_balanced_equations
            SequencePatterns -> R.string.short_desc_sequence_patterns
            RapidCalculations -> R.string.short_desc_rapid_calculations
            Trigonometry -> R.string.short_desc_trigonometry
            Random -> R.string.short_desc_random
        }

    val longDescription: Int
        get() = when (this) {
            FractionSimplification -> R.string.long_desc_fraction_simplification
            BalancedEquations -> R.string.long_desc_balanced_equations
            SequencePatterns -> R.string.long_desc_sequence_patterns
            RapidCalculations -> R.string.long_desc_rapid_calculations
            Trigonometry -> R.string.long_desc_trigonometry
            Random -> R.string.long_desc_random
        }
}
