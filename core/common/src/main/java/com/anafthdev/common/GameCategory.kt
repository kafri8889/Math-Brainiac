package com.anafthdev.common

import com.anafthdev.common.R as CommonR

enum class GameCategory {
    FractionSimplification,
    BalancedEquations,
    SequencePatterns,
    RapidCalculations,
    TrueOrFalse,
    Trigonometry,
    Random;

    val localizedName: Int
        get() = when (this) {
            FractionSimplification -> CommonR.string.fraction_simplification
            BalancedEquations -> CommonR.string.balanced_equations
            SequencePatterns -> CommonR.string.sequence_patterns
            RapidCalculations -> CommonR.string.rapid_calculations
            TrueOrFalse -> CommonR.string.true_or_false
            Trigonometry -> CommonR.string.trigonometry
            Random -> CommonR.string.random
        }

    val shortDescription: Int
        get() = when (this) {
            FractionSimplification -> CommonR.string.short_desc_fraction_simplification
            BalancedEquations -> CommonR.string.short_desc_balanced_equations
            SequencePatterns -> CommonR.string.short_desc_sequence_patterns
            RapidCalculations -> CommonR.string.short_desc_rapid_calculations
            TrueOrFalse -> CommonR.string.short_desc_true_or_false
            Trigonometry -> CommonR.string.short_desc_trigonometry
            Random -> CommonR.string.short_desc_random
        }

    val longDescription: Int
        get() = when (this) {
            FractionSimplification -> CommonR.string.long_desc_fraction_simplification
            BalancedEquations -> CommonR.string.long_desc_balanced_equations
            SequencePatterns -> CommonR.string.long_desc_sequence_patterns
            RapidCalculations -> CommonR.string.long_desc_rapid_calculations
            TrueOrFalse -> CommonR.string.long_desc_true_or_false
            Trigonometry -> CommonR.string.long_desc_trigonometry
            Random -> CommonR.string.long_desc_random
        }
}
