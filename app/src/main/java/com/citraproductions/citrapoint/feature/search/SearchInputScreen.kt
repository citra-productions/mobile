package com.citraproductions.citrapoint.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.citraproductions.citrapoint.AppViewModel
import com.citraproductions.citrapoint.core.ui.Text
import com.citraproductions.citrapoint.core.ui.tr

@Composable
fun SearchInputScreen(vm: AppViewModel, initial: String, onSubmit: (String) -> Unit, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val state by vm.ui.collectAsStateWithLifecycle()
    var text by rememberSaveable { mutableStateOf(initial) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("search_input_screen")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onBack, Modifier.size(48.dp).testTag("search_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Kembali", "Back"))
            }
            Spacer(Modifier.width(4.dp))
            OutlinedTextField(
                text, { text = it }, Modifier.weight(1f).focusRequester(focus)
                    .testTag("search_input_field"),
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                textStyle = MaterialTheme.typography.bodyLarge,
                placeholder = {
                    Text(
                        tr("Cari produk atau kategori...", "Search products or categories..."),
                        style = MaterialTheme.typography.bodyLarge,
                        color = cs.onSurfaceVariant
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = cs.primary, unfocusedBorderColor = cs.outlineVariant
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmit(text.trim()) })
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            tr("Pencarian terakhir", "Recent searches"),
            style = MaterialTheme.typography.labelMedium,
            color = cs.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        if (state.history.isNotEmpty()) {
            Column(
                Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
                    .background(cs.surfaceContainerLow).padding(4.dp)
            ) {
                state.history.forEach { h ->
                    Row(
                        Modifier.fillMaxWidth().height(48.dp).clickable { onSubmit(h) }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.History, null, Modifier.size(20.dp), tint = cs.onSurfaceVariant)
                        Spacer(Modifier.width(12.dp))
                        Text(h, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
                    }
                }
            }
        } else {
            Text(
                tr("Belum ada pencarian tersimpan.", "No saved searches yet."),
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )
        }
    }
}
