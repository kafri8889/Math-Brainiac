package com.anafthdev.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.ui.component.MbTopAppBar
import com.anafthdev.ui.theme.MathBrainiacTheme
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    val state by remember { mutableStateOf(HomeState()) }

    MathBrainiacTheme {
        HomeScreenContent(
            state = state,
            modifier = Modifier
                .fillMaxSize()
        )
    }
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    HomeScreenContent(
        state = state,
        modifier = modifier
            .fillMaxSize()
    )

}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun HomeScreenContent(
    state: HomeState,
    modifier: Modifier = Modifier
) {

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
    ) {
        item {
            MbTopAppBar(
                title = {
                    Text(
                        text = state.userPreference.username,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    GlideImage(
                        model = state.userPreference.profileUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                },
                actions = {
                    HomeScreenTopAppBarAction(
                        text = state.userPreference.coins.toString(),
                        icon = R.drawable.mb_coin
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    HomeScreenTopAppBarAction(
                        text = stringResource(R.string.n_xp, state.userPreference.xp),
                        icon = R.drawable.xp
                    )

                    Spacer(modifier = Modifier.width(8.dp))
                }
            )
        }
    }
}

@Composable
private fun HomeScreenTopAppBarAction(
    text: String,
    icon: Int,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Image(
            painter = painterResource(id = icon),
            contentDescription = null
        )

        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1
        )
    }
}
