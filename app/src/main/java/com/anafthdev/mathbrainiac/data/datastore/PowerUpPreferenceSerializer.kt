package com.anafthdev.mathbrainiac.data.datastore

import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import java.io.InputStream
import java.io.OutputStream

object PowerUpPreferenceSerializer: Serializer<ProtoPowerUpPreference> {

    val corruptionHandler = ReplaceFileCorruptionHandler { defaultValue }

    override val defaultValue: ProtoPowerUpPreference
        get() = ProtoPowerUpPreference()

    override suspend fun readFrom(input: InputStream): ProtoPowerUpPreference {
        return ProtoPowerUpPreference.ADAPTER.decode(input)
    }

    override suspend fun writeTo(t: ProtoPowerUpPreference, output: OutputStream) {
        ProtoPowerUpPreference.ADAPTER.encode(output, t)
    }
}
