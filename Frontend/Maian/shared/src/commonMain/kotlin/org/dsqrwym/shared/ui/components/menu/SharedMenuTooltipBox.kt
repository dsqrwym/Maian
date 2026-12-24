package org.dsqrwym.shared.ui.components.menu

import androidx.compose.material3.*
import androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider
import androidx.compose.runtime.Composable
import androidx.compose.foundation.text.selection.SelectionContainer
import org.dsqrwym.shared.navigation.menu.SharedMenuItemState
import org.dsqrwym.shared.util.formatter.asString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharedMenuTooltipBox(
    state: SharedMenuItemState,
    positionProvider: TooltipAnchorPosition,
    content: @Composable () -> Unit
) {
    TooltipBox(
        positionProvider = rememberTooltipPositionProvider(positionProvider),
        tooltip = {
            if (state.item.description != null) {
                RichTooltip(
                    title = {
                        SelectionContainer {
                            Text(state.item.label.asString())
                        }
                    },
                    text = {
                        SelectionContainer {
                            Text(state.item.description.asString())
                        }
                    }
                )
            } else {
                PlainTooltip {
                    SelectionContainer {
                        Text(state.item.label.asString())
                    }
                }
            }
        },
        state = rememberTooltipState()
    ) {
        content()
    }
}
