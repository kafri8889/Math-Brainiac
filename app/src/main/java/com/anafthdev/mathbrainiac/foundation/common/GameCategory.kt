package com.anafthdev.mathbrainiac.foundation.common

import com.anafthdev.mathbrainiac.R

enum class GameCategory {
    FractionSimplification,
    BalancedEquations,
    SequencePatterns,
    RapidCalculations,
    TrueOrFalse,
    ModuloArithmetic,
    Matrix;
//    Trigonometry,
//    Random;

    val localizedName: Int
        get() = when (this) {
            FractionSimplification -> R.string.fraction_simplification
            BalancedEquations -> R.string.balanced_equations
            SequencePatterns -> R.string.sequence_patterns
            RapidCalculations -> R.string.rapid_calculations
            TrueOrFalse -> R.string.true_or_false
            ModuloArithmetic -> R.string.modulo_arithmetic
            Matrix -> R.string.matrix
//            Trigonometry -> R.string.trigonometry
//            Random -> R.string.random
        }

    val shortDescription: Int
        get() = when (this) {
            FractionSimplification -> R.string.short_desc_fraction_simplification
            BalancedEquations -> R.string.short_desc_balanced_equations
            SequencePatterns -> R.string.short_desc_sequence_patterns
            RapidCalculations -> R.string.short_desc_rapid_calculations
            TrueOrFalse -> R.string.short_desc_true_or_false
            ModuloArithmetic -> R.string.short_desc_modulo_arithmetic
            Matrix -> R.string.short_desc_matrix
//            Trigonometry -> R.string.short_desc_trigonometry
//            Random -> R.string.short_desc_random
        }

    val longDescription: Int
        get() = when (this) {
            FractionSimplification -> R.string.long_desc_fraction_simplification
            BalancedEquations -> R.string.long_desc_balanced_equations
            SequencePatterns -> R.string.long_desc_sequence_patterns
            RapidCalculations -> R.string.long_desc_rapid_calculations
            TrueOrFalse -> R.string.long_desc_true_or_false
            ModuloArithmetic -> R.string.long_desc_modulo_arithmetic
            Matrix -> R.string.long_desc_matrix
//            Trigonometry -> R.string.long_desc_trigonometry
//            Random -> R.string.long_desc_random
        }
}
