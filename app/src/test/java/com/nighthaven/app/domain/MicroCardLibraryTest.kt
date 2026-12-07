package com.nighthaven.app.domain

import com.nighthaven.app.domain.engine.MicroCardLibrary
import com.nighthaven.app.domain.model.CardCategory
import com.nighthaven.app.domain.model.EmotionTag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MicroCardLibraryTest {

    @Test
    fun libraryHasRichCuratedCoverageAcrossAllFourCategories() {
        assertTrue(MicroCardLibrary.allCards.size >= 22)
        CardCategory.entries.forEach { category ->
            val count = MicroCardLibrary.filterByCategory(category).size
            assertTrue("Category $category should have at least 4 cards", count >= 4)
        }
    }

    @Test
    fun recommenderPrioritizesUnreadMatchingEmotionCards() {
        val first = MicroCardLibrary.recommendForEmotion(EmotionTag.LONELY, emptySet())
        assertTrue(EmotionTag.LONELY in first.targetEmotions)

        val second = MicroCardLibrary.recommendForEmotion(EmotionTag.LONELY, setOf(first.id))
        assertNotEquals(first.id, second.id)
        assertTrue(EmotionTag.LONELY in second.targetEmotions)
        assertEquals(MicroCardLibrary.allCards.size, MicroCardLibrary.filterByCategory(null).size)
    }
}
