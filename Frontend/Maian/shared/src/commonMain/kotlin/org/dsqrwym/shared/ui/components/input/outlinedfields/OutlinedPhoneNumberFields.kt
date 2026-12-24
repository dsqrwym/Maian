package org.dsqrwym.shared.ui.components.input.outlinedfields

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import maian.shared.generated.resources.SharedRes
import maian.shared.generated.resources.field_telephone_label
import maian.shared.generated.resources.field_telephone_placeholder
import maian.shared.generated.resources.phone_hint_invalid_with_format
import org.dsqrwym.shared.ui.components.progressindicators.CheckingTrailingIcon
import org.dsqrwym.shared.ui.viewmodels.phone.SharedPhoneNumberViewModel
import org.dsqrwym.shared.util.formatter.PhoneNumberOutputTransformation
import org.dsqrwym.shared.util.formatter.asString
import org.dsqrwym.shared.util.platform.getPlatformDeviceInfo
import org.jetbrains.compose.resources.stringResource

@Composable
fun OutlinedPhoneNumberField(
    phoneNumberViewModel: SharedPhoneNumberViewModel,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {},
) {
    var region by remember { mutableStateOf(getPlatformDeviceInfo().countryCode) }

    LaunchedEffect(Unit) {
        region = phoneNumberViewModel.getDetectRegion()
    }

    val outputTransformation = remember(region) {
        PhoneNumberOutputTransformation(phoneNumberViewModel.phoneNumberUtil, region)
    }

    MyOutlinedTextField(
        modifier = modifier,
        enabled = enabled,
        value = phoneNumberViewModel.phoneNumber,
        onValueChange = {
            phoneNumberViewModel.updatePhoneNumber(it)
        },
        error = if (phoneNumberViewModel.errorMessage != null) "${phoneNumberViewModel.errorMessage.asString()} - ${
            stringResource(
                SharedRes.string.phone_hint_invalid_with_format,
                phoneNumberViewModel.attemptedFormat ?: ""
            )
        }" else null,
        leadingIcon = Icons.Outlined.Phone,
        leadingIconContentDescription = stringResource(SharedRes.string.field_telephone_label),
        trailingIcon = { CheckingTrailingIcon(if (phoneNumberViewModel.isOptional && phoneNumberViewModel.phoneNumber.isBlank()) false else phoneNumberViewModel.isValidating) },
        labelText = stringResource(SharedRes.string.field_telephone_label),
        placeholderText = stringResource(SharedRes.string.field_telephone_placeholder),
        outputTransformation = outputTransformation,
        keyBordType = KeyboardType.Phone,
        imeAction = imeAction,
        onImeAction = onImeAction
    )
}