package com.anafthdev.mathbrainiac.feature.shop

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.mathbrainiac.R
import com.anafthdev.mathbrainiac.data.PowerUp
import com.anafthdev.mathbrainiac.data.PowerUpPack
import com.anafthdev.mathbrainiac.foundation.extension.toast
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbButton3D
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbIconButton
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbTopAppBar
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbTopAppBarAction
import kotlinx.coroutines.launch
import kotlin.time.Duration

@Preview(showSystemUi = true)
@Composable
private fun ShopScreenContentPreview() {
    MathBrainiacTheme {
        ShopScreenContent(
            state = ShopState(2000),
            onNavigationIconClicked = {},
            onPowerUpClicked = {},
            modifier = Modifier
                .fillMaxSize()
        )
    }
}

@Preview
@Composable
private fun AdFreeTimeCountdownIndicatorPreview() {
    MathBrainiacTheme {
        TimeCountdownIndicator(
            timeLeft = Duration.parse("4h 59m 59s"),
            fraction = { 0.7f }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    viewModel: ShopViewModel,
    onNavigationIconClicked: () -> Unit
) {

    val context = LocalContext.current

    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Prevent to pop twice if user double click the navigation button
    var hasPopped by remember { mutableStateOf(false) }
    var isBuyPowerUpSheetShowing by rememberSaveable { mutableStateOf(false) }
    var selectedPowerUp: PowerUp? by rememberSaveable { mutableStateOf(null) }

    if (isBuyPowerUpSheetShowing && selectedPowerUp != null) {
        val dismissSheet: () -> Unit = {
            scope
                .launch { bottomSheetState.hide() }
                .invokeOnCompletion {
                    if (!bottomSheetState.isVisible) {
                        isBuyPowerUpSheetShowing = false
                        selectedPowerUp = null
                    }
                }
        }

        ModalBottomSheet(
            sheetState = bottomSheetState,
            shape = RoundedCornerShape(0),
            dragHandle = null,
            onDismissRequest = {
                isBuyPowerUpSheetShowing = false
            }
        ) {
            if (selectedPowerUp == PowerUp.AdFreeTime) {
                BuyAdFreePowerUpSheet(
                    onDismissRequest = dismissSheet,
                    onBuyClicked = {
                        if (viewModel.canBuyPowerUp(selectedPowerUp!!, PowerUpPack.Single)) {
                            viewModel.buyPowerUp(PowerUp.AdFreeTime, PowerUpPack.Single)
                            context.toast(context.getString(R.string.purchase_successful))
                        } else context.toast(context.getString(R.string.not_enough_coins))
                        dismissSheet()
                    },
                    onWatchAdClicked = {
                        dismissSheet()
                    },
                    modifier = Modifier
                        .padding(16.dp)
                )
            } else {
                BuyPowerUpSheet(
                    powerUp = selectedPowerUp!!,
                    onDismissRequest = dismissSheet,
                    singlePowerUpPackDiscount = state.singlePowerUpPackDiscount,
                    mediumPowerUpPackDiscount = state.mediumPowerUpPackDiscount,
                    largePowerUpPackDiscount = state.largePowerUpPackDiscount,
                    owned = when (selectedPowerUp!!) {
                        PowerUp.AdFreeTime -> state.powerUpPreference.ownedAdFreeTime
                        PowerUp.XpDoubler -> state.powerUpPreference.ownedXpDoubler
                        PowerUp.ExtraLife -> state.powerUpPreference.ownedExtraLife
                        PowerUp.TimeFreeze -> state.powerUpPreference.ownedTimeFreeze
                    },
                    onBuyClicked = { powerUpPack ->
                        if (viewModel.canBuyPowerUp(selectedPowerUp!!, powerUpPack)) {
                            viewModel.buyPowerUp(selectedPowerUp!!, powerUpPack)
                            context.toast(context.getString(R.string.purchase_successful))
                        } else context.toast(context.getString(R.string.not_enough_coins))

                        dismissSheet()
                    },
                    onActivatePowerUpClicked = {
                        viewModel.activatePowerUp(selectedPowerUp!!)
                        dismissSheet()
                    },
                    modifier = Modifier
                        .padding(16.dp)
                )
            }
        }
    }

    ShopScreenContent(
        state = state,
        onPowerUpClicked = { powerUp ->
            selectedPowerUp = powerUp
            isBuyPowerUpSheetShowing = true
        },
        onNavigationIconClicked = {
            if (!hasPopped) {
                hasPopped = true
                onNavigationIconClicked()
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShopScreenContent(
    state: ShopState,
    modifier: Modifier = Modifier,
    onNavigationIconClicked: () -> Unit,
    onPowerUpClicked: (PowerUp) -> Unit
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
                        text = stringResource(R.string.shop),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    MbIconButton(onClick = onNavigationIconClicked) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                actions = {
                    MbTopAppBarAction(
                        text = state.coins.toString(),
                        icon = R.drawable.mb_coin
                    )

                    Spacer(modifier = Modifier.width(8.dp))
                }
            )
        }

        items(PowerUp.entries) { powerUp ->

            ShopItem(
                powerUp = powerUp,
                priceIndicators = {
                    when {
                        powerUp == PowerUp.AdFreeTime && state.powerUpPreference.isAdFree -> {
                            TimeCountdownIndicator(
                                timeLeft = state.adFreeTimeLeft,
                                fraction = {
                                    ShopViewModel.getFraction(
                                        startTime = state.powerUpPreference.adFreeFrom,
                                        currentTime = System.currentTimeMillis(),
                                        expireTime = state.powerUpPreference.adFreeUntil
                                    ).coerceIn(0f, 1f)
                                }
                            )
                        }
                        powerUp == PowerUp.XpDoubler && state.powerUpPreference.isXpDoublerActive -> {
                            TimeCountdownIndicator(
                                timeLeft = state.xpDoublerTimeLeft,
                                fraction = {
                                    ShopViewModel.getFraction(
                                        startTime = state.powerUpPreference.xpDoublerFrom,
                                        currentTime = System.currentTimeMillis(),
                                        expireTime = state.powerUpPreference.xpDoublerUntil
                                    ).coerceIn(0f, 1f)
                                }
                            )
                        }
                        else -> {
                            PriceIndicator(
                                icon = {
                                    Image(
                                        painter = painterResource(R.drawable.ic_mb_coin),
                                        contentDescription = null
                                    )
                                },
                                price = {
                                    Text(powerUp.defaultPrice.toString())
                                }
                            )

                            if (powerUp == PowerUp.AdFreeTime && state.powerUpPreference.ownedAdFreeTime <= 0) {
                                PriceIndicator(
                                    icon = {
                                        Image(
                                            painter = painterResource(R.drawable.ic_play_circle),
                                            contentDescription = null
                                        )
                                    },
                                    price = {
                                        Text(stringResource(R.string.watch_ad))
                                    }
                                )
                            }
                        }
                    }
                },
                onClick = {
                    if (
                        (powerUp == PowerUp.AdFreeTime && state.powerUpPreference.isAdFree) or
                        (powerUp == PowerUp.XpDoubler && state.powerUpPreference.isXpDoublerActive)
                    ) return@ShopItem

                    onPowerUpClicked(powerUp)
                },
                modifier = Modifier
                    .fillMaxWidth(0.92f)
            )
        }
    }
}

@Composable
private fun BuyAdFreePowerUpSheet(
    modifier: Modifier = Modifier,
    onBuyClicked: () -> Unit,
    onWatchAdClicked: () -> Unit,
    onDismissRequest: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
    ) {
        Image(
            painter = painterResource(R.drawable.ic_remove_ad),
            contentDescription = null,
            modifier = Modifier
                .size(96.dp)
                .align(Alignment.CenterHorizontally)
        )

        Text(
            text = stringResource(R.string.buy_power_up_ad_free_time_desc),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
        )

        MbButton3D(
            containerColor = PowerUp.AdFreeTime.secondaryColor,
            shadowColor = PowerUp.AdFreeTime.primaryColor,
            contentColor = PowerUp.AdFreeTime.onSecondaryColor,
            onClick = onBuyClicked
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.buy)
                )
            }
        }

        MbButton3D(
            onClick = onWatchAdClicked
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.watch_ad)
                )
            }
        }

        MbButton3D(
            containerColor = Color.Transparent,
            shadowColor = Color.Transparent,
            contentColor = PowerUp.AdFreeTime.primaryColor,
            onClick = onDismissRequest,
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    }
}

