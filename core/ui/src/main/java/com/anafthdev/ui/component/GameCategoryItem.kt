package com.anafthdev.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.anafthdev.common.GameCategory
import com.anafthdev.common.extension.asSp
import com.anafthdev.ui.mb_component.MbButton3D
import com.anafthdev.ui.theme.MathBrainiacTheme
import com.anafthdev.ui.theme.MbTheme
import com.anafthdev.common.R as CommonR
import com.anafthdev.ui.R as UiR

private class GameCategoryPreviewParameterProvider : PreviewParameterProvider<GameCategory> {
    override val values: Sequence<GameCategory>
        get() = GameCategory.entries.asSequence()
}

@Preview(showSystemUi = false, device = "spec:width=360dp,height=158dp,dpi=440,orientation=landscape")
@Composable
private fun GameCategoryItemPreview(
    @PreviewParameter(GameCategoryPreviewParameterProvider::class) category: GameCategory
) {
    MathBrainiacTheme {
        GameCategoryItem(
            category = category,
            onClick = {},
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}

@Composable
fun GameCategoryItem(
    category: GameCategory,
    modifier: Modifier = Modifier,
    titleMinLine: Int = 2,
    shortDescMinLine: Int = 3,
    onClick: () -> Unit
) {
    
    MbButton3D(
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            when (category) {
                GameCategory.BalancedEquations -> TextGameCategoryIcon(text = "2 + x = 8 - x")
                GameCategory.SequencePatterns -> TextGameCategoryIcon(text = "2, 4, 8, 6, x")
                GameCategory.TrueOrFalse -> Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = CommonR.drawable.ic_close_circle),
                        contentDescription = null,
                        tint = MbTheme.colorScheme.textDark,
                        modifier = Modifier
                            .size(32.dp)
                    )

                    Icon(
                        painter = painterResource(id = CommonR.drawable.ic_check_circle),
                        contentDescription = null,
                        tint = MbTheme.colorScheme.textDark,
                        modifier = Modifier
                            .size(32.dp)
                    )
                }
                else -> Icon(
                    painter = painterResource(
                        id = when (category) {
                            GameCategory.FractionSimplification -> UiR.drawable.ic_frac_simple
                            GameCategory.RapidCalculations -> UiR.drawable.ic_flash_circle
                            GameCategory.Trigonometry -> UiR.drawable.ic_trigonometry
                            GameCategory.Random -> UiR.drawable.ic_shuffle
                            else -> throw UnsupportedOperationException("The ${category.name} category has no icon, create your own icon with composable!")
                        }
                    ),
                    contentDescription = null,
                    tint = MbTheme.colorScheme.textDark,
                    modifier = Modifier
                        .size(32.dp)
                )
            }

            Text(
                text = stringResource(id = category.localizedName),
                minLines = titleMinLine,
                style = MaterialTheme.typography.titleSmall,
                color = MbTheme.colorScheme.textDark,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = stringResource(id = category.shortDescription),
                minLines = shortDescMinLine,
                color = MbTheme.colorScheme.textDark,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Normal,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TextGameCategoryIcon(
    text: String
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(32.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MbTheme.colorScheme.textDark,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = MaterialTheme.typography.titleSmall.fontSize.asSp(true)
        )
    }
}
