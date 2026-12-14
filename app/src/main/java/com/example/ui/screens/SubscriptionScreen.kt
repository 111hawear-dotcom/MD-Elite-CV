package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyMidnight

@Composable
fun SubscriptionScreen(
    strings: AppStrings,
    isPremium: Boolean,
    monetizationEnabled: Boolean,
    priceLabel: String,
    premiumExpiresAtMillis: Long = 0L,
    onUpgradeConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCheckoutDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(strings.subscriptionTitle, style = MaterialTheme.typography.headlineMedium)
            }

            if (!monetizationEnabled) {
                item {
                    LuxuryCard(
                        modifier = Modifier.fillMaxWidth().testTag("free_always_banner"),
                        borderColor = EmeraldSuccess
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(28.dp))
                                Text(
                                    text = strings.freeAlwaysBannerTitle,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldSuccess
                                )
                            }
                            Text(
                                text = strings.freeAlwaysBannerDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldSuccess.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, EmeraldSuccess),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "✓ ${strings.freeAlwaysActiveLabel}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmeraldSuccess,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Premium Plan Card
            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = GoldBright
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = GoldBright, modifier = Modifier.size(28.dp))
                                Text(strings.premiumFeaturesTitle, style = MaterialTheme.typography.titleLarge, color = GoldBright)
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (monetizationEnabled) GoldPrimary else EmeraldSuccess
                            ) {
                                Text(
                                    text = if (monetizationEnabled) priceLabel else strings.freeBadge,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = NavyMidnight,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        strings.premiumFeaturesList.forEach { feat ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                                Text(feat, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        if (monetizationEnabled) {
                            Spacer(Modifier.height(4.dp))
                            if (isPremium) {
                                val expirySuffix = remember(premiumExpiresAtMillis) {
                                    if (premiumExpiresAtMillis > 0L) {
                                        val formatted = java.text.DateFormat
                                            .getDateInstance(java.text.DateFormat.MEDIUM)
                                            .format(java.util.Date(premiumExpiresAtMillis))
                                        " • ${strings.annualPassValidUntilLabel}: $formatted"
                                    } else {
                                        ""
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmeraldSuccess.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, EmeraldSuccess),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "✓ ${strings.alreadyPremiumLabel}$expirySuffix",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = EmeraldSuccess,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            } else {
                                GoldPrimaryButton(
                                    text = "${strings.activatePremiumBtn} ($priceLabel)",
                                    onClick = { showCheckoutDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "upgrade_premium_button"
                                )
                            }
                        }
                    }
                }
            }

            if (monetizationEnabled) {
                // Free Plan Card
                item {
                    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(strings.freeFeaturesTitle, style = MaterialTheme.typography.titleLarge)
                            strings.freeFeaturesList.forEach { feat ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                    Text(feat, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCheckoutDialog) {
        AlertDialog(
            onDismissRequest = { showCheckoutDialog = false },
            title = { Text(strings.paymentCheckoutTitle, color = GoldBright) },
            text = { Text(strings.paymentCheckoutDesc) },
            confirmButton = {
                GoldPrimaryButton(
                    text = "${strings.activatePremiumBtn} ($priceLabel)",
                    onClick = {
                        showCheckoutDialog = false
                        onUpgradeConfirmed()
                    },
                    testTag = "confirm_checkout_button"
                )
            },
            dismissButton = {
                TextButton(onClick = { showCheckoutDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
