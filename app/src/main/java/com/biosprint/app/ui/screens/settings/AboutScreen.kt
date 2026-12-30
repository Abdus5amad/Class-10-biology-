package com.biosprint.app.ui.screens.settings

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.BioSprintLogo
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature
import com.biosprint.app.ui.viewmodel.MainViewModel

@Composable
fun AboutScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val t = BioSprintTokens.colors
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val versionLabel = remember {
        runCatching {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) pInfo.longVersionCode
            else @Suppress("DEPRECATION") pInfo.versionCode.toLong()
            "Version ${pInfo.versionName} (Build $code)"
        }.getOrDefault("Version 1.0.0")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas)
    ) {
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
            Text(
                text = "About SciSprint",
                style = MaterialTheme.typography.headlineMedium,
                color = t.textPrimary
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = navBarBottom + 36.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BioSprintLogo(size = 84.dp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "SciSprint",
                            style = MaterialTheme.typography.displaySmall,
                            color = t.textPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Learn Smart. Practice Better. Score Higher.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = t.accentLink,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        BioBadge(text = versionLabel)
                    }
                }
            }

            item {
                val bioCh = viewModel.chapters.size
                val chemCh = viewModel.chemistryRepository.chapters.size
                val physCh = viewModel.physicsRepository.chapters.size
                val totalChapters = bioCh + chemCh + physCh

                val bioTopics = viewModel.allTopics.size
                val chemTopics = viewModel.chemistryRepository.topics.size
                val physTopics = viewModel.physicsRepository.topics.size
                val totalTopics = bioTopics + chemTopics + physTopics

                val totalUniqueQuestions = remember(viewModel) {
                    (
                        viewModel.allQuestions.map { it.id } +
                            viewModel.chemistryRepository.getAllMcqs().map { it.id } +
                            viewModel.physicsRepository.getAllMcqs().map { it.id }
                        ).distinct().size
                }
                val totalFlashcards = remember(viewModel) {
                    (
                        viewModel.allFlashcards.map { it.id } +
                            viewModel.chemistryRepository.flashcards.map { it.id } +
                            viewModel.physicsRepository.flashcards.map { it.id }
                        ).distinct().size
                }

                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        AboutDetailRow("Developed by", "Abdus Samad")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = t.divider)
                        AboutDetailRow("Development Studio", "BootScreen Labs")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = t.divider)
                        AboutDetailRow("Curriculum", "Class 10 Science (Bio, Chem, Phys)")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = t.divider)
                        AboutDetailRow("Boards", "CBSE (NCERT) & Bihar Board (BSEB)")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = t.divider)
                        AboutDetailRow("Offline Library", "$totalChapters Chapters · $totalTopics Topics")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = t.divider)
                        AboutDetailRow("Practice Bank", "$totalUniqueQuestions Unique Questions")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = t.divider)
                        AboutDetailRow("Active Recall", "$totalFlashcards Flashcards")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = t.divider)
                        AboutDetailRow("Mock Tests & OMR", "120 Mocks · 40 OMR Sets")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = t.divider)
                        AboutDetailRow("Notes Modes", "Normal + Handwritten (EN & HI)")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = t.divider)
                        AboutDetailRow("AI Science Tutor", "Gemini via Secure HTTPS Proxy")
                    }
                }
            }

            item {
                Text(
                    text = "Built natively with Kotlin, Jetpack Compose, Material 3, offline-first SQLite, and secure Cloudflare Worker AI integration.",
                    style = MaterialTheme.typography.bodySmall,
                    color = t.textTertiary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun AboutDetailRow(label: String, value: String) {
    val t = BioSprintTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = t.textSecondary,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFeatureSettings = TabularNumsFeature
            ),
            color = t.textPrimary,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}