/**
 * @param owned The number of owned power up
 */
@Composable
private fun BuyPowerUpSheet(
    powerUp: PowerUp,
    owned: Int,
    singlePowerUpPackDiscount: Int,
    mediumPowerUpPackDiscount: Int,
    largePowerUpPackDiscount: Int,
    modifier: Modifier = Modifier,
    onBuyClicked: (PowerUpPack) -> Unit,
    onActivatePowerUpClicked: () -> Unit,
    onDismissRequest: () -> Unit
) {

    var selectedPack by remember { mutableStateOf(PowerUpPack.Single) }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.End)
        ) {
            Image(
                painter = painterResource(powerUp.iconResId),
                contentDescription = null,
                modifier = Modifier
                    .size(32.dp)
            )

            Text(
                text = owned.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = powerUp.primaryColor
            )
        }

        Text(
            text = stringResource(R.string.how_many_would_you_like),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
        ) {
            for (pack in PowerUpPack.entries) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .composed {
                            val offset by animateDpAsState(
                                targetValue = if (selectedPack == pack) 8.dp else 0.dp,
                                animationSpec = tween(512),
                                label = "pack_offset"
                            )

                            offset {
                                IntOffset(x = 0, y = -offset.roundToPx())
                            }
                        }
                        .widthIn(max = 128.dp)
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            width = 2.dp,
                            color = if (selectedPack == pack) powerUp.primaryColor else MbTheme.colorScheme.secondary,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            selectedPack = pack
                        }
                        .padding(8.dp)
                ) {
                    Image(
                        painter = painterResource(
                            id = when (pack) {
                                PowerUpPack.Single -> powerUp.iconResId
                                PowerUpPack.Medium -> powerUp.mediumIconResId
                                PowerUpPack.Large -> powerUp.largeIconResId
                            }
                        ),
                        contentDescription = null,
                        modifier = Modifier
                            .size(56.dp)
                    )

                    Spacer(Modifier.height(1.dp))

                    Text(
                        text = stringResource(pack.packTextResId),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_mb_coin),
                            contentDescription = null
                        )

                        Text(
                            text = pack.calculatePrice(
                                price = powerUp.defaultPrice,
                                discount = when (pack) {
                                    PowerUpPack.Single -> singlePowerUpPackDiscount
                                    PowerUpPack.Medium -> mediumPowerUpPackDiscount
                                    PowerUpPack.Large -> largePowerUpPackDiscount
                                }
                            ).toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

            }
        }

        MbButton3D(
            containerColor = powerUp.secondaryColor,
            shadowColor = powerUp.primaryColor,
            contentColor = powerUp.onSecondaryColor,
            onClick = {
                onBuyClicked(selectedPack)
            }
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.buy)
                )
            }
        }

        if (powerUp == PowerUp.XpDoubler && owned > 0) {
            MbButton3D(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                shadowColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                onClick = onActivatePowerUpClicked
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.activate)
                    )
                }
            }
        }

        MbButton3D(
            containerColor = Color.Transparent,
            shadowColor = Color.Transparent,
            contentColor = powerUp.primaryColor,
            onClick = onDismissRequest,
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShopItem(
    powerUp: PowerUp,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    priceIndicators: @Composable FlowRowScope.() -> Unit = {
        PriceIndicator(
            icon = {
                Image(
                    painter = painterResource(powerUp.iconResId),
                    contentDescription = null
                )
            },
            price = {
                Text(powerUp.defaultPrice.toString())
            }
        )
    },
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MbTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
        ) {
            Image(
                painter = painterResource(powerUp.iconResId),
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .padding(start = 8.dp)
                    .weight(1f)
            ) {
                Text(
                    text = stringResource(powerUp.titleResId),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = stringResource(powerUp.descriptionResId),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Normal,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                FlowRow(
                    verticalArrangement = Arrangement.Center,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    priceIndicators()
                }
            }
        }
    }
}

