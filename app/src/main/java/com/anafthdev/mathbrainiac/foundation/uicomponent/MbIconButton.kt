package com.anafthdev.mathbrainiac.foundation.uicomponent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme

@Composable
fun MbIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = IconButtonDefaults.filledShape,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable () -> Unit
) {

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = MbTheme.colorScheme.primary,
        contentColor = MbTheme.colorScheme.onPrimary,
        interactionSource = interactionSource,
        border = BorderStroke(
            width = 1.dp,
            color = MbTheme.colorScheme.secondary
        ),
        modifier = modifier
            .semantics { role = Role.Button }
    ) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
