@file:OptIn(ExperimentalLayoutApi::class)

package com.smartautoreply.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartautoreply.app.R
import com.smartautoreply.app.domain.DefaultMessages
import com.smartautoreply.app.domain.ModeType
import com.smartautoreply.app.domain.ScheduleMath
import com.smartautoreply.app.domain.TemplateCategory
import com.smartautoreply.app.domain.TemplateLibrary
import com.smartautoreply.app.notifications.modeTitle
import com.smartautoreply.app.ui.MainViewModel
import com.smartautoreply.app.ui.TimeFormat
import com.smartautoreply.app.ui.components.AppScaffold
import com.smartautoreply.app.ui.components.ClickRow
import com.smartautoreply.app.ui.components.DayChips
import com.smartautoreply.app.ui.components.SectionCard
import com.smartautoreply.app.ui.components.SwitchRow
import com.smartautoreply.app.ui.components.TimePickerDialog
import com.smartautoreply.app.ui.components.WaFormat
import com.smartautoreply.app.ui.theme.WaBubble
import com.smartautoreply.app.ui.theme.WaBubbleDark
import kotlinx.coroutines.launch

private const val MAX_LEN = 1000

@Composable
fun ModeEditorScreen(vm: MainViewModel, type: ModeType, onBack: () -> Unit, onOpenPrayer: () -> Unit) {
    val context = LocalContext.current
    val modes by vm.modes.collectAsStateWithLifecycle()
    val mode = modes.firstOrNull { it.type == type.name }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    if (mode == null) {
        AppScaffold(title = stringResource(type.titleRes), onBack = onBack) { Box(Modifier.fillMaxSize()) }
        return
    }

    // Editable copies, initialised once from the stored mode.
    var field by rememberSaveable(mode.type, stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(mode.message, TextRange(mode.message.length)))
    }
    var customTitle by rememberSaveable(mode.type) { mutableStateOf(mode.customTitle) }
    var schedEnabled by rememberSaveable(mode.type) { mutableStateOf(mode.scheduleEnabled) }
    var schedStart by rememberSaveable(mode.type) { mutableStateOf(mode.scheduleStartMinute) }
    var schedEnd by rememberSaveable(mode.type) { mutableStateOf(mode.scheduleEndMinute) }
    var schedDays by rememberSaveable(mode.type) { mutableStateOf(mode.scheduleDays) }
    var picking by remember { mutableStateOf<String?>(null) }
    var showGallery by remember { mutableStateOf(false) }
    var decorTab by rememberSaveable { mutableStateOf(0) }

    fun setText(v: TextFieldValue) {
        field = if (v.text.length <= MAX_LEN) v else v.copy(text = v.text.take(MAX_LEN), selection = TextRange(MAX_LEN))
    }

    val message = field.text
    val messageChanged = message.trim() != mode.message || customTitle.trim() != mode.customTitle
    val scheduleChanged = schedEnabled != mode.scheduleEnabled || schedStart != mode.scheduleStartMinute ||
        schedEnd != mode.scheduleEndMinute || schedDays != mode.scheduleDays
    val savedText = stringResource(R.string.saved)
    val modeColor = Color(type.color)

    AppScaffold(title = "${type.emoji}  ${modeTitle(context, mode)}", onBack = onBack, snackbarHostState = snackbar) { padding ->
        Column(
            Modifier
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
        ) {
            SectionCard {
                SwitchRow(
                    title = stringResource(if (mode.isActive) R.string.mode_is_on else R.string.mode_is_off),
                    subtitle = statusText(mode),
                    checked = mode.isActive,
                    onChange = { vm.setModeActive(type, it) },
                )
            }

            // Live preview first, so every change is visible right away.
            SectionCard(title = stringResource(R.string.preview)) {
                MessagePreview(message.replace("{name}", "Ali").replace("{until}", "13:45"), modeColor)
            }

            SectionCard(title = stringResource(R.string.auto_reply_message)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (type == ModeType.CUSTOM) {
                        OutlinedTextField(
                            value = customTitle,
                            onValueChange = { customTitle = it.take(30) },
                            label = { Text(stringResource(R.string.custom_mode_name)) },
                            placeholder = { Text(stringResource(R.string.mode_custom)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    FilledTonalButton(onClick = { showGallery = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.AutoAwesome, null)
                        Text("  " + stringResource(R.string.template_gallery))
                    }

                    FormatToolbar(
                        onBold = { setText(WaFormat.wrap(field, "*")) },
                        onItalic = { setText(WaFormat.wrap(field, "_")) },
                        onStrike = { setText(WaFormat.wrap(field, "~")) },
                        onMono = { setText(WaFormat.wrap(field, "```")) },
                        onQuote = { setText(WaFormat.prefixLines(field, "> ")) },
                        onList = { setText(WaFormat.prefixLines(field, "- ")) },
                    )

                    OutlinedTextField(
                        value = field,
                        onValueChange = { setText(it) },
                        label = { Text(stringResource(R.string.message)) },
                        minLines = 5,
                        supportingText = { Text("${message.length}/$MAX_LEN · " + stringResource(R.string.placeholders_hint)) },
                        isError = message.isBlank(),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
                    )

                    // Colour & design inserts
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = decorTab == 0, onClick = { decorTab = 0 }, label = { Text(stringResource(R.string.color_emoji)) })
                        FilterChip(selected = decorTab == 1, onClick = { decorTab = 1 }, label = { Text(stringResource(R.string.design_lines)) })
                    }
                    if (decorTab == 0) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            TemplateLibrary.colorEmoji.forEach { e ->
                                Box(
                                    Modifier
                                        .size(40.dp)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                                        .clickable { setText(WaFormat.insert(field, e)) },
                                    contentAlignment = Alignment.Center,
                                ) { Text(e, fontSize = 20.sp) }
                            }
                        }
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TemplateLibrary.dividers.forEach { d ->
                                AssistChip(onClick = { setText(WaFormat.insertLine(field, d)) }, label = { Text(d) })
                            }
                        }
                    }
                    Text(stringResource(R.string.no_color_text_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Text(stringResource(R.string.templates), style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DefaultMessages.templates(type).forEach { t ->
                            AssistChip(onClick = { setText(TextFieldValue(t.text, TextRange(t.text.length))) }, label = { Text(t.label) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = {
                            val d = DefaultMessages.default(type)
                            setText(TextFieldValue(d, TextRange(d.length)))
                        }) {
                            Icon(Icons.Filled.Restore, null)
                            Text(" " + stringResource(R.string.restore_default))
                        }
                        Spacer(Modifier.weight(1f))
                        Button(
                            enabled = messageChanged && message.isNotBlank(),
                            onClick = {
                                vm.saveMessage(type, message, customTitle)
                                scope.launch { snackbar.showSnackbar(savedText) }
                            },
                        ) { Text(stringResource(R.string.save)) }
                    }
                }
            }

            if (type == ModeType.NAMAZ) {
                SectionCard(title = stringResource(R.string.prayer_automation)) {
                    ClickRow(
                        title = stringResource(R.string.prayer_automation_open),
                        value = stringResource(R.string.prayer_automation_desc),
                        onClick = onOpenPrayer,
                    )
                }
            }

            SectionCard(title = stringResource(R.string.automatic_schedule)) {
                SwitchRow(
                    title = stringResource(R.string.schedule_enable),
                    subtitle = stringResource(R.string.schedule_desc),
                    checked = schedEnabled,
                    onChange = { schedEnabled = it },
                )
                AnimatedVisibility(schedEnabled) {
                    Column {
                        ClickRow(stringResource(R.string.start_time), TimeFormat.minuteOfDay(context, schedStart)) { picking = "start" }
                        ClickRow(stringResource(R.string.end_time), TimeFormat.minuteOfDay(context, schedEnd)) { picking = "end" }
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text(stringResource(R.string.repeat_on), style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(6.dp))
                            DayChips(schedDays) { schedDays = it }
                            if (schedDays and ScheduleMath.ALL_DAYS == 0) {
                                Text(stringResource(R.string.pick_a_day), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                            if (schedStart == schedEnd) {
                                Text(stringResource(R.string.start_end_same), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.End) {
                    TextButton(
                        enabled = scheduleChanged && (!schedEnabled || (schedDays != 0 && schedStart != schedEnd)),
                        onClick = {
                            vm.saveSchedule(type, schedEnabled, schedStart, schedEnd, schedDays)
                            scope.launch { snackbar.showSnackbar(savedText) }
                        },
                    ) { Text(stringResource(R.string.save_schedule)) }
                }
            }
        }
    }

    when (picking) {
        "start" -> TimePickerDialog(schedStart, stringResource(R.string.start_time), { picking = null }) { schedStart = it; picking = null }
        "end" -> TimePickerDialog(schedEnd, stringResource(R.string.end_time), { picking = null }) { schedEnd = it; picking = null }
    }

    if (showGallery) {
        TemplateGalleryDialog(type, modeColor, onDismiss = { showGallery = false }) { text ->
            setText(TextFieldValue(text, TextRange(text.length)))
            showGallery = false
        }
    }
}

@Composable
private fun FormatToolbar(
    onBold: () -> Unit, onItalic: () -> Unit, onStrike: () -> Unit,
    onMono: () -> Unit, onQuote: () -> Unit, onList: () -> Unit,
) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ToolButton(Icons.Filled.FormatBold, stringResource(R.string.fmt_bold), onBold)
        ToolButton(Icons.Filled.FormatItalic, stringResource(R.string.fmt_italic), onItalic)
        ToolButton(Icons.Filled.FormatStrikethrough, stringResource(R.string.fmt_strike), onStrike)
        ToolButton(Icons.Filled.Code, stringResource(R.string.fmt_mono), onMono)
        ToolButton(Icons.Filled.FormatQuote, stringResource(R.string.fmt_quote), onQuote)
        ToolButton(Icons.AutoMirrored.Filled.FormatListBulleted, stringResource(R.string.fmt_list), onList)
    }
}

@Composable
private fun ToolButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    FilledTonalIconButton(onClick = onClick) { Icon(icon, label) }
}

@Composable
private fun TemplateGalleryDialog(type: ModeType, accent: Color, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    var category by remember { mutableStateOf<TemplateCategory?>(null) }
    val all = TemplateLibrary.forMode(type)
    val shown = all.filter { category == null || it.category == category }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.template_gallery)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = category == null, onClick = { category = null }, label = { Text(stringResource(R.string.tpl_all)) })
                    TemplateCategory.entries.filter { c -> all.any { it.category == c } }.forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(stringResource(c.labelRes)) })
                    }
                }
                Column(
                    Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    shown.forEach { t ->
                        Card(
                            onClick = { onPick(t.text) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Column(Modifier.padding(10.dp)) {
                                Text(
                                    stringResource(t.category.labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                )
                                Spacer(Modifier.height(4.dp))
                                MessagePreview(t.text.replace("{name}", "Ali"), accent, compact = true)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/** WhatsApp-style chat bubble that renders *bold*, _italic_, ~strike~ and ```mono```. */
@Composable
private fun MessagePreview(text: String, accent: Color, compact: Boolean = false) {
    val dark = MaterialTheme.colorScheme.background.let { it.red + it.green + it.blue < 1.5f }
    Box(
        Modifier.fillMaxWidth().padding(if (compact) 0.dp else 16.dp),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Text(
            WaFormat.render(text.ifBlank { "…" }, accent),
            color = if (dark) Color.White else Color(0xFF111B21),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .widthIn(max = 320.dp)
                .background(if (dark) WaBubbleDark else WaBubble, RoundedCornerShape(16.dp, 4.dp, 16.dp, 16.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}
