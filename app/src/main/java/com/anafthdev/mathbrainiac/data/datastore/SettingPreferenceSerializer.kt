package com.anafthdev.mathbrainiac.data.datastore

import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import java.io.InputStream
import java.io.OutputStream

object SettingPreferenceSerializer: Serializer<ProtoSettingPreference> {

	val corruptionHandler = ReplaceFileCorruptionHandler { defaultValue }

	override val defaultValue: ProtoSettingPreference
		get() = ProtoSettingPreference(
			vibrationEnabled = true
		)

	override suspend fun readFrom(input: InputStream): ProtoSettingPreference {
		return ProtoSettingPreference.ADAPTER.decode(input)
	}

	override suspend fun writeTo(t: ProtoSettingPreference, output: OutputStream) {
		ProtoSettingPreference.ADAPTER.encode(output, t)
	}
}
