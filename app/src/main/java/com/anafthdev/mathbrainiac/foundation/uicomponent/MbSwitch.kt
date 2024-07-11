package com.anafthdev.mathbrainiac.foundation.uicomponent

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import kotlinx.coroutines.launch

private class BooleanPreviewParameterProvider: PreviewParameterProvider<Boolean> {
	override val values: Sequence<Boolean>
		get() = sequenceOf(true, false)
}

@Preview
@Composable
private fun MbSwitchPreview(@PreviewParameter(BooleanPreviewParameterProvider::class) checked: Boolean) {
	MathBrainiacTheme {
		MbSwitch(
			checked = checked,
			onCheckedChange = {}
		)
	}
}

@Preview
@Composable
private fun MbSwitchPreview() {

	var checked by remember { mutableStateOf(false) }
	MathBrainiacTheme {
		MbSwitch(
			checked = checked,
			onCheckedChange = { checked = it }
		)
	}
}

@Composable
fun MbSwitch(
	checked: Boolean,
	onCheckedChange: (Boolean) -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	interactionSource: MutableInteractionSource? = null
) {

	@Suppress("NAME_SHADOWING")
	val interactionSource = interactionSource ?: remember { MutableInteractionSource() }

	val trackShape = RoundedCornerShape(20)
	val thumbShape = RoundedCornerShape(20)

	Box(
		modifier
			.minimumInteractiveComponentSize()
			.toggleable(
				value = checked,
				onValueChange = onCheckedChange,
				enabled = enabled,
				role = Role.Switch,
				interactionSource = interactionSource,
				indication = null
			)
			.background(if (checked) MbTheme.colorScheme.primary else MbTheme.colorScheme.secondaryContainer, trackShape)
			.wrapContentSize(Alignment.Center)
			.requiredSize(
				SwitchWidth,
				SwitchHeight
			)
	) {
		Box(
			modifier = Modifier
				.align(Alignment.CenterStart)
				.then(ThumbElement(interactionSource, checked))
				.indication(
					interactionSource = interactionSource,
					indication = ripple(
						bounded = false,
						radius = StateLayerSize / 2,
						color = Color.Unspecified
					)
				)
				.background(MbTheme.colorScheme.textLight, thumbShape)
		)
	}
}

private data class ThumbElement(
	val interactionSource: InteractionSource,
	val checked: Boolean,
) : ModifierNodeElement<ThumbNode>() {
	override fun create() = ThumbNode(interactionSource, checked)

	override fun update(node: ThumbNode) {
		node.interactionSource = interactionSource
		if (node.checked != checked) {
			node.invalidateMeasurement()
		}
		node.checked = checked
		node.update()
	}

	override fun InspectorInfo.inspectableProperties() {
		name = "switchThumb"
		properties["interactionSource"] = interactionSource
		properties["checked"] = checked
	}
}

private class ThumbNode(
	var interactionSource: InteractionSource,
	var checked: Boolean,
) : Modifier.Node(), LayoutModifierNode {

	override val shouldAutoInvalidate: Boolean
		get() = false

	private var isPressed = false
	private var offsetAnim: Animatable<Float, AnimationVector1D>? = null
	private var sizeAnim: Animatable<Float, AnimationVector1D>? = null
	private var initialOffset: Float = Float.NaN
	private var initialSize: Float = Float.NaN

	override fun onAttach() {
		coroutineScope.launch {
			var pressCount = 0
			interactionSource.interactions.collect { interaction ->
				when (interaction) {
					is PressInteraction.Press -> pressCount++
					is PressInteraction.Release -> pressCount--
					is PressInteraction.Cancel -> pressCount--
				}
				val pressed = pressCount > 0
				if (isPressed != pressed) {
					isPressed = pressed
					invalidateMeasurement()
				}
			}
		}
	}

	override fun MeasureScope.measure(
		measurable: Measurable,
		constraints: Constraints
	): MeasureResult {
		val hasContent =
			measurable.maxIntrinsicHeight(constraints.maxWidth) != 0 &&
					measurable.maxIntrinsicWidth(constraints.maxHeight) != 0
		val size =
			when {
				isPressed -> ThumbDiameter
				hasContent || checked -> ThumbDiameter
				else -> UncheckedThumbDiameter
			}.toPx()

		val actualSize = (sizeAnim?.value ?: size).toInt()
		val placeable = measurable.measure(Constraints.fixed(actualSize, actualSize))
		val thumbPaddingStart = (SwitchHeight - size.toDp()) / 2f
		val minBound = thumbPaddingStart.toPx()
		val thumbPathLength = (SwitchWidth - ThumbDiameter) - ThumbPadding
		val maxBound = thumbPathLength.toPx()
		val offset =
			when {
				isPressed && checked -> maxBound - TrackOutlineWidth.toPx()
				isPressed && !checked -> TrackOutlineWidth.toPx()
				checked -> maxBound
				else -> minBound
			}

		if (sizeAnim?.targetValue != size) {
			coroutineScope.launch {
				sizeAnim?.animateTo(size, if (isPressed) SnapSpec else AnimationSpec)
			}
		}

		if (offsetAnim?.targetValue != offset) {
			coroutineScope.launch {
				offsetAnim?.animateTo(offset, if (isPressed) SnapSpec else AnimationSpec)
			}
		}

		if (initialSize.isNaN() && initialOffset.isNaN()) {
			initialSize = size
			initialOffset = offset
		}

		return layout(actualSize, actualSize) {
			placeable.placeRelative(offsetAnim?.value?.toInt() ?: offset.toInt(), 0)
		}
	}

	fun update() {
		if (sizeAnim == null && !initialSize.isNaN()) {
			sizeAnim = Animatable(initialSize)
		}

		if (offsetAnim == null && !initialOffset.isNaN()) offsetAnim = Animatable(initialOffset)
	}
}

/* @VisibleForTesting */
internal val ThumbDiameter = 22.dp
internal val UncheckedThumbDiameter = ThumbDiameter
internal val TrackOutlineWidth = 2.dp
internal val StateLayerSize = 40.dp

private val SwitchWidth = 56.dp
private val SwitchHeight = 32.dp
private val ThumbPadding = (SwitchHeight - ThumbDiameter) / 2
private val SnapSpec = SnapSpec<Float>()
private val AnimationSpec = TweenSpec<Float>(durationMillis = 100)
