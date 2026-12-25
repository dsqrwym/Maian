package org.dsqrwym.shared.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.intl.Locale

external object window {
    var __customLocale: String?
}

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("() => { window.dispatchEvent(new Event('languagechange')); }")
private external fun dispatchLanguageChange()

actual object LocalAppLocale {
    private val LocalAppLocale = staticCompositionLocalOf { Locale(getLocaleLanguage()) }
    actual val current: String
        @Composable get() = LocalAppLocale.current.toString()

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        window.__customLocale = value?.replace('_', '-')
        // Compose 1.13 Web 会缓存 Locale.current，仅在浏览器触发 languagechange 时刷新缓存
        dispatchLanguageChange()
        return LocalAppLocale.provides(Locale.current)
    }
}
