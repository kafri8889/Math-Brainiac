package com.anafthdev.mathbrainiac.foundation.uicomponent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import com.anafthdev.mathbrainiac.R
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.extension.asSp
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme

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
                .padding(16.dp)
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
        ) {
            when (category) {
                GameCategory.BalancedEquations -> TextGameCategoryIcon(text = "2 + x = 8 - x")
                GameCategory.SequencePatterns -> TextGameCategoryIcon(text = "2, 4, 8, 6, x")
                GameCategory.ModuloArithmetic -> TextGameCategoryIcon(text = "7 mod 3 = ?")
                GameCategory.TrueOrFalse -> Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_close_circle),
                        contentDescription = null,
                        tint = MbTheme.colorScheme.textDark,
                        modifier = Modifier
                            .size(32.dp)
                    )

                    Icon(
                        painter = painterResource(id = R.drawable.ic_check_circle),
                        contentDescription = null,
                        tint = MbTheme.colorScheme.textDark,
                        modifier = Modifier
                            .size(32.dp)
                    )
                }
                else -> Icon(
                    painter = painterResource(
                        id = when (category) {
                            GameCategory.FractionSimplification -> R.drawable.ic_frac_simple
                            GameCategory.RapidCalculations -> R.drawable.ic_flash_circle
                            GameCategory.Matrix -> R.drawable.ic_matrix
//                            GameCategory.Trigonometry -> R.drawable.ic_trigonometry
//                            GameCategory.Random -> R.drawable.ic_shuffle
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
                style = MaterialTheme.typography.titleSmall,
                color = MbTheme.colorScheme.textDark,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = stringResource(id = category.shortDescription),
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

@Composable
private fun LatexGameCategoryIcon(
    latex: String
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(32.dp)
    ) {
        MathView(
            formula = latex,
            modifier = Modifier
                .fillMaxSize()
        )
    }
}
