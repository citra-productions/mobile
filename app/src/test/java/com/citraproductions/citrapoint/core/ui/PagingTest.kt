package com.citraproductions.citrapoint.core.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class PagingTest {

    @Test
    fun `empty and single page lists show one page`() {
        assertEquals(1, pageCount(0))
        assertEquals(1, pageCount(1))
        assertEquals(1, pageCount(PAGE_SIZE))
    }

    @Test
    fun `thirteen items make two pages`() {
        assertEquals(2, pageCount(PAGE_SIZE + 1))
    }

    @Test
    fun `page items split at the page size`() {
        val items = (1..25).toList()

        assertEquals((1..12).toList(), pageItems(items, 1))
        assertEquals((13..24).toList(), pageItems(items, 2))
        assertEquals(listOf(25), pageItems(items, 3))
        assertEquals(emptyList<Int>(), pageItems(items, 4))
    }

    @Test
    fun `current page is clamped to the valid range`() {
        assertEquals(1, clampPage(0, 13))
        assertEquals(2, clampPage(9, 13))
        assertEquals(1, clampPage(5, 0))
    }
}
