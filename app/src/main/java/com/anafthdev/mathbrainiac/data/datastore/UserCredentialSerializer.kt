package com.anafthdev.mathbrainiac.data.datastore

import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import java.io.InputStream
import java.io.OutputStream

object UserCredentialSerializer: Serializer<ProtoUserCredential> {

    val corruptionHandler = ReplaceFileCorruptionHandler { defaultValue }

    override val defaultValue: ProtoUserCredential
        get() = ProtoUserCredential()

    override suspend fun readFrom(input: InputStream): ProtoUserCredential {
        return ProtoUserCredential.ADAPTER.decode(input)
    }

    override suspend fun writeTo(t: ProtoUserCredential, output: OutputStream) {
        ProtoUserCredential.ADAPTER.encode(output, t)
    }

}
