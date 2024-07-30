package com.anafthdev.mathbrainiac.foundation.uicomponent

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme

@Composable
fun MathView(
    formula: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MbTheme.colorScheme.primaryContainer
) {
    val mathState = rememberMbMathState(
        initialFormula = formula
    )

    LaunchedEffect(formula) {
        mathState.updateFormula(formula)
    }

    MbMathView(
        state = mathState,
        containerColor = containerColor,
        modifier = modifier
    )
}
