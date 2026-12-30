package com.kododake.aabrowser

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kododake.aabrowser.data.prefs.StartPagePreferences
import com.kododake.aabrowser.data.prefs.TabSessionPreferences
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Z12CapacityTest {
    // Use the test package so the user's preferences remain untouched.
    private val context = InstrumentationRegistry.getInstrumentation().context
    private val urls = (1..12).map { "https://example.org/page/$it" }

    @Test fun shortcutsGrowAndReuseGaps() {
        StartPagePreferences.setStartPageSlots(context, urls.take(6))
        for (i in 6 until urls.size) {
            val free = StartPagePreferences.getStartPageSlots(context).indexOf(null)
            assertEquals(i, free)
            StartPagePreferences.setStartPageSlot(context, free, urls[i])
        }
        assertEquals(urls, StartPagePreferences.getStartPageSites(context))
        StartPagePreferences.clearStartPageSlot(context, 2)
        assertEquals(2, StartPagePreferences.getStartPageSlots(context).indexOf(null))
    }

    @Test fun sessionRetainsAllTabs() {
        val tabs = urls.map { TabSessionPreferences.TabSessionEntry(it, it) }
        TabSessionPreferences.persistTabSession(context, tabs, 10)
        assertEquals(tabs, TabSessionPreferences.getSavedTabSession(context))
        assertEquals(10, TabSessionPreferences.getSavedActiveTabIndex(context))
    }
}
