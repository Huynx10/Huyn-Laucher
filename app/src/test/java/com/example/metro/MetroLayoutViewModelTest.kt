package com.example.metro

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31])
class MetroLayoutViewModelTest {
    private val scheduler = TestCoroutineScheduler()
    private val dispatcher = StandardTestDispatcher(scheduler)
    private lateinit var app: Application
    @Before fun setup() {
        Dispatchers.setMain(dispatcher)
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("metro_home_v1", Context.MODE_PRIVATE).edit().clear().commit()
    }
    @After fun teardown() { Dispatchers.resetMain() }
    @Test fun retainedOwnerFinishesSaveWhenUiOwnerIsRecreated() {
        val store = ViewModelStore()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST") override fun <T : ViewModel> create(modelClass: Class<T>): T = MetroLayoutViewModel(app, dispatcher) as T
        }
        val first = ViewModelProvider(store, factory)[MetroLayoutViewModel::class.java]
        scheduler.advanceUntilIdle()
        first.save(listOf(MetroEntry("app:work")))
        assertTrue(first.state.value.saving)
        val recreated = ViewModelProvider(store, factory)[MetroLayoutViewModel::class.java]
        assertSame(first, recreated)
        scheduler.advanceUntilIdle()
        assertFalse(recreated.state.value.saving)
        assertEquals(listOf(MetroEntry("app:work")), MetroLayoutStore(app).read())
        store.clear()
    }
    @Test fun invalidLayoutIsNotOverwrittenAndConcurrentSaveIsRejected() {
        val vm = MetroLayoutViewModel(app, dispatcher)
        scheduler.advanceUntilIdle()
        vm.save(listOf(MetroEntry("first")))
        var rejected = false
        vm.save(listOf(MetroEntry("second"))) { rejected = !it }
        scheduler.advanceUntilIdle()
        assertTrue(rejected)
        assertEquals(listOf(MetroEntry("first")), vm.state.value.entries)
    }
}
