package com.github.e0ipso.tokkl.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.github.e0ipso.tokkl.feature.settings.R
import com.github.e0ipso.tokkl.preferences.ReminderPreferences
import com.github.e0ipso.tokkl.ui.theme.TokklTheme

/** Whole-row switch and stacked dialog buttons remain reachable at the largest font scale. */
@Composable
internal fun ColumnScope.ReminderSection(preferences: ReminderPreferences, change: (ReminderPreferences) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    var hours by rememberSaveable { mutableStateOf("") }
    Text(
        stringResource(R.string.reminder_settings),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading() },
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().heightIn(min = LocalMinimumInteractiveComponentSize.current)
            .toggleable(
                preferences.enabled,
                role = Role.Switch,
                onValueChange = { change(preferences.copy(enabled = it)) },
            ),
    ) {
        Text(
            stringResource(R.string.reminder_enabled),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(TokklTheme.spacing.space3))
        Switch(checked = preferences.enabled, onCheckedChange = null)
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = LocalMinimumInteractiveComponentSize.current)
            .clickable(role = Role.Button) {
                hours = preferences.hours.toString()
                editing = true
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            pluralStringResource(R.plurals.reminder_after_hours, preferences.hours, preferences.hours),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
    if (editing) {
        WholeNumberDialog(
            title = stringResource(R.string.reminder_hours_label),
            rangeHint = stringResource(R.string.reminder_hours_range),
            initial = hours,
            range = ReminderPreferences.HOURS,
            onDismiss = { editing = false },
            onSave = {
                change(preferences.copy(hours = it))
                editing = false
            },
        )
    }
}
