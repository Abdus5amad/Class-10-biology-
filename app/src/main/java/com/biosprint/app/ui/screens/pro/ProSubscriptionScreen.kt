package com.biosprint.app.ui.screens.pro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biosprint.app.monetization.BillingManager
import com.biosprint.app.monetization.SciSprintBillingConfig
import com.biosprint.app.ui.components.BioBadge
import com.biosprint.app.ui.components.BioCard
import com.biosprint.app.ui.components.tactileClickable
import com.biosprint.app.ui.theme.BioSprintTokens
import com.biosprint.app.ui.theme.TabularNumsFeature

/**
 * Apple-inspired SciSprint Pro subscription screen.
 * Blue, white & subtle gold palette; displays authoritative Google Play Billing price & state.
 * Never displays a fake purchase-success screen.
 */
@Composable
fun ProSubscriptionScreen(
    billingManager: BillingManager,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val t = BioSprintTokens.colors

    val entitlement by billingManager.entitlement.collectAsState()
    val plan by billingManager.planDetails.collectAsState()
    val isBusy by billingManager.isBusy.collectAsState()
    val lastMessage by billingManager.lastMessage.collectAsState()

    var showTermsDialog by remember { mutableStateOf(false) }

    val proBlue = Color(0xFF1D4ED8)
    val proBlueDeep = Color(0xFF0F2B6B)
    val proGold = Color(0xFFD4A017)
    val proGoldSoft = if (t.isDark) Color(0x28D4A017) else Color(0xFFFEF7E0)

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(Unit) {
        billingManager.startConnection()
    }

    LaunchedEffect(lastMessage) {
        val msg = lastMessage
        if (!msg.isNullOrBlank()) {
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            billingManager.clearMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.canvas)
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = statusBarTop + 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .tactileClickable(onClick = onBack)
                    .clip(CircleShape)
                    .background(t.card)
                    .border(BorderStroke(1.dp, t.border), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = t.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            BioBadge(
                text = entitlement.displayBadge,
                containerColor = if (entitlement.isPro) proGoldSoft else t.elevated,
                contentColor = if (entitlement.isPro) proGold else t.textSecondary
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 6.dp,
                bottom = navBarBottom + 36.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero Header Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(listOf(proBlueDeep, proBlue)))
                        .padding(horizontal = 24.dp, vertical = 28.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFFFCD34D),
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Unlock All Premium Content",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "SciSprint Pro · Learn without interruptions.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Benefits Card
            item {
                BioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "What's included",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = t.textPrimary
                        )
                        ProBenefitRow(
                            icon = Icons.Outlined.Block,
                            title = "Ad-Free Learning",
                            subtitle = "Zero banners, zero interstitials, zero rewarded ads",
                            accent = proBlue
                        )
                        ProBenefitRow(
                            icon = Icons.Outlined.CenterFocusStrong,
                            title = "All Handwritten Notes",
                            subtitle = "Biology, Chemistry & Physics handwritten chapters",
                            accent = proGold
                        )
                        ProBenefitRow(
                            icon = Icons.Outlined.AutoAwesome,
                            title = "All Mock Tests and OMR Sets",
                            subtitle = "120 mock tests & 40 board-style OMR practice sets",
                            accent = proBlue
                        )
                        ProBenefitRow(
                            icon = Icons.Outlined.Verified,
                            title = "Practice Questions & Memory Tricks",
                            subtitle = "Full question banks, PYQs & revision mnemonics",
                            accent = proGold
                        )
                    }
                }
            }

            // Pricing Card
            item {
                BioCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    borderColor = proGold.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(proGoldSoft)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "SCISPRINT PRO",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = proGold
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = plan.formattedPrice,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFeatureSettings = TabularNumsFeature,
                                fontSize = 40.sp
                            ),
                            fontWeight = FontWeight.ExtraBold,
                            color = t.textPrimary
                        )
                        Text(
                            text = "${plan.formattedPrice} / ${plan.billingPeriodLabel}",
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = TabularNumsFeature),
                            color = t.textSecondary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (plan.isLiveFromPlayStore) {
                                "Verified price from Google Play"
                            } else {
                                "Planned price · Connect via Google Play Billing to fetch live price"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = t.textTertiary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Primary & Secondary CTAs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (entitlement.isPro) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0xFF16A34A)),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "SciSprint Pro Active",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .tactileClickable(enabled = !isBusy) {
                                    if (activity != null) {
                                        billingManager.launchPurchaseFlow(activity)
                                    } else {
                                        Toast.makeText(context, "Unable to open Google Play Billing.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .clip(RoundedCornerShape(999.dp))
                                .background(proBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Text(
                                    text = "Get SciSprint Pro",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .tactileClickable(enabled = !isBusy) { billingManager.restorePurchases() }
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.elevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Restore Purchases",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = t.textPrimary
                        )
                    }
                }
            }

            // Renewal disclosure & links
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Payment is charged through your Google Play account. Subscriptions auto-renew unless cancelled at least 24 hours before the end of the current 3-month billing period in Google Play Subscriptions.",
                        style = MaterialTheme.typography.labelSmall,
                        color = t.textTertiary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    HorizontalDivider(thickness = 1.dp, color = t.divider, modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Subscription Terms",
                            style = MaterialTheme.typography.labelMedium,
                            color = proBlue,
                            modifier = Modifier.tactileClickable { showTermsDialog = true }
                        )
                        Text("·", color = t.textTertiary)
                        Text(
                            text = "Privacy Policy",
                            style = MaterialTheme.typography.labelMedium,
                            color = proBlue,
                            modifier = Modifier.tactileClickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(SciSprintBillingConfig.PRIVACY_POLICY_URL)))
                                }
                            }
                        )
                        Text("·", color = t.textTertiary)
                        Text(
                            text = "Manage",
                            style = MaterialTheme.typography.labelMedium,
                            color = proBlue,
                            modifier = Modifier.tactileClickable {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(SciSprintBillingConfig.manageSubscriptionUrl()))
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            containerColor = t.card,
            titleContentColor = t.textPrimary,
            textContentColor = t.textSecondary,
            title = { Text("Subscription Terms") },
            text = {
                Text(
                    "SciSprint Pro is a 3-month auto-renewing subscription (${plan.formattedPrice} / ${plan.billingPeriodLabel}) billed via Google Play.\n\n" +
                        "• Cancel anytime from Google Play → Payments & subscriptions.\n" +
                        "• Access continues until the end of your current paid period.\n" +
                        "• If a renewal payment fails, Google Play may provide a grace period or account hold before benefits expire.\n" +
                        "• Reinstalling or switching devices: tap Restore Purchases while signed into the same Google account."
                )
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Close", color = proBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun ProBenefitRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color
) {
    val t = BioSprintTokens.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
        }
    }
}
