package com.anafthdev.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.dataStoreFile
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

private const val TEST_DATASTORE_NAME: String = "test_datastore"

@RunWith(AndroidJUnit4::class)
class UserPreferenceDatastoreTest {

    private val testContext: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val testCoroutineDispatcher: TestDispatcher = StandardTestDispatcher()
    private val testDatastore: DataStore<ProtoUserPreference> = DataStoreFactory.create(
        serializer = UserPreferenceSerializer,
        produceFile = { testContext.dataStoreFile(TEST_DATASTORE_NAME) },
        corruptionHandler = null,
        scope = CoroutineScope(SupervisorJob() + testCoroutineDispatcher)
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        Dispatchers.setMain(testCoroutineDispatcher)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun cleanUp() {
        Dispatchers.resetMain()
        testCoroutineDispatcher.cancel()
    }

    @Test
    fun testInitialUserPreference() = runTest {
        val pref = testDatastore.data.firstOrNull()

        assert(pref == UserPreferenceSerializer.defaultValue) {
            "Initial user preference should be default value: expected ${UserPreferenceSerializer.defaultValue}, actual $pref"
        }
    }

    @Test
    fun testWriteUserPreference() = runTest {
        val expected = ProtoUserPreference(
            xp = 102_000,
            coins = 1_200
        )

        testDatastore.updateData { expected }

        val pref = testDatastore.data.firstOrNull()

        assert(pref == expected) {
            "User preference should be updated: expected $expected, actual $pref"
        }
    }

}