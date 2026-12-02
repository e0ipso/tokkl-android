package com.github.e0ipso.tokkl.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.github.e0ipso.tokkl.feature.settings.R
import com.github.e0ipso.tokkl.preferences.ChimePreferences
import com.github.e0ipso.tokkl.ui.ErrorBanner
import com.github.e0ipso.tokkl.ui.TokklGhostButton
import com.github.e0ipso.tokkl.ui.theme.TokklTheme

/**
 * The running timer chime, under the long-running reminder: a whole-row switch, the interval row
 * and when the chime stays quiet. While the switch is on and [audibility] says the chime cannot
 * sound, a note says why and its one button calls [onFix]. The button asks for the permission
 * when [fixRequestsPermission], and otherwise says it opens the chime's settings.
 */
@Composable
internal fun ColumnScope.ChimeSection(
    preferences: ChimePreferences,
    audibility: ChimeAudibility,
    fixRequestsPermission: Boolean,
    change: (ChimePreferences) -> Unit,
    onFix: () -> Unit,
) {
    var editing by rememberSaveable { mutableStateOf(false) }
    var minutes by rememberSaveable { mutableStateOf("") }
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
            stringResource(R.string.chime_enabled),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(TokklTheme.spacing.space3))
        Switch(checked = preferences.enabled, onCheckedChange = null)
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = LocalMinimumInteractiveComponentSize.current)
            .clickable(role = Role.Button) {
                minutes = preferences.minutes.toString()
                editing = true
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            pluralStringResource(R.plurals.chime_every_minutes, preferences.minutes, preferences.minutes),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
    Text(
        stringResource(R.string.chime_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (preferences.enabled && audibility != ChimeAudibility.AUDIBLE) {
        val permission = audibility == ChimeAudibility.NEEDS_PERMISSION
        Spacer(Modifier.height(TokklTheme.spacing.inGroup))
        ErrorBanner(
            stringResource(if (permission) R.string.chime_needs_permission else R.string.chime_muted),
            Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(TokklTheme.spacing.inGroup))
        TokklGhostButton(onClick = onFix, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(if (fixRequestsPermission) R.string.chime_allow else R.string.chime_open_settings))
        }
    }
    if (editing) {
        WholeNumberDialog(
            title = stringResource(R.string.chime_minutes_label),
            rangeHint = stringResource(R.string.chime_minutes_range),
            initial = minutes,
            range = ChimePreferences.MINUTES,
            onDismiss = { editing = false },
            onSave = {
                change(preferences.copy(minutes = it))
                editing = false
            },
        )
    }
}
