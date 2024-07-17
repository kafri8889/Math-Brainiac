package com.anafthdev.mathbrainiac.foundation.uicomponent

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier

@Composable
fun MathView(
    formula: String,
    modifier: Modifier = Modifier
) {
    val mathState = rememberMbMathState(
        initialFormula = formula
    )

    LaunchedEffect(formula) {
        mathState.updateFormula(formula)
    }

    MbMathView(
        state = mathState,
        modifier = modifier
    )
}
