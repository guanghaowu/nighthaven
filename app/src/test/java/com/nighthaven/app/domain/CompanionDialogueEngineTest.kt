package com.nighthaven.app.domain

import com.nighthaven.app.domain.engine.CompanionDialogueEngine
import com.nighthaven.app.domain.model.EmotionTag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CompanionDialogueEngineTest {

    @Test
    fun tapAndHugBubbles_respondContextually() {
        val postSlip = CompanionDialogueEngine.nextTapBubble(true, EmotionTag.POST_SLIP_EMPTY)
        assertTrue(postSlip.contains("没关系"))

        val hug = CompanionDialogueEngine.nextHugBubble(Random(1))
        assertTrue(hug.isNotBlank())
    }

    @Test
    fun postcards_unlockSequentiallyWithoutDuplicates() {
        val first = CompanionDialogueEngine.nextUnreadPostcard(emptySet())
        assertNotNull(first)
        assertEquals("pc_01", first!!.id)

        val second = CompanionDialogueEngine.nextUnreadPostcard(setOf("pc_01"))
        assertNotNull(second)
        assertEquals("pc_02", second!!.id)

        val allIds = CompanionDialogueEngine.allPostcards.map { it.id }.toSet()
        assertNull(CompanionDialogueEngine.nextUnreadPostcard(allIds))
    }
}
