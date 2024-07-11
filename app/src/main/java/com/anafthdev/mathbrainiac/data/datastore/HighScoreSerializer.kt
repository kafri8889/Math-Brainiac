package com.anafthdev.mathbrainiac.data.datastore

import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import java.io.InputStream
import java.io.OutputStream

object HighScoreSerializer: Serializer<ProtoHighScore> {

	val corruptionHandler = ReplaceFileCorruptionHandler { defaultValue }

	override val defaultValue: ProtoHighScore
		get() = ProtoHighScore()

	override suspend fun readFrom(input: InputStream): ProtoHighScore {
		return ProtoHighScore.ADAPTER.decode(input)
	}

	override suspend fun writeTo(t: ProtoHighScore, output: OutputStream) {
		ProtoHighScore.ADAPTER.encode(output, t)
	}
}
