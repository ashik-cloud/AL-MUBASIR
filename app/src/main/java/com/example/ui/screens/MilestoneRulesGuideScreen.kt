package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MilestoneRuleGuide
import com.example.ui.theme.*

@Composable
fun MilestoneRulesGuideScreen(
    ruleGuides: List<MilestoneRuleGuide>
) {
    var selectedGuideId by remember { mutableStateOf(ruleGuides.firstOrNull()?.id ?: "") }
    val selectedGuide = ruleGuides.find { it.id == selectedGuideId } ?: ruleGuides.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("milestone_rules_guide_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Official Government System Rules & Guidelines",
                    color = GovTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select a labor service rulebook to review official regulations and SADAD codes.",
                    color = GovTextMuted,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Guide Selector Tabs
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ruleGuides.forEach { guide ->
                        val isSelected = (guide.id == selectedGuideId)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) GovEmerald.copy(alpha = 0.25f) else GovCardSurface
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isSelected) GovEmeraldLight else GovBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedGuideId = guide.id }
                                .testTag("rule_guide_tab_${guide.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Book,
                                    contentDescription = guide.serviceType,
                                    tint = if (isSelected) GovEmeraldLight else GovTextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = guide.serviceType,
                                        color = GovTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = guide.summary,
                                        color = GovTextMuted,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        selectedGuide?.let { guide ->
            // Step-by-Step Overview Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GovCardSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GovBorder),
                    modifier = Modifier.fillMaxWidth().testTag("guide_overview_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Gavel,
                                contentDescription = "Legal Rules",
                                tint = GovGoldBright,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = guide.title,
                                color = GovTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Step-by-Step Procedure Flow:",
                            color = GovEmeraldLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        guide.stepByStepOverview.forEach { stepText ->
                            Text(
                                text = "• $stepText",
                                color = GovTextPrimary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Key Official Rules List
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GovCardSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GovBorder),
                    modifier = Modifier.fillMaxWidth().testTag("guide_key_rules_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Mandatory Legal Rules & Provisions",
                            color = GovGoldBright,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        guide.keyRules.forEach { ruleText ->
                            Surface(
                                color = GovCardVariant,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, GovBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = ruleText,
                                    color = GovTextPrimary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // SADAD Fee Structure Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GovCardSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GovEmeraldLight.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().testTag("guide_sadad_fee_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = "SADAD Payment",
                            tint = StatusSuccess,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "SADAD Biller & Government Fees",
                                color = StatusSuccess,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = guide.feesAndSADAD,
                                color = GovTextPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // FAQ Section
            item {
                Text(
                    text = "Frequently Asked Questions",
                    color = GovTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            items(guide.faq) { (question, answer) ->
                FaqAccordionItem(question = question, answer = answer)
            }
        }
    }
}

@Composable
private fun FaqAccordionItem(question: String, answer: String) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = GovCardSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, GovBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("faq_item")
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = "FAQ",
                        tint = GovEmeraldLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = question,
                        color = GovTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Toggle",
                    tint = GovTextMuted
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    HorizontalDivider(color = GovBorder)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = answer,
                        color = GovTextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
