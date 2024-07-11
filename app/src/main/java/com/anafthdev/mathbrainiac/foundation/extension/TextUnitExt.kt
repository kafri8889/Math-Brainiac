package com.anafthdev.mathbrainiac.foundation.extension

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

@Composable
fun TextUnit.asSp(preventFontScaling: Boolean = false): TextUnit {
	return with(LocalDensity.current) {
		if (preventFontScaling) value.dp.toSp()
		else value.toSp()
	}
}

@Composable
fun Int.asSp(preventFontScaling: Boolean = false): TextUnit {
	return with(LocalDensity.current) {
		if (preventFontScaling) dp.toSp()
		else toSp()
	}
}
