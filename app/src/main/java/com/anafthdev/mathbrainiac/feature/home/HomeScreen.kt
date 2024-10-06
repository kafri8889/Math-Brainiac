package com.anafthdev.mathbrainiac.feature.home

import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.mathbrainiac.R
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.extension.fadeMarquee
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.uicomponent.GameCategoryItem
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbTopAppBar
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbTopAppBarAction
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview(showBackground = true, device = "id:pixel_5")
@Composable
private fun HomeScreenPreview() {
    val config = LocalConfiguration.current
    val state by remember { mutableStateOf(HomeState()) }

    MathBrainiacTheme {
        HomeScreenContent(
            state = state,
            windowSizeClass = WindowSizeClass.calculateFromSize(
                DpSize(config.screenWidthDp.dp, config.screenHeightDp.dp)
            ),
            onCategoryClicked = {},
            onShopClick = {},
            modifier = Modifier
                .fillMaxSize()
        )
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier,
    onCategoryClicked: (GameCategory) -> Unit,
    onShopClick: () -> Unit
) {

    val state by viewModel.state.collectAsStateWithLifecycle()
    val windowSizeClass = calculateWindowSizeClass(LocalContext.current as Activity)

    var hasNavigate by remember { mutableStateOf(false) }

    HomeScreenContent(
        state = state,
        windowSizeClass = windowSizeClass,
        onShopClick = {
            if (!hasNavigate) {
                hasNavigate = true
                onShopClick()
            }
        },
        onCategoryClicked = { category ->
            if (!hasNavigate) {
                hasNavigate = true
                onCategoryClicked(category)
            }
        },
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize()
    )

}

@SuppressLint("UnusedContentLambdaTargetStateParameter")
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun HomeScreenContent(
    state: HomeState,
    windowSizeClass: WindowSizeClass,
    modifier: Modifier = Modifier,
    onCategoryClicked: (GameCategory) -> Unit,
    onShopClick: () -> Unit
) {
    Column(modifier) {
        MbTopAppBar(
            title = {
                Text(
                    text = state.userCredential.username,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fadeMarquee(edgeWidth = 0.dp)
                )
            },
            navigationIcon = {
                GlideImage(
                    model = state.userCredential.profileUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                )
            },
            actions = {
                Spacer(modifier = Modifier.width(8.dp))

                MbTopAppBarAction(
                    text = state.userPreference.coins.toString(),
                    icon = R.drawable.mb_coin,
                    onClick = onShopClick
                )

                Spacer(modifier = Modifier.width(8.dp))

                MbTopAppBarAction(
                    text = stringResource(R.string.n_xp, state.userPreference.xp),
                    icon = if (state.isXpDoublerActive) R.drawable.ic_xp_doubler else R.drawable.xp,
                    onClick = onShopClick
                )

                Spacer(modifier = Modifier.width(8.dp))
            }
        )

        LazyVerticalStaggeredGrid(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalItemSpacing = 8.dp,
            columns = StaggeredGridCells.Fixed(if (windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded) 3 else 2),
            contentPadding = PaddingValues(8.dp),
            modifier = modifier
        ) {
            items(GameCategory.entries, key = { it.hashCode() }) { category ->
                Box(Modifier.fillMaxSize()) {
                    GameCategoryItem(
                        category = category,
                        onClick = {
                            onCategoryClicked(category)
                        }
                    )
                }
            }
        }
    }
}
