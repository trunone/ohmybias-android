package info.plateaukao.ohmybias.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/// 「🌐 鍵改為英/米切換鍵」的鍵帽決策 —— 直接呼叫 KeyboardView 的版面純函式，
/// 不另外複製一份邏輯（否則改了實作測試也不會紅）。
class GlobeKeyOptionTest {

    private fun row3(
        needsInputModeSwitchKey: Boolean = true,
        globeAsLanguageKey: Boolean,
        isEnglishMode: Boolean = false,
        isSameSoundMode: Boolean = false,
        shiftLabel: String = "⇧",
    ): KeyboardView.KeySpec = KeyboardView.row3LeadingSpec(
        needsInputModeSwitchKey = needsInputModeSwitchKey,
        globeAsLanguageKey = globeAsLanguageKey,
        isEnglishMode = isEnglishMode,
        isSameSoundMode = isSameSoundMode,
        shiftLabel = shiftLabel,
    )

    private fun row4(
        needsInputModeSwitchKey: Boolean = true,
        globeAsLanguageKey: Boolean,
        isEnglishMode: Boolean = false,
    ): KeyboardView.KeySpec? = KeyboardView.row4SwitchSpec(
        needsInputModeSwitchKey = needsInputModeSwitchKey,
        globeAsLanguageKey = globeAsLanguageKey,
        isEnglishMode = isEnglishMode,
    )

    @Test
    fun defaultRow3AndRow4KeyWhenOptionDisabled() {
        val row3Spec = row3(globeAsLanguageKey = false)
        assertEquals("英", row3Spec.label)
        assertEquals(KeyAction.ToggleLanguage, row3Spec.action)

        val row4Spec = requireNotNull(row4(globeAsLanguageKey = false))
        assertEquals("🌐", row4Spec.label)
        assertEquals(KeyAction.Globe, row4Spec.action)
        assertTrue(row4Spec.isGlobe)
    }

    @Test
    fun row3IsHomophoneKeyAndRow4IsLanguageToggleKeyWhenOptionEnabledInChineseMode() {
        val row3Spec = row3(globeAsLanguageKey = true)
        assertEquals("同", row3Spec.label)
        assertEquals(KeyAction.EnterHomophone, row3Spec.action)

        val row4Spec = requireNotNull(row4(globeAsLanguageKey = true))
        assertEquals("英", row4Spec.label)
        assertEquals(KeyAction.ToggleLanguage, row4Spec.action)
        assertFalse(row4Spec.isGlobe)
    }

    @Test
    fun row3DisplaysZuWhenHomophoneModeActive() {
        val row3Spec = row3(globeAsLanguageKey = true, isSameSoundMode = true)
        assertEquals("組", row3Spec.label)
        assertEquals(KeyAction.EnterHomophone, row3Spec.action)
    }

    @Test
    fun row3IsShiftAndRow4IsLanguageToggleKeyWhenOptionEnabledInEnglishMode() {
        val row3Spec = row3(globeAsLanguageKey = true, isEnglishMode = true)
        assertEquals("⇧", row3Spec.label)
        assertEquals(KeyAction.Shift, row3Spec.action)

        val row4Spec = requireNotNull(row4(globeAsLanguageKey = true, isEnglishMode = true))
        assertEquals("米", row4Spec.label)
        assertEquals(KeyAction.ToggleLanguage, row4Spec.action)
        assertFalse(row4Spec.isGlobe)
    }

    /// Shift 鍵帽由 ShiftState 決定（⇧ → ⬆ → ⇪）；本函式只負責把它放到第三排第一顆。
    @Test
    fun englishRow3UsesShiftStateLabelPassedIn() {
        listOf("⇧", "⬆", "⇪").forEach { label ->
            val spec = row3(globeAsLanguageKey = true, isEnglishMode = true, shiftLabel = label)
            assertEquals(label, spec.label)
            assertEquals(KeyAction.Shift, spec.action)
        }
    }

    /// 系統不需要輸入法切換鍵時，底列沒有 🌐 可換 —— 第三排必須留著「英」，
    /// 否則中文模式就再也切不回英文。
    @Test
    fun noSwitchKeyKeepsEngKeyAndDropsRow4Switch() {
        val row3Spec = row3(needsInputModeSwitchKey = false, globeAsLanguageKey = true)
        assertEquals("英", row3Spec.label)
        assertEquals(KeyAction.ToggleLanguage, row3Spec.action)

        assertNull(row4(needsInputModeSwitchKey = false, globeAsLanguageKey = true))
    }
}