/**
 * @param timeLeft The time left to countdown
 * @param fraction The fraction of the time left
 */
@Composable
fun TimeCountdownIndicator(
    timeLeft: Duration,
    fraction: () -> Float,
    modifier: Modifier = Modifier
) {
    val primary2 = MbTheme.colorScheme.primary2

    val frac by rememberUpdatedState(fraction)
    val animatedFrac by animateFloatAsState(
        animationSpec = tween(256),
        targetValue = frac(),
        label = "animated_fraction"
    )

    PriceIndicator(
        modifier = modifier,
        icon = {
            Canvas(
                modifier = Modifier
                    .size(24.dp)
            ) {
                drawArc(
                    color = primary2,
                    startAngle = 270f,
                    sweepAngle = -360 * (1f - animatedFrac),
                    useCenter = true,
                    style = Fill
                )
            }
        },
        price = {
            Text(
                timeLeft.toComponents { hours, minutes, seconds, _ ->
                    "${if (hours < 10) "0$hours" else hours}:" +
                    "${if (minutes < 10) "0$minutes" else minutes}:" +
                    "${if (seconds < 10) "0$seconds" else seconds}"
                }
            )
        }
    )
}

@Composable
private fun PriceIndicator(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    price: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        icon()

        ProvideTextStyle(
            content = price,
            value = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Bold
            )
        )
    }
}
