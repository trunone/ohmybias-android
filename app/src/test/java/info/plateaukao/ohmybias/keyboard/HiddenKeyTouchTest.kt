package info.plateaukao.ohmybias.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

/// 組字時隱藏鍵（不可能的下一字根）的觸控 → 走真正的命中測試（KeyHitTest），
/// 落在隱藏鍵上的觸控不會被鄰鍵（⌫／空白）吃掉。
class HiddenKeyTouchTest {

    // 模擬第三排，鍵與鍵之間留 20px 間隙（實際版面有 keySpacing）：
    // [m: 100–150] [l: 170–220（hidden／不可能）] [⌫: 240–300]
    private val keyM = KeyRect(100f, 100f, 150f, 150f)
    private val keyL = KeyRect(170f, 100f, 220f, 150f)
    private val keyBackspace = KeyRect(240f, 100f, 300f, 150f)
    private val keys = listOf(keyM, keyL, keyBackspace)
    private val hidden = setOf(1)

    /// 回傳實際會被按下的鍵索引；命中隱藏鍵 = 不觸發任何鍵。
    private fun pressedKey(x: Float, y: Float): Int? {
        val i = KeyHitTest.nearestIndex(x, y, keys)
        return if (i < 0 || i in hidden) null else i
    }

    @Test
    fun touchingHiddenKeyAreaDoesNotTriggerAdjacentKey() {
        assertEquals(null, pressedKey(195f, 125f))   // 隱藏 l 的正中央
        assertEquals(0, pressedKey(125f, 125f))      // m
        assertEquals(2, pressedKey(270f, 125f))      // ⌫
    }

    @Test
    fun hiddenKeyStillWinsTheNearestKeyRaceInTheGap() {
        // 間隙偏 l 一側：最近的仍是隱藏鍵 → 吞掉，不落到 ⌫
        assertEquals(1, KeyHitTest.nearestIndex(225f, 125f, keys))
        assertEquals(null, pressedKey(225f, 125f))
        // 間隙偏 ⌫ 一側才輪到 ⌫
        assertEquals(2, KeyHitTest.nearestIndex(235f, 125f, keys))
        assertEquals(2, pressedKey(235f, 125f))
    }

    @Test
    fun emptyLayoutHasNoNearestKey() {
        assertEquals(-1, KeyHitTest.nearestIndex(10f, 10f, emptyList()))
    }
}
