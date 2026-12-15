package com.example.carwithin

import org.junit.Assert.*
import org.junit.Test

class ProjectionContentTest {
    @Test fun onlyFileSourcesRequireASelectedMediaDocument() {
        for (content in ProjectionContent.entries) {
            val missing = ContentSettings(content = content).missingMedia()
            assertEquals(content in setOf(ProjectionContent.IMAGE, ProjectionContent.VIDEO), missing != null)
        }
        assertNull(ContentSettings(content = ProjectionContent.IMAGE, imageUri = "content://photos/picture").missingMedia())
        assertNull(ContentSettings(content = ProjectionContent.VIDEO, videoUri = "content://videos/movie").missingMedia())
    }

    @Test fun selectedFileDoesNotSatisfyADifferentContentSource() {
        assertNotNull(ContentSettings(content = ProjectionContent.VIDEO, imageUri = "content://photos/picture").missingMedia())
        assertNotNull(ContentSettings(content = ProjectionContent.IMAGE, videoUri = "content://videos/movie").missingMedia())
    }

    @Test fun messageFiltersRespectEachApplicationSwitch() {
        val preferences = MessageSettings(wechat = false, qq = true, work = false, sms = true)
        assertFalse(preferences.accepts("com.tencent.mm"))
        assertTrue(preferences.accepts("com.tencent.mobileqq"))
        assertFalse(preferences.accepts("com.tencent.wework"))
        assertTrue(preferences.accepts("com.google.android.apps.messaging"))
        assertFalse(preferences.accepts("com.unrelated.application"))
    }

    @Test fun dashboardPresetsKeepDifferentWidgetLayouts() {
        val commute = RideDashboardSettings().withPreset(RideLayout.COMMUTE)
        val sport = commute.withPreset(RideLayout.SPORT)
        val bms = commute.withPreset(RideLayout.BMS)
        assertEquals(RideSideMode.SINGLE, commute.left.mode)
        assertEquals(RideSideMode.SPLIT, sport.left.mode)
        assertEquals(RideLargeWidget.POWER, sport.right.large)
        assertEquals(RideSmallWidget.TEMP_DELTA, bms.right.bottom)
    }
}
