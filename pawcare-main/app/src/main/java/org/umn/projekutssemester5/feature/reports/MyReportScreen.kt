package org.umn.projekutssemester5.feature.reports

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import org.umn.projekutssemester5.ui.theme.MintGreenBg
import org.umn.projekutssemester5.ui.theme.MintGreenText
import org.umn.projekutssemester5.ui.theme.PawCareBackground
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralLight
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary

private val ReportPurple = Color(0xFF7251B5)
private val ReportPurpleBg = Color(0xFFEDE7FF)

@Composable
fun MyReportsScreen(
    onReportClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var reports by remember { mutableStateOf(ReportRepository.getReports()) }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Active", "Completed")

    LaunchedEffect(Unit) {
        reports = ReportRepository.fetchReportsFromSupabase()
    }

    val filteredReports = reports.filter { report ->
        when (selectedFilter) {
            "Active" -> !report.statusLabel.contains("sheltered", true)
            "Completed" -> report.statusLabel.contains("sheltered", true)
            else -> true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PawCareBackground)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Text(
                text = "My Reports",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Track your submitted rescue cases.",
                fontSize = 13.sp,
                color = PawCareTextSecondary
            )
            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.forEach { filter ->
                    val count = when (filter) {
                        "All" -> reports.size
                        "Active" -> reports.count { !it.statusLabel.contains("sheltered", true) }
                        else -> reports.count { it.statusLabel.contains("sheltered", true) }
                    }
                    val selected = selectedFilter == filter
                    Surface(
                        modifier = Modifier.clickable { selectedFilter = filter },
                        shape = CircleShape,
                        color = if (selected) PawCareCoral else Color.White,
                        border = if (selected) null else BorderStroke(1.dp, PawCareBorder)
                    ) {
                        Text(
                            text = "$filter ($count)",
                            color = if (selected) Color.White else PawCareTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (filteredReports.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No reports in this category yet.",
                    color = PawCareTextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 100.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredReports, key = { it.id }) { report ->
                    ReportListCard(
                        report = report,
                        onClick = { onReportClick(report.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportListCard(
    report: SubmittedReport,
    onClick: () -> Unit
) {
    val statusColor = when {
        report.statusLabel.contains("sheltered", ignoreCase = true) -> MintGreenText
        report.statusLabel.contains("assigned", ignoreCase = true) -> ReportPurple
        else -> MintGreenText
    }

    val statusBackground = when {
        report.statusLabel.contains("sheltered", ignoreCase = true) -> MintGreenBg
        report.statusLabel.contains("assigned", ignoreCase = true) -> ReportPurpleBg
        else -> MintGreenBg
    }

    val displayStatus = when {
        report.statusLabel.contains("sheltered", ignoreCase = true) -> "Safely Sheltered"
        report.statusLabel.contains("assigned", ignoreCase = true) -> "Rescue Assigned"
        else -> "Being Rescued"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.height(112.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(112.dp)
                    .background(statusColor)
            )

            AsyncImage(
                model = report.imageUrl,
                contentDescription = report.animalName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(start = 10.dp)
                    .width(72.dp)
                    .height(72.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(PawCareCoralLight)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .padding(start = 10.dp, top = 9.dp, end = 10.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${report.animalType} · ${report.animalName}",
                            modifier = Modifier.weight(1f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PawCareTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(4.dp))
                        StatusPill(
                            text = displayStatus,
                            textColor = statusColor,
                            backgroundColor = statusBackground
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    ReportInfoLine(
                        icon = Icons.Default.LocationOn,
                        text = report.locationShort
                    )

                    ReportInfoLine(
                        icon = Icons.Default.Check,
                        text = report.reportedAt
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(PawCareBackground)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = report.volunteerName,
                        modifier = Modifier.weight(1f),
                        fontSize = 9.sp,
                        color = PawCareTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (displayStatus == "Safely Sheltered") {
                            "View Archive  ›"
                        } else {
                            "View Tracking  ›"
                        },
                        color = PawCareCoral,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    textColor: Color,
    backgroundColor: Color
) {
    Surface(shape = CircleShape, color = backgroundColor) {
        Text(
            text = text,
            color = textColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun ReportInfoLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PawCareTextSecondary,
            modifier = Modifier.size(12.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            fontSize = 10.sp,
            color = PawCareTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ReportTrackingDetailScreen(
    report: SubmittedReport,
    onContactRescuer: () -> Unit,
    onShareUpdate: () -> Unit,
    modifier: Modifier = Modifier
)
{
    val completed = report.statusLabel.contains("sheltered", ignoreCase = true)

    val steps = listOf(
        "Report Submitted" to "09:15 AM • Photo and GPS pinned via citizen app",
        "Triaged & Reviewed" to "09:18 AM • Verified by Central Dispatch Officer",
        (
                if (completed) "Animal Safely Sheltered" else "Rescue Unit Dispatched"
                ) to (
                if (completed) {
                    "Animal is now safe at the shelter"
                } else {
                    "Rescue unit is on the way"
                }
                )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PawCareBackground)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                horizontal = 18.dp,
                vertical = 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FIELD INCIDENT",
                            color = PawCareTextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Rescue Case #${report.id}",
                            color = PawCareTextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StatusPill(report.statusLabel, MintGreenText, MintGreenBg)
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = report.imageUrl,
                            contentDescription = report.animalName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(82.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PawCareCoralLight)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp)
                        ) {
                            Text(
                                text = "${report.animalType} '${report.animalName}'",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PawCareTextPrimary
                            )
                            Spacer(Modifier.height(5.dp))
                            StatusPill(
                                report.priorityLabel,
                                PawCareCoral,
                                PawCareCoralLight
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "⚠ ${report.conditionLabel}: ${report.notes}",
                                fontSize = 10.sp,
                                color = PawCareCoral
                            )
                        }
                    }
                }
            }

            item {
                DetailInfoCard(title = "REPORTED LOCATION") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = PawCareCoral,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = report.locationShort,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PawCareTextPrimary
                            )
                            Text(
                                text = report.reportedAt,
                                fontSize = 10.sp,
                                color = PawCareTextSecondary
                            )
                        }
                    }
                }
            }

            item {
                DetailInfoCard(title = "FIELD RESPONDER") {
                    Text(
                        text = report.volunteerName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PawCareTextPrimary
                    )
                    Text(
                        text = report.volunteerUnit,
                        fontSize = 11.sp,
                        color = PawCareTextSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${report.volunteerDistance} • ${report.etaText}",
                        fontSize = 10.sp,
                        color = PawCareCoral
                    )
                }
            }

            item {
                DetailInfoCard(title = "RESCUE PROGRESS") {
                    Text(
                        text = if (completed) "Step 3 of 3" else "Step 3 of 5",
                        fontSize = 10.sp,
                        color = PawCareTextSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    steps.forEachIndexed { index, step ->
                        Row(
                            modifier = Modifier.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (index < steps.lastIndex || completed) {
                                    MintGreenBg
                                } else {
                                    PawCareCoralLight
                                },
                                modifier = Modifier.size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = if (index < steps.lastIndex || completed) {
                                            MintGreenText
                                        } else {
                                            PawCareCoral
                                        },
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = step.first,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PawCareTextPrimary
                                )
                                Text(
                                    text = step.second,
                                    fontSize = 10.sp,
                                    color = PawCareTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onContactRescuer,
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = PawCareCoral)
            ) {
                Icon(Icons.Default.Call, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Contact Rescuer ${report.volunteerName}")
            }
            Button(
                onClick = onShareUpdate,
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PawCareBackground,
                    contentColor = PawCareTextPrimary
                )
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Share Live Update")
            }
        }
    }
}

@Composable
private fun DetailInfoCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextSecondary
            )
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}