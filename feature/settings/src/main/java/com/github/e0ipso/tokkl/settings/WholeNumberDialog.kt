package com.github.e0ipso.tokkl.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import com.github.e0ipso.tokkl.feature.settings.R
import com.github.e0ipso.tokkl.ui.TokklButton
import com.github.e0ipso.tokkl.ui.TokklGhostButton
import com.github.e0ipso.tokkl.ui.theme.TokklTheme

/**
 * Asks for a whole number in [range], starting from [initial]. Save stays off until the text is
 * such a number, and [rangeHint] says which numbers it takes. The buttons stack, so both stay
 * reachable at the largest font scale.
 */
@Composable
internal fun WholeNumberDialog(
    title: String,
    rangeHint: String,
    initial: String,
    range: IntRange,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    // A new state each time the dialog opens. An attached label is drawn halfway above the
    // field, and this scroll starts at the top, so it can never bring that half into view.
    val state = rememberTextFieldState(initial)
    val value = state.text.toString().toIntOrNull()?.takeIf { it in range }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, modifier = Modifier.semantics { heading() }) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(TokklTheme.spacing.inGroup),
            ) {
                OutlinedTextField(
                    state = state,
                    label = { Text(title) },
                    labelPosition = TextFieldLabelPosition.Above(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    lineLimits = TextFieldLineLimits.SingleLine,
                    isError = value == null,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(rangeHint)
            }
        },
        confirmButton = {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(TokklTheme.spacing.inGroup),
            ) {
                TokklGhostButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.reminder_cancel))
                }
                TokklButton(
                    onClick = { value?.let(onSave) },
                    enabled = value != null,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.reminder_save))
                }
            }
        },
    )
}
