package dev.nullboard.keyboard.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {

    @Test
    fun `compares dotted versions numerically`() {
        assertTrue(VersionComparator.compare("0.10.0", "0.9.9") > 0)
        assertTrue(VersionComparator.compare("1.0", "1.0.1") < 0)
        assertEquals(0, VersionComparator.compare("1.2.3", "1.2.3"))
    }

    @Test
    fun `tolerates v prefixes and suffixes`() {
        assertTrue(VersionComparator.isNewer("v0.3.0", "0.2.4"))
        assertFalse(VersionComparator.isNewer("0.2.4", "v0.2.4"))
        assertEquals(0, VersionComparator.compare("1.0.0-beta", "1.0.0"))
        assertTrue(VersionComparator.compare("2.0+build5", "1.9.9") > 0)
    }

    @Test
    fun `treats blank versions as zero`() {
        assertTrue(VersionComparator.isNewer("0.1.0", ""))
        assertEquals(0, VersionComparator.compare("", ""))
    }
}
