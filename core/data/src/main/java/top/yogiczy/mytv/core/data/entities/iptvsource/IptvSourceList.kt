package top.yogiczy.mytv.core.data.entities.iptvsource

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

/**
 * 直播源列表
 */
@Serializable
@Immutable
data class IptvSourceList(
    val value: List<IptvSource> = emptyList(),
) : List<IptvSource> by value


/** Removes all duplicate history entries without requiring a working source URL. */
fun IptvSourceList.deleteSource(
    source: IptvSource,
    current: IptvSource,
    builtInSources: List<IptvSource>,
): Pair<IptvSourceList, IptvSource> {
    if (source in builtInSources || source !in value) return this to current
    val remaining = IptvSourceList(value.filterNot { it == source })
    val next = if (current == source) {
        remaining.firstOrNull() ?: builtInSources.first()
    } else current
    return remaining to next
}
