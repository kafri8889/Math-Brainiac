package com.anafthdev.mathbrainiac.feature.leaderboard

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

@Parcelize
@Immutable
data class LeaderboardState(
	val any: @RawValue List<Any> = emptyList()
): Parcelable
