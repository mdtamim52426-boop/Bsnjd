package com.example

import com.example.data.BlocklistData
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testAdultDomainDetection() {
        val match1 = BlocklistData.checkIsAdultContent("https://www.pornhub.com/video", emptySet())
        assertNotNull(match1)
        assertEquals("DOMAIN", match1?.category)

        val match2 = BlocklistData.checkIsAdultContent("https://xvideos.com", emptySet())
        assertNotNull(match2)
    }

    @Test
    fun testAdultKeywordDetection() {
        val match = BlocklistData.checkIsAdultContent("watch hot porn online free", emptySet())
        assertNotNull(match)
        assertEquals("KEYWORD", match?.category)

        val bengaliMatch = BlocklistData.checkIsAdultContent("বাংলা চটি গল্প পড়া", emptySet())
        assertNotNull(bengaliMatch)
    }

    @Test
    fun testCleanContentPasses() {
        val cleanMatch = BlocklistData.checkIsAdultContent("https://www.google.com/search?q=kotlin+android+tutorial", emptySet())
        assertNull(cleanMatch)
    }

    @Test
    fun testCustomKeywordDetection() {
        val customSet = setOf("badgambling")
        val match = BlocklistData.checkIsAdultContent("https://badgambling.com/play", customSet)
        assertNotNull(match)
        assertEquals("badgambling", match?.matchedWord)
    }
}
