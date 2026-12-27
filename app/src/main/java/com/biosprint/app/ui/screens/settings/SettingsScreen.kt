package com.biosprint.app.ui.screens.settings

import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel
import java.io.File
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val t = BioSprintTokens.colors

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var showResetDialog by remember { mutableStateOf(false) }
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogBody by remember { mutableStateOf<String?>(null) }

    val appVersion = remember { getDynamicAppVersion(context) }
    var cacheBytes by remember { mutableLongStateOf(directorySizeBytes(context.cacheDir)) }
    val dbBytes = remember(stats) {
        val dbFile = context.getDatabasePath("biosprint_local.db")
        if (dbFile.exists()) dbFile.length() else 0L
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .tactileClickable(onClick = onBack)
                    .clip(CircleShape)
                    .background(t.card)
                    .border(BorderStroke(1.dp, t.border), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = t.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = t.textPrimary
                )
                Text(
                    text = "Preferences, reminders & storage",
                    style = MaterialTheme.typography.bodySmall,
                    color = t.textSecondary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = navBarBottom + 36.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // A. GENERAL
            item {
                SettingsSectionLabel("GENERAL")
                Spacer(Modifier.height(8.dp))
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Appearance", style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        SegmentedPillRow(
                            options = listOf("DARK" to "Dark", "LIGHT" to "Warm Light", "SYSTEM" to "System"),
                            selectedKey = settings.themeMode,
                            onSelect = { viewModel.updateSettings(settings.copy(themeMode = it)) }
                        )

                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        Spacer(Modifier.height(16.dp))

                        Text("Default Study Screen", style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("HOME" to "Home", "QUICK_NOTES" to "Notes", "FLASHCARDS" to "Cards", "PRACTICE" to "Practice").forEach { (key, label) ->
                                OptionChip(
                                    label = label,
                                    selected = settings.defaultStartTab == key,
                                    onClick = { viewModel.updateSettings(settings.copy(defaultStartTab = key)) }
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        Spacer(Modifier.height(14.dp))

                        Text("Language / भाषा", style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        SegmentedPillRow(
                            options = listOf("English" to "English", "हिंदी (Hindi)" to "हिंदी"),
                            selectedKey = if (settings.language.contains("हिंदी") || settings.language.equals("Hindi", ignoreCase = true)) "हिंदी (Hindi)" else "English",
                            onSelect = { viewModel.updateSettings(settings.copy(language = it)) }
                        )

                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        Spacer(Modifier.height(16.dp))

                        Text("Preparation Level", style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Beginner", "Regular Student", "Board Exam Preparation", "Intensive Preparation").forEach { level ->
                                OptionChip(
                                    label = level,
                                    selected = settings.preparationLevel == level,
                                    onClick = { viewModel.updateSettings(settings.copy(preparationLevel = level)) }
                                )
                            }
                        }
                    }
                }
            }

            // B. STUDY PREFERENCES
            item {
                SettingsSectionLabel("STUDY PREFERENCES")
                Spacer(Modifier.height(8.dp))
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Daily Study Goal", style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(15, 30, 45, 60, 90).forEach { mins ->
                                OptionChip(
                                    label = "${mins}m",
                                    selected = settings.dailyGoalMinutes == mins,
                                    onClick = { viewModel.updateSettings(settings.copy(dailyGoalMinutes = mins)) }
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text("Daily Flashcard Target", style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(5, 10, 15, 20, 30).forEach { count ->
                                OptionChip(
                                    label = "$count cards",
                                    selected = settings.dailyFlashcardTarget == count,
                                    onClick = { viewModel.updateSettings(settings.copy(dailyFlashcardTarget = count)) }
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text("Reading Text Size", style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                        Spacer(Modifier.height(10.dp))
                        SegmentedPillRow(
                            options = listOf("0" to "Small", "1" to "Medium", "2" to "Large"),
                            selectedKey = settings.readingTextSize.toString(),
                            onSelect = { viewModel.updateSettings(settings.copy(readingTextSize = it.toInt())) }
                        )

                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        SettingsToggleRow(
                            title = "Auto-resume last topic",
                            subtitle = "Highlight your most recent lesson on Home",
                            checked = settings.autoResumeLastTopic,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(autoResumeLastTopic = it)) }
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        SettingsToggleRow(
                            title = "Diagram zoom hints",
                            subtitle = "Show pinch-to-zoom tip under diagrams",
                            checked = settings.diagramZoomHint,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(diagramZoomHint = it)) }
                        )
                    }
                }
            }

            // C. NOTIFICATIONS
            item {
                SettingsSectionLabel("NOTIFICATIONS")
                Spacer(Modifier.height(8.dp))
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                        SettingsToggleRow(
                            title = "Daily study reminders",
                            subtitle = "Gentle reminder to hit your daily goal",
                            checked = settings.remindersEnabled,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(remindersEnabled = it)) }
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        SettingsToggleRow(
                            title = "Flashcard revision reminders",
                            subtitle = "Stay on top of spaced repetition cards",
                            checked = settings.flashcardRemindersEnabled,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(flashcardRemindersEnabled = it)) }
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        SettingsToggleRow(
                            title = "Learning streak alerts",
                            subtitle = "Keep your daily Biology streak alive",
                            checked = settings.streakNotificationsEnabled,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(streakNotificationsEnabled = it)) }
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        SettingsToggleRow(
                            title = "Study goal notifications",
                            subtitle = "Celebrate when you complete today's goal",
                            checked = settings.goalNotificationsEnabled,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(goalNotificationsEnabled = it)) }
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        val timeText = String.format(Locale.US, "%02d:%02d", settings.reminderHour, settings.reminderMinute)
                        SettingsActionRow(
                            icon = Icons.Outlined.Schedule,
                            title = "Custom reminder time",
                            subtitle = "Scheduled for $timeText daily",
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        viewModel.updateSettings(settings.copy(reminderHour = h, reminderMinute = m))
                                        Toast.makeText(
                                            context,
                                            String.format(Locale.US, "Reminder time set to %02d:%02d", h, m),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    settings.reminderHour,
                                    settings.reminderMinute,
                                    true
                                ).show()
                            }
                        )
                    }
                }
            }

            // D. OFFLINE AND STORAGE
            item {
                SettingsSectionLabel("OFFLINE & STORAGE")
                Spacer(Modifier.height(8.dp))
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                        SettingsActionRow(
                            icon = Icons.Outlined.OfflinePin,
                            title = "Offline content pack",
                            subtitle = "${viewModel.chapters.size} chapters · ${viewModel.allTopics.size} topics · ${viewModel.allQuestions.size} Qs · ${viewModel.allFlashcards.size} cards bundled",
                            trailing = { BioBadge(text = "Ready") },
                            onClick = {
                                Toast.makeText(context, "All chapters, diagrams & flashcards are already stored offline!", Toast.LENGTH_SHORT).show()
                            }
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        val totalKb = ((cacheBytes + dbBytes) / 1024L).coerceAtLeast(1L)
                        val cacheKb = cacheBytes / 1024L
                        SettingsActionRow(
                            icon = Icons.Outlined.CleaningServices,
                            title = "Clear temporary cache",
                            subtitle = "Cache: ${cacheKb} KB · Progress DB: ${dbBytes / 1024L} KB (Total: ${totalKb} KB)",
                            onClick = {
                                clearDirectoryContents(context.cacheDir)
                                cacheBytes = directorySizeBytes(context.cacheDir)
                                Toast.makeText(context, "Cache cleared. Your study progress is safe!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }

            // E. PROGRESS AND DATA
            item {
                SettingsSectionLabel("PROGRESS & DATA")
                Spacer(Modifier.height(8.dp))
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                        SettingsActionRow(
                            icon = Icons.Outlined.NotificationsActive,
                            title = "Learning summary",
                            subtitle = "${stats.completedTopicIds.size}/${viewModel.allTopics.size} topics · ${stats.masteredFlashcardCount} mastered · ${stats.testResults.size} tests",
                            onClick = onBack
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        SettingsActionRow(
                            icon = Icons.Outlined.Upload,
                            title = "Export study progress",
                            subtitle = "Share your progress report as text",
                            onClick = {
                                val report = viewModel.buildProgressExportText()
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "BioSprint Study Progress")
                                    putExtra(Intent.EXTRA_TEXT, report)
                                }
                                context.startActivity(Intent.createChooser(intent, "Export progress via"))
                            }
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        SettingsActionRow(
                            icon = Icons.Outlined.DeleteOutline,
                            title = "Reset learning progress",
                            subtitle = "Clear completed topics, scores & flashcards",
                            titleColor = t.error,
                            iconColor = t.error,
                            onClick = { showResetDialog = true }
                        )
                    }
                }
            }

            // F. SUPPORT AND INFORMATION
            item {
                SettingsSectionLabel("SUPPORT & INFORMATION")
                Spacer(Modifier.height(8.dp))
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                        SettingsActionRow(
                            icon = Icons.Outlined.Info,
                            title = "About BioSprint",
                            subtitle = "Version $appVersion · BootScreenCircleLabs",
                            onClick = onOpenAbout
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        SettingsActionRow(
                            icon = Icons.Outlined.Share,
                            title = "Share BioSprint",
                            subtitle = "Recommend to classmates",
                            onClick = {
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "Check out BioSprint — Understand Biology. Remember Faster. A clean offline Class 10 NCERT Biology app by BootScreenCircleLabs!")
                                }
                                context.startActivity(Intent.createChooser(share, "Share BioSprint"))
                            }
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        SettingsActionRow(
                            icon = Icons.Outlined.Email,
                            title = "Contact developer",
                            subtitle = "Abdus Samad · BootScreenCircleLabs",
                            onClick = {
                                val email = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:support@bootscreencirclel.abs")
                                    putExtra(Intent.EXTRA_SUBJECT, "BioSprint Feedback ($appVersion)")
                                }
                                runCatching { context.startActivity(email) }.onFailure {
                                    Toast.makeText(context, "Developed by Abdus Samad (BootScreenCircleLabs)", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        SettingsActionRow(
                            icon = Icons.Outlined.StarOutline,
                            title = "Rate application",
                            subtitle = "Support BioSprint on Google Play",
                            onClick = {
                                Toast.makeText(context, "Thank you for supporting BioSprint!", Toast.LENGTH_SHORT).show()
                            }
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        SettingsActionRow(
                            icon = Icons.Outlined.PrivacyTip,
                            title = "Privacy Policy",
                            subtitle = "100% offline — zero personal data leaves your device",
                            onClick = {
                                infoDialogTitle = "Privacy Policy"
                                infoDialogBody = "BioSprint works 100% offline. All study progress, bookmarks, flashcard mastery, quiz scores, and preferences are stored strictly locally on your device using SQLite and SharedPreferences. No personal data is collected, tracked, or transmitted to external servers."
                            }
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        SettingsActionRow(
                            icon = Icons.Outlined.Description,
                            title = "Terms & Conditions",
                            subtitle = "Educational use guidelines",
                            onClick = {
                                infoDialogTitle = "Terms & Conditions"
                                infoDialogBody = "BioSprint is designed as an independent educational study companion for Class 10 Biology (CBSE NCERT). All explanations, flashcards, vector diagrams, and practice questions are provided for learning and revision purposes. Developed by Abdus Samad at BootScreenCircleLabs."
                            }
                        )
                        HorizontalDivider(thickness = 1.dp, color = t.divider)
                        SettingsActionRow(
                            icon = Icons.Outlined.Code,
                            title = "Open-source licences",
                            subtitle = "Kotlin, Jetpack Compose, Material 3, AndroidX",
                            onClick = {
                                infoDialogTitle = "Open-Source Licences"
                                infoDialogBody = "BioSprint uses open-source libraries licensed under Apache 2.0:\n• Kotlin & Kotlin Coroutines\n• AndroidX Core KTX, Lifecycle & Navigation\n• Jetpack Compose & Material 3\n• Material Icons Extended"
                            }
                        )
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = t.card,
            titleContentColor = t.textPrimary,
            textContentColor = t.textSecondary,
            title = { Text("Reset all study progress?") },
            text = { Text("This clears completed topics, flashcard mastery, quiz history, bookmarks, and your mistake notebook. Your settings will be preserved.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetAllProgress()
                        showResetDialog = false
                        Toast.makeText(context, "Study progress reset.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = t.error)
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = t.textSecondary)
                ) { Text("Cancel") }
            }
        )
    }

    if (infoDialogTitle != null && infoDialogBody != null) {
        AlertDialog(
            onDismissRequest = { infoDialogTitle = null; infoDialogBody = null },
            containerColor = t.card,
            titleContentColor = t.textPrimary,
            textContentColor = t.textSecondary,
            title = { Text(infoDialogTitle!!) },
            text = { Text(infoDialogBody!!) },
            confirmButton = {
                TextButton(onClick = { infoDialogTitle = null; infoDialogBody = null }) {
                    Text("Close", color = t.accentLink, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = BioSprintTokens.colors.textTertiary,
        modifier = Modifier.padding(start = 6.dp)
    )
}

@Composable
private fun SegmentedPillRow(
    options: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit
) {
    val t = BioSprintTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .background(t.elevated)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (key, label) ->
            val selected = selectedKey == key
            val bg by animateColorAsState(if (selected) t.accent else t.elevated, tween(180), label = "seg_bg")
            val fg by animateColorAsState(
                if (selected) (if (t.isDark) Color.Black else Color.White) else t.textSecondary,
                tween(180),
                label = "seg_fg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .tactileClickable { onSelect(key) }
                    .clip(RoundedCornerShape(999.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun OptionChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val t = BioSprintTokens.colors
    Box(
        modifier = Modifier
            .height(38.dp)
            .tactileClickable(onClick = onClick)
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) t.accentTint else t.elevated)
            .border(BorderStroke(1.dp, if (selected) t.accent else t.border), RoundedCornerShape(999.dp))
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = TabularNumsFeature),
            color = if (selected) t.accentLink else t.textSecondary,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val t = BioSprintTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = if (t.isDark) Color.Black else Color.White,
                checkedTrackColor = t.accent,
                uncheckedThumbColor = t.textSecondary,
                uncheckedTrackColor = t.elevated,
                uncheckedBorderColor = t.border
            )
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    titleColor: Color = BioSprintTokens.colors.textPrimary,
    iconColor: Color = BioSprintTokens.colors.textSecondary,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val t = BioSprintTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tactileClickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(if (iconColor == t.error) t.errorBg else t.elevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = titleColor)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
        }
        if (trailing != null) {
            trailing()
        } else {
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = t.textTertiary, modifier = Modifier.size(20.dp))
        }
    }
}

private fun getDynamicAppVersion(context: android.content.Context): String = runCatching {
    val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
    val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) pInfo.longVersionCode else @Suppress("DEPRECATION") pInfo.versionCode.toLong()
    "${pInfo.versionName} ($code)"
}.getOrDefault("1.0.0")

private fun directorySizeBytes(dir: File?): Long {
    if (dir == null || !dir.exists()) return 0L
    return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
}

private fun clearDirectoryContents(dir: File?) {
    dir?.listFiles()?.forEach { child -> child.deleteRecursively() }
}
