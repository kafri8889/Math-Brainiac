package com.anafthdev.mathbrainiac.foundation.uicomponent

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Preview(showBackground = true)
@Composable
private fun MbButton3DPreview() {
    MathBrainiacTheme {
        Box(
            modifier = Modifier
                .size(300.dp)
        ) {
            MbButton3D(
                onClick = {},
                modifier = Modifier
                    .padding(16.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    Text(text = "3D Button")
                }
            }
        }
    }
}

/**
 * 3D Button
 *
 * @param shadowOffset offset for shadow
 */
@Composable
fun MbButton3D(
    modifier: Modifier = Modifier,
    frontModifier: Modifier = Modifier,
    containerColor: Color = MbTheme.colorScheme.primary,
    shadowColor: Color = MbTheme.colorScheme.primary2,
    shape: Shape = CardDefaults.shape,
    shadowOffset: Dp = 4.dp,
    animationSpec: AnimationSpec<Float> = spring(stiffness = Spring.StiffnessHigh),
    onClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedOffset = remember {
        Animatable(
            initialValue = 0f
        )
    }

    val front: @Composable () -> Unit = {
        Card(
            shape = shape,
            interactionSource = interactionSource,
            content = content,
            modifier = frontModifier,
            colors = CardDefaults.cardColors(
                containerColor = containerColor
            ),
            onClick = {
                coroutineScope.launch {
                    animatedOffset.stop()
                    animatedOffset.snapTo(0f)
                    delay(10)
                    animatedOffset.animateTo(
                        targetValue = with(density) { shadowOffset.toPx() },
                        animationSpec = animationSpec
                    )
                    delay(10)
                    animatedOffset.animateTo(
                        targetValue = 0f,
                        animationSpec = animationSpec
                    )
                }

                onClick()
            }
        )
    }

    val back: @Composable (DpSize) -> Unit = { size ->
        Box(
            modifier = Modifier
                .size(
                    width = size.width,
                    height = size.height
                )
                .background(
                    color = shadowColor,
                    shape = shape
                )
        )
    }

    LaunchedEffect(isPressed) {
        if (isPressed) animatedOffset.animateTo(
            targetValue = with(density) { shadowOffset.toPx() },
            animationSpec = animationSpec
        ) else animatedOffset.animateTo(
            targetValue = 0f,
            animationSpec = animationSpec
        )
    }

    SubcomposeLayout(modifier.fillMaxSize()) { constraints ->

        // Measure front layer first to get size for back layer
        val measuredFrontContent: Placeable = subcompose(MbButton3DLayer.Front, front)[0]
            .measure(constraints)

        val measuredBackContent: Placeable = subcompose(MbButton3DLayer.Back) {
            back(DpSize(measuredFrontContent.width.toDp(), measuredFrontContent.height.toDp()))
        }[0].measure(
            Constraints(
                maxWidth = measuredFrontContent.width,
                maxHeight = measuredFrontContent.height
            )
        )

        layout(
            width = constraints.maxWidth,
            height = measuredFrontContent.height + shadowOffset.roundToPx()
        ) {
            measuredBackContent.place(
                x = 0,
                y = shadowOffset.roundToPx()
            )

            measuredFrontContent.place(
                x = 0,
                y = animatedOffset.value.toInt()
            )
        }
    }
}

private enum class MbButton3DLayer {
    Front,
    Back
}
