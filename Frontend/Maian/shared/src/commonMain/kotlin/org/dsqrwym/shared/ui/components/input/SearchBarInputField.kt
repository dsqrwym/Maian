package org.dsqrwym.shared.ui.components.input

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 状态式搜索输入框封装：内部使用 Material3 的 TextFieldState / SearchBarState，
 * 保持与外部 String 查询状态的同步，替代已弃用的 SearchBarDefaults.InputField(query = ...) 重载。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharedSearchBarInputField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    colors: TextFieldColors? = null,
) {
    val textFieldState = rememberSynchronizedTextFieldState(
        value = query,
        onValueChange = onQueryChange,
    )
    val searchBarState = rememberSearchBarState()

    SearchBarDefaults.InputField(
        textFieldState = textFieldState,
        searchBarState = searchBarState,
        onSearch = onSearch,
        modifier = modifier,
        enabled = enabled,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        colors = colors ?: SearchBarDefaults.inputFieldColors(),
    )
}
