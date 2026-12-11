package top.yogiczy.mytv.core.data.entities.iptvsource

import org.junit.Assert.assertEquals
import org.junit.Test

class IptvSourceListTest {
    private val builtIn = IptvSource("Built in", "https://example.com/default.m3u")
    private val invalid = IptvSource("Expired", "invalid-url")
    private val other = IptvSource("Other", "https://example.com/other.m3u")

    @Test fun deletingInvalidHistoryPreservesCurrentSource() {
        val (remaining, current) = IptvSourceList(listOf(invalid, other))
            .deleteSource(invalid, other, listOf(builtIn))
        assertEquals(listOf(other), remaining.value)
        assertEquals(other, current)
    }

    @Test fun deletingActiveSourceSelectsRemainingCustomSource() {
        val (remaining, current) = IptvSourceList(listOf(invalid, other))
            .deleteSource(invalid, invalid, listOf(builtIn))
        assertEquals(listOf(other), remaining.value)
        assertEquals(other, current)
    }

    @Test fun deletingLastCustomSourceFallsBackToBuiltIn() {
        val (remaining, current) = IptvSourceList(listOf(invalid))
            .deleteSource(invalid, invalid, listOf(builtIn))
        assertEquals(emptyList<IptvSource>(), remaining.value)
        assertEquals(builtIn, current)
    }

    @Test fun deletingHistoryRemovesAllIdenticalEntries() {
        val (remaining, _) = IptvSourceList(listOf(invalid, invalid, other))
            .deleteSource(invalid, other, listOf(builtIn))
        assertEquals(listOf(other), remaining.value)
    }

    @Test fun builtInAndMissingSourceAreNotDeleted() {
        val sources = IptvSourceList(listOf(other))
        assertEquals(sources to builtIn, sources.deleteSource(builtIn, builtIn, listOf(builtIn)))
        assertEquals(sources to other, sources.deleteSource(invalid, other, listOf(builtIn)))
    }
}
