package org.dsqrwym.shared.ui.components.input

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.text.TextRange
import kotlinx.coroutines.flow.distinctUntilChanged

private const val VERIFY_FRAMES = 4
private const val MAX_PENDING_ECHOES = 32

private class TextFieldSyncTracker {
    /** 已提交给父级、但尚未被确认的原始输入，用于识别父级状态更新的滞后回声 */
    val pendingEchoes = ArrayDeque<String>()

    /** 内部输入已提交、正在等待父级重组落定（期间忽略滞后/变换后的外部回声） */
    var isVerifying: Boolean = false
}

/**
 * 将外部托管的 String 值与状态式 TextFieldState 双向桥接。
 *
 * 1. 内部输入：直接推进 state 并回调父级；等待父级重组落定后校验结果。
 *    - 父级接受：保持 state；
 *    - 父级拒绝（值未变，如长度上限）或变换（uppercase/filter/take 等）：以父级值为准回写，
 *      并尽量保留光标/选区；
 * 2. 外部值变化：若父级仍在校验/响应本次输入，则忽略滞后回声，避免覆盖已前进的输入；
 *    否则识别回声，或在真正的外部程序性修改（重置/填充）时回写并把光标放到末尾。
 */
@Composable
internal fun rememberSynchronizedTextFieldState(
    value: String,
    onValueChange: (String) -> Unit,
): TextFieldState {
    val state = rememberTextFieldState(initialText = value)
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val tracker = remember { TextFieldSyncTracker() }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text == currentValue) {
                    tracker.pendingEchoes.clear()
                    tracker.isVerifying = false
                    return@collect
                }

                tracker.pendingEchoes.addLast(text)
                while (tracker.pendingEchoes.size > MAX_PENDING_ECHOES) {
                    tracker.pendingEchoes.removeFirst()
                }
                tracker.isVerifying = true
                currentOnValueChange(text)

                // 等待父级状态写入并完成重组；若期间用户继续输入导致 state 前进则提前结束，
                // 保持 isVerifying=true 交由下一次 emission 处理。
                var frames = 0
                while (
                    frames < VERIFY_FRAMES &&
                    currentValue != text &&
                    state.text.toString() == text
                ) {
                    withFrameNanos { }
                    frames++
                }

                val stateText = state.text.toString()
                val latestValue = currentValue
                when {
                    stateText == text && latestValue != text -> {
                        // 父级拒绝或变换了输入：以父级值为准回写并尽量保留光标位置
                        tracker.pendingEchoes.remove(text)
                        state.replaceTextPreservingSelection(latestValue)
                        tracker.pendingEchoes.clear()
                        tracker.isVerifying = false
                    }

                    stateText == text && latestValue == text -> {
                        // 父级已接受且输入已稳定
                        tracker.pendingEchoes.clear()
                        tracker.isVerifying = false
                    }

                    // state 已前进：保持 isVerifying=true，由下一次 emission 继续处理
                }
            }
    }

    LaunchedEffect(value) {
        val stateText = state.text.toString()
        if (value == stateText) {
            tracker.pendingEchoes.clear()
            tracker.isVerifying = false
            return@LaunchedEffect
        }
        if (tracker.isVerifying) {
            // 正在等待父级对内部输入的响应，忽略滞后回声，避免覆盖已前进的 state
            return@LaunchedEffect
        }
        if (tracker.pendingEchoes.remove(value)) {
            // 内部输入回调的滞后回声，保留 state 中已前进的内容
            return@LaunchedEffect
        }
        // 外部程序性修改（表单重置、外部填充等）
        tracker.pendingEchoes.clear()
        state.setTextAndPlaceCursorAtEnd(value)
    }

    return state
}

private fun TextFieldState.replaceTextPreservingSelection(newText: String) {
    val currentText = text.toString()
    if (currentText == newText) return
    val oldSelection = selection
    val wasCursorAtEnd =
        oldSelection.start == currentText.length && oldSelection.end == currentText.length
    edit {
        replace(0, length, newText)
        val newLength = newText.length
        selection = if (wasCursorAtEnd) {
            TextRange(newLength)
        } else {
            TextRange(
                start = oldSelection.start.coerceIn(0, newLength),
                end = oldSelection.end.coerceIn(0, newLength),
            )
        }
    }
}
