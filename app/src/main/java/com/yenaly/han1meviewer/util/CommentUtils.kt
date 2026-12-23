package com.yenaly.han1meviewer.util

import com.yenaly.han1meviewer.logic.model.VideoComments

/**
 * @author misaka10032w
 * @Time 2025.9.4
 * @param timeStr 类似 "2個月前"、"5天前"、"45分鐘前" 的时间字符串
 * 将类似 "2個月前"、"5天前"、"45分鐘前" 的时间字符串解析为分钟数
 */
fun parseTimeStrToMinutes(timeStr: String): Int {
    val number = Regex("""\d+""").find(timeStr)?.value?.toIntOrNull() ?: return 0
    return when {
        "分鐘前" in timeStr -> number
        "小時前" in timeStr -> number * 60
        "天前" in timeStr -> number * 60 * 24
        "週前" in timeStr -> number * 60 * 24 * 7
        "個月前" in timeStr -> number * 60 * 24 * 30
        "年前" in timeStr -> number * 60 * 24 * 365
        else -> 0
    }
}

/**
 * 安全排序扩展函数
 * @author misaka10032w
 * @Time 2025.9.4
 * @param selector 属性选择器
 * @param descending 是否降序
 */
fun <Hatsune, Miku : Comparable<Miku>> List<Hatsune>.safeSortedBy(
    selector: (Hatsune) -> Miku?,
    descending: Boolean = false
): List<Hatsune> {
    return runCatching {
        if (descending) this.sortedByDescending { selector(it) ?: return@sortedByDescending null }
        else this.sortedBy { selector(it) ?: return@sortedBy null }
    }.getOrElse { this }
}

/**
 * 为评论列表生成保证唯一的 Compose item key。
 * 无重复时保持原始 [VideoComments.VideoComment.stableKey]；发生碰撞时仅对后续重复项追加序号。
 */
fun List<VideoComments.VideoComment>.withUniqueKeys(): List<Pair<String, VideoComments.VideoComment>> {
    val seen = HashMap<String, Int>(size)
    return map { comment ->
        val base = comment.stableKey
        val count = seen.getOrDefault(base, 0)
        seen[base] = count + 1
        val key = if (count == 0) base else "$base#$count"
        key to comment
    }
}