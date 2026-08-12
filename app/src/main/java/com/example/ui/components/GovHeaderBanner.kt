package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GovernmentSystem
import com.example.ui.theme.*

import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Payments

@Composable
fun GovHeaderBanner(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedFilter: GovernmentSystem?,
    onFilterSelect: (GovernmentSystem?) -> Unit,
    totalActive: Int,
    actionRequiredCount: Int,
    documentReadinessPercent: Int,
    onOpenPaymentGateway: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GovCardSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, GovBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("gov_header_banner")
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Top Bar Title & Live Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(GovEmerald)
                            .border(1.dp, GovGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = "Government Portal",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "ALMUBASIR",
                            color = GovTextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Labour & Government System Tracker",
                            color = GovTextMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                // Payment Gateway & Biometric Lock Action Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF16A34A).copy(alpha = 0.2f))
                            .border(1.dp, GovEmeraldLight, CircleShape)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = "Biometric Protected",
                                tint = GovEmeraldLight,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Biometric / بصمة",
                                color = GovEmeraldLight,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Button(
                        onClick = onOpenPaymentGateway,
                        colors = ButtonDefaults.buttonColors(containerColor = GovGold),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("btn_header_payment_gateway")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = "Payment Gateway",
                            tint = GovNavy,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Payments / دفع",
                            color = GovNavy,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }


            Spacer(modifier = Modifier.height(16.dp))

            // Quick Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Active Requests",
                    value = "$totalActive",
                    badgeColor = StatusInfo,
                    testTag = "metric_active_requests"
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Action Needed",
                    value = "$actionRequiredCount",
                    badgeColor = if (actionRequiredCount > 0) StatusError else StatusSuccess,
                    testTag = "metric_action_needed"
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Doc Readiness",
                    value = "$documentReadinessPercent%",
                    badgeColor = GovGold,
                    testTag = "metric_doc_readiness"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search TextField
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text("Search tracking #, service, iqama, or milestone step...", color = GovTextMuted, fontSize = 13.sp)
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Global Search", tint = GovEmeraldLight)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear Search", tint = GovTextMuted)
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = GovCardVariant,
                    unfocusedContainerColor = GovCardVariant,
                    focusedBorderColor = GovEmeraldLight,
                    unfocusedBorderColor = GovBorder,
                    focusedTextColor = GovTextPrimary,
                    unfocusedTextColor = GovTextPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_tracking_input")
            )

            // Quick Search Keyword Suggestions
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Text(
                        text = "Quick Search:",
                        color = GovTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }

                val quickTags = listOf("Company Formation", "Company Transfer", "VAT", "Zakat", "Tax", "Commerce", "Work Permit", "Red Zone")
                items(quickTags) { tag ->
                    val isTagActive = searchQuery.equals(tag, ignoreCase = true)
                    SuggestionChip(
                        onClick = {
                            if (isTagActive) onSearchQueryChange("") else onSearchQueryChange(tag)
                        },
                        label = {
                            Text(
                                text = tag,
                                fontSize = 11.sp,
                                fontWeight = if (isTagActive) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = if (isTagActive) GovEmerald.copy(alpha = 0.3f) else GovNavy.copy(alpha = 0.6f),
                            labelColor = if (isTagActive) GovEmeraldLight else GovTextPrimary
                        ),
                        border = SuggestionChipDefaults.suggestionChipBorder(
                            enabled = true,
                            borderColor = if (isTagActive) GovEmeraldLight else GovBorder
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.height(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // System Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    FilterChip(
                        selected = (selectedFilter == null),
                        onClick = { onFilterSelect(null) },
                        label = { Text("All Systems", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GovEmerald,
                            selectedLabelColor = Color.White,
                            containerColor = GovCardVariant,
                            labelColor = GovTextMuted
                        ),
                        modifier = Modifier.testTag("filter_all")
                    )
                }

                items(GovernmentSystem.values()) { system ->
                    FilterChip(
                        selected = (selectedFilter == system),
                        onClick = { onFilterSelect(system) },
                        label = { Text(system.displayName, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GovEmerald,
                            selectedLabelColor = Color.White,
                            containerColor = GovCardVariant,
                            labelColor = GovTextMuted
                        ),
                        modifier = Modifier.testTag("filter_${system.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    badgeColor: Color,
    testTag: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GovCardVariant),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, GovBorder),
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = GovTextMuted,
                fontSize = 11.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = badgeColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
