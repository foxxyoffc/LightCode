package com.foxxy.lightcode.presentation.about

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.foxxy.lightcode.BuildConfig
import com.foxxy.lightcode.core.designsystem.LightCodeTheme
import com.foxxy.lightcode.core.designsystem.MonoFamily
import com.foxxy.lightcode.presentation.common.AppTopBar
import com.foxxy.lightcode.presentation.common.BrandMark
import com.foxxy.lightcode.presentation.common.GlassCard
import com.foxxy.lightcode.presentation.common.Pill
import com.foxxy.lightcode.presentation.common.SecondaryButton
import com.foxxy.lightcode.presentation.common.T
import com.foxxy.lightcode.presentation.common.txt

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val palette = LightCodeTheme.palette
    val context = LocalContext.current
    val donationUrl = BuildConfig.DONATION_URL
    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = T.aboutLightCode.text(), onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                GlassCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        BrandMark(size = 74.dp)
                        Spacer(Modifier.height(14.dp))
                        Text("LightCode", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                        Text(
                            text = T.tagline.text(),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Pill(text = "v${BuildConfig.VERSION_NAME}", color = palette.secondary)
                            Pill(text = T.offlineMode.text(), color = palette.success)
                            Pill(
                                text = if (BuildConfig.DEBUG) T.debugBuild.text() else T.productionBuild.text(),
                                color = palette.warning,
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = T.aboutBody.text(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            item {
                InfoSection(
                    icon = Icons.Rounded.CloudOff,
                    title = T.backendRequired.text(),
                    body = T.aboutBackend.text(),
                    accent = palette.warning,
                )
            }
            item {
                InfoSection(
                    icon = Icons.Rounded.Person,
                    title = T.aboutDeveloper.text(),
                    body = "Foxxy Offc · mzakifarel@gmail.com\ncom.foxxy.lightcode",
                    accent = palette.primary,
                )
            }
            item {
                InfoSection(
                    icon = Icons.Rounded.Lock,
                    title = T.legal.text(),
                    body = T.legalBody.text(),
                    accent = palette.success,
                )
            }
            item {
                InfoSection(
                    icon = Icons.Rounded.Description,
                    title = T.licenses.text(),
                    body = T.licensesBody.text(),
                    accent = palette.tertiary,
                )
            }
            item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = palette.danger, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) {
                            Text(T.donation.text(), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text(
                                text = if (donationUrl.isBlank()) T.donationUnconfigured.text() else donationUrl,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                            )
                        }
                    }
                    if (donationUrl.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        SecondaryButton(
                            text = T.openDonation.text(),
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(donationUrl)))
                                }
                            },
                            icon = Icons.Rounded.Favorite,
                        )
                    }
                }
            }
            item {
                Text(
                    text = "LightCode · ${BuildConfig.APPLICATION_ID} · ${BuildConfig.VERSION_CODE}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFamily),
                    color = palette.textMuted,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun InfoSection(
    icon: ImageVector,
    title: String,
    body: String,
    accent: androidx.compose.ui.graphics.Color,
) {
    val palette = LightCodeTheme.palette
    GlassCard(padding = PaddingValues(15.dp), shape = RoundedCornerShape(20.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.12f))
                    .border(1.dp, accent.copy(alpha = 0.22f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                Spacer(Modifier.height(3.dp))
                Text(body, style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
            }
        }
    }
}
