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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Preview(showBackground = true)
@Composable
private fun MbButton3DPreview() {
    MathBrainiacTheme {
        Box(
            modifier = Modifier
//                .fillMaxWidth()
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

@Composable
fun MbButton3D(
    modifier: Modifier = Modifier,
    containerColor: Color = MbTheme.colorScheme.primary,
    contentColor: Color = MbTheme.colorScheme.onPrimary,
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

    LaunchedEffect(isPressed) {
        animatedOffset.stop()
        if (isPressed) animatedOffset.animateTo(
            targetValue = with(density) { shadowOffset.toPx() },
            animationSpec = animationSpec
        ) else animatedOffset.animateTo(
            targetValue = 0f,
            animationSpec = animationSpec
        )
    }

    Box(
        modifier = modifier
            .height(IntrinsicSize.Min)
    ) {
        Card(
            shape = shape,
            interactionSource = interactionSource,
            content = content,
            colors = CardDefaults.cardColors(
                containerColor = containerColor,
                contentColor = contentColor
            ),
            onClick = {
                coroutineScope.launch {
                    animatedOffset.stop()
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
                }.invokeOnCompletion {
                    onClick()
                }
            },
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = 0,
                        y = animatedOffset.value.roundToInt()
                    )
                }
                .zIndex(2f)
        )

        Box(
            modifier = Modifier
                .offset(y = shadowOffset)
                .fillMaxWidth()
                .fillMaxHeight()
                .background(
                    color = shadowColor,
                    shape = shape
                )
                .zIndex(1f)
        )
    }
}


private enum class MbButton3DLayer {
    Front,
    Back
}
