package com.metrolist.android.cover

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.android.extensions.findActivity
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cover_blur_again
import com.metrolist.shared.generated.resources.cover_blur_covers
import com.metrolist.shared.generated.resources.cover_exceptions
import com.metrolist.shared.generated.resources.cover_exceptions_done
import com.metrolist.shared.generated.resources.cover_exceptions_empty
import com.metrolist.shared.generated.resources.cover_exceptions_search
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource

/** Master switch plus a searchable list of covers that are shown as-is. */
@Composable
fun CoverExceptionsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    CoverPolicy.ensure(context)
    val version by CoverPolicy.version.collectAsState()
    var query by remember { mutableStateOf("") }
    var changed by remember { mutableStateOf(false) }
    // Screens already on display keep their covers, so restart the activity once the dialog closes.
    val finish = {
        onDismiss()
        if (changed) context.findActivity()?.recreate()
    }
    val enabled = remember(version) { CoverPolicy.enabled }
    val shown =
        remember(version, query) {
            CoverPolicy.exceptions().filter { it.label.contains(query, ignoreCase = true) }
        }

    AlertDialog(
        onDismissRequest = finish,
        confirmButton = { TextButton(onClick = finish) { Text(stringResource(Res.string.cover_exceptions_done)) } },
        title = { Text(stringResource(Res.string.cover_exceptions)) },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(Res.string.cover_blur_covers), modifier = Modifier.weight(1f))
                    Switch(
                        checked = enabled,
                        onCheckedChange = {
                            changed = true
                            CoverPolicy.setEnabled(context, it)
                        },
                    )
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    label = { Text(stringResource(Res.string.cover_exceptions_search, shown.size)) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                )
                if (shown.isEmpty()) {
                    Text(stringResource(Res.string.cover_exceptions_empty))
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                        items(shown, key = { it.url }) { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    item.label,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                IconButton(
                                    onClick = {
                                        changed = true
                                        CoverPolicy.removeAllowed(context, item.url)
                                    },
                                ) {
                                    Icon(MetrolistIcons.Outlined.Close, contentDescription = stringResource(Res.string.cover_blur_again))
                                }
                            }
                        }
                    }
                }
            }
        },
    )
}
