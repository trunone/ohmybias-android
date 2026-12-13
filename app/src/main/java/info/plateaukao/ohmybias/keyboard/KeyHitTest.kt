package info.plateaukao.ohmybias.keyboard

import kotlin.math.max

/// 按鍵幾何（純 Kotlin — 不依賴 Android View，可在 JVM 測試直接驗證命中邏輯）
data class KeyRect(val left: Float, val top: Float, val right: Float, val bottom: Float)

/// 間隙點擊導向最近按鍵（對應 iOS hitTest）。
/// 刻意**不過濾隱藏鍵**：組字時不可能的鍵仍佔位，落在它上面的觸控不能被鄰鍵吃掉
/// （否則緊鄰的 ⌫／空白會被誤觸）。
object KeyHitTest {

    /// 回傳最近按鍵的索引（含隱藏鍵）；沒有任何按鍵時回 -1。
    fun nearestIndex(x: Float, y: Float, rects: List<KeyRect>): Int {
        var best = -1
        var bestDist = Float.MAX_VALUE
        for (i in rects.indices) {
            val r = rects[i]
            val dx = max(max(r.left - x, 0f), x - r.right)
            val dy = max(max(r.top - y, 0f), y - r.bottom)
            val d = dx * dx + dy * dy
            if (d < bestDist) { bestDist = d; best = i }
        }
        return best
    }
}
