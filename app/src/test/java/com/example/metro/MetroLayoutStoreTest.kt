package com.example.metro

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31])
class MetroLayoutStoreTest {
    private lateinit var context: Context
    @Before fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("metro_home_v1", Context.MODE_PRIVATE).edit().clear().commit()
    }
    @Test fun reopenPreservesOrderSizesAndProfiles() {
        val entries = listOf(MetroEntry("component:work", MetroSize.WIDE), MetroEntry("component:personal", MetroSize.SMALL))
        assertTrue(MetroLayoutStore(context).write(entries))
        assertEquals(entries, MetroLayoutStore(context).read())
    }
    @Test fun explicitlyEmptyDoesNotBecomeFirstRun() {
        val store = MetroLayoutStore(context)
        assertNull(store.read())
        assertFalse(store.hasStoredLayout())
        assertTrue(store.write(emptyList()))
        assertTrue(store.hasStoredLayout())
        assertEquals(emptyList<MetroEntry>(), MetroLayoutStore(context).read())
    }
    @Test fun widgetBindingAndProviderSurviveReopen() {
        val widget = MetroEntry("widget:42", MetroSize.WIDE, 42, "test.clock/.Provider", "Clock", 180, 300)
        assertTrue(MetroLayoutStore(context).write(listOf(widget)))
        assertEquals(listOf(widget), MetroLayoutStore(context).read())
    }
    @Test fun wrongPreferenceTypeDoesNotCrashOrEraseData() {
        val prefs = context.getSharedPreferences("metro_home_v1", Context.MODE_PRIVATE)
        prefs.edit().putInt("tiles", 42).commit()
        assertNull(MetroLayoutStore(context).read())
        assertTrue(MetroLayoutStore(context).hasStoredLayout())
        assertEquals(42, prefs.getInt("tiles", -1))
    }
    @Test fun gapPersistsAcrossStoreRecreation() {
        assertTrue(MetroLayoutStore(context).writeGap(8))
        assertEquals(8, MetroLayoutStore(context).readGap())
    }
    @Test fun malformedDataIsNotDeleted() {
        val prefs = context.getSharedPreferences("metro_home_v1", Context.MODE_PRIVATE)
        prefs.edit().putString("tiles", "broken").commit()
        assertNull(MetroLayoutStore(context).read())
        assertTrue(MetroLayoutStore(context).hasStoredLayout())
        assertEquals("broken", prefs.getString("tiles", null))
    }
}
