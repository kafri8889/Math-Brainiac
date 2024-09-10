package com.anafthdev.mathbrainiac.foundation.uicomponent

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.dp
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme

@Composable
fun MathView(
    formula: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MbTheme.colorScheme.primaryContainer,
    displayMode: Boolean = false
) {
    val mathState = rememberMbMathState(
        initialFormula = formula,
        initialDisplayMode = displayMode
    )

    LaunchedEffect(formula) {
        mathState.updateFormula(formula)
    }

    Box(
        modifier = Modifier
            .padding(8.dp)
    ) {
        MbMathView(
            state = mathState,
            containerColor = containerColor,
            modifier = modifier
        )
    }
}

@Composable
fun SubcomposeMathView(
    formula: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MbTheme.colorScheme.primaryContainer,
    displayMode: Boolean = false
) {
    val mathState = rememberMbMathState(
        initialFormula = formula,
        initialDisplayMode = displayMode
    )

    LaunchedEffect(formula) {
        mathState.updateFormula(formula)
    }

    SubcomposeLayout { constraints ->
        val placeables = subcompose("mathView") {
            MbMathView(
                modifier = modifier,
                containerColor = containerColor,
                state = mathState
            )
        }.map { it.measure(constraints) }

        layout(constraints.maxWidth, constraints.maxHeight) {
            placeables.forEach {
                it.place(0, 0)
            }
        }
    }
}
