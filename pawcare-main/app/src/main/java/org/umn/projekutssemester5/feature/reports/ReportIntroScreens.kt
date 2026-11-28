package org.umn.projekutssemester5.feature.reports

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import org.umn.projekutssemester5.feature.reports.components.InfoBanner
import org.umn.projekutssemester5.feature.reports.components.ReportPrimaryButton
import org.umn.projekutssemester5.feature.reports.components.ReportStepIndicator
import org.umn.projekutssemester5.ui.theme.PawCareBackground
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralDark
import org.umn.projekutssemester5.ui.theme.PawCareCoralLight
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary
import org.umn.projekutssemester5.ui.theme.SoftGreenBg
import org.umn.projekutssemester5.ui.theme.SoftGreenText

private val ConditionIconNeutral = Color(0xFF68748B)
private val ConditionIconNeutralBackground = Color(0xFFE5E9F0)

@Composable
fun ReportStartScreen(
    onStartReport: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 20.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ReportStepIndicator(
            currentStep = ReportFlow.STEP_START,
            totalSteps = ReportFlow.TOTAL_STEPS,
            label = ReportFlow.STEP_LABEL
        )

        Column {
            Text(
                text = "Report an Animal in Need",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Help a local shelter responder reach an animal that needs care.",
                fontSize = 14.sp,
                color = PawCareTextSecondary
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFE9DDD0))
        ) {
            AsyncImage(
                model = "https://www.nylabone.com/-/media/project/oneweb/nylabone/images/dog101/10-intelligent-dog-breeds/golden-retriever-tongue-out.jpg?h=430&w=710&hash=7FEB820D235A44B76B271060E03572C7",
                contentDescription = "Dog waiting for help",
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )

            Text(
                text = "Ready for Dispatch",
                color = SoftGreenText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(SoftGreenBg)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.93f))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Pets,
                    contentDescription = null,
                    tint = PawCareCoral,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(7.dp))
                Text(
                    text = "Every report is routed to nearby local shelter responders",
                    color = PawCareTextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = "Report an Animal in Need",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Text(
                text = "Let's help them get the care and safety they need. Takes less than 1 minute.",
                fontSize = 13.sp,
                color = PawCareTextSecondary
            )
        }

        InfoBanner(icon = Icons.Filled.Pets) {
            Text(
                text = "Offline Ready",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Text(
                text = "No connection? You can still submit now. We'll sync when online.",
                fontSize = 12.sp,
                color = SoftGreenText
            )
        }

        ReportPrimaryButton(
            text = "Start Report",
            onClick = onStartReport,
            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
        )

        TextButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Cancel and return to home",
                fontSize = 13.sp,
                color = PawCareTextPrimary
            )
        }
    }
}

@Composable
fun ReportAnimalTypeScreen(
    selectedType: String,
    onTypeSelected: (String) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(
        AnimalTypeOption(
            title = "Cat / Kitten",
            subtitle = "Feline companion",
            icon = Icons.Filled.Pets,
            iconTint = Color(0xFF8964A5),
            iconBackground = Color(0xFFF0E8F6)
        ),
        AnimalTypeOption(
            title = "Dog / Puppy",
            subtitle = "Canine friend",
            icon = Icons.Filled.Pets,
            iconTint = PawCareCoralDark,
            iconBackground = Color(0xFFFFE7E1)
        ),
        AnimalTypeOption(
            title = "Other Animal",
            subtitle = "Bird, rabbit, or other wildlife",
            icon = Icons.Filled.Favorite,
            iconTint = Color(0xFF527E73),
            iconBackground = Color(0xFFE5F2EC)
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 20.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ReportStepIndicator(
            currentStep = ReportFlow.STEP_ANIMAL,
            totalSteps = ReportFlow.TOTAL_STEPS,
            label = ReportFlow.STEP_LABEL
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "What animal did you find?",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Text(
                text = "Select one that best describes the animal.",
                fontSize = 14.sp,
                color = PawCareTextSecondary
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { option ->
                val isSelected = selectedType == option.title

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTypeSelected(option.title) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) Color(0xFFFFF2EF) else Color.White,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) PawCareCoral else PawCareBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(option.iconBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = option.iconTint,
                                modifier = Modifier.size(23.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {
                            Text(
                                text = option.title,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = PawCareTextPrimary
                            )
                            Text(
                                text = option.subtitle,
                                fontSize = 14.sp,
                                color = PawCareTextSecondary
                            )
                        }

                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(PawCareCoral),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE9ECF2))
                            )
                        }
                    }
                }
            }
        }

        InfoBanner(icon = Icons.Filled.Pets) {
            Text(
                text = "Your prompt identification helps our rescue dispatcher prepare species-specific medical gear.",
                fontSize = 12.sp,
                color = SoftGreenText
            )
        }

        ReportPrimaryButton(
            text = "Continue",
            onClick = onContinue,
            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
            enabled = selectedType.isNotBlank()
        )

        Text(
            text = "Saved offline. Auto-syncs when signal recovers.",
            fontSize = 11.sp,
            color = PawCareTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ReportConditionScreen(
    selectedCondition: String,
    onConditionSelected: (String) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(
        ConditionOption(
            value = "Injured (Priority)",
            title = "Injured",
            description = "Bleeding, limp, trauma",
            badge = "High priority alert",
            icon = Icons.Filled.Pets
        ),
        ConditionOption(
            value = "Sick / Lethargic",
            title = "Sick / Lethargic",
            description = "Unresponsive, shivering",
            icon = Icons.Filled.Favorite
        ),
        ConditionOption(
            value = "Weak / Malnourished",
            title = "Weak / Malnourished",
            description = "Severely underweight, frail",
            icon = Icons.Filled.CheckCircle
        ),
        ConditionOption(
            value = "Abandoned / Lost",
            title = "Abandoned / Lost",
            description = "Has collar, confused or crate",
            icon = Icons.Filled.LocationOn
        ),
        ConditionOption(
            value = "Healthy / Stray",
            title = "Healthy / Stray",
            description = "Alert, moving freely",
            icon = Icons.Filled.Pets
        ),
        ConditionOption(
            value = "Not Sure",
            title = "Not Sure",
            description = "Unable to approach safely",
            icon = Icons.Filled.LocationOn
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 20.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ReportStepIndicator(
            currentStep = ReportFlow.STEP_CONDITION,
            totalSteps = ReportFlow.TOTAL_STEPS,
            label = ReportFlow.STEP_LABEL
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "How is the animal?",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Text(
                text = "Choose the most urgent condition observed.",
                fontSize = 14.sp,
                color = PawCareTextSecondary
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            options.chunked(2).forEach { rowOptions ->
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    rowOptions.forEach { option ->
                        val isSelected = selectedCondition == option.value

                        ConditionCard(
                            option = option,
                            selected = isSelected,
                            modifier = Modifier.weight(1f),
                            onClick = { onConditionSelected(option.value) }
                        )
                    }

                    if (rowOptions.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        InfoBanner(
            icon = Icons.Filled.LocationOn,
            containerColor = Color(0xFFDDF7EC),
            iconTint = SoftGreenText
        ) {
            Text(
                text = "Dispatch Route: Riverdale District",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = SoftGreenText
            )
            Text(
                text = "3 vetted partner clinics within 1.8 km",
                fontSize = 11.sp,
                color = SoftGreenText
            )
        }

        ReportPrimaryButton(
            text = "Continue",
            onClick = onContinue,
            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
            enabled = selectedCondition.isNotBlank(),
            containerColor = PawCareCoralDark
        )
    }
}

@Composable
private fun ConditionCard(
    option: ConditionOption,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val iconTint = if (selected) PawCareCoralDark else ConditionIconNeutral
    val iconBackground = if (selected) {
        PawCareCoralLight.copy(alpha = 0.65f)
    } else {
        ConditionIconNeutralBackground
    }

    Surface(
        modifier = modifier
            .height(148.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Color(0xFFFFE6E0) else Color(0xFFF1F2F6),
        border = BorderStroke(
            width = if (selected) 1.dp else 0.dp,
            color = if (selected) PawCareCoral else Color.Transparent
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(iconBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(PawCareCoralDark),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Text(
                text = option.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary,
                lineHeight = 17.sp
            )

            Text(
                text = option.description,
                fontSize = 11.sp,
                color = PawCareTextSecondary,
                lineHeight = 14.sp
            )

            if (selected && option.badge != null) {
                Text(
                    text = option.badge,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PawCareCoralDark,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(PawCareCoralLight)
                        .padding(horizontal = 7.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private data class AnimalTypeOption(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBackground: Color
)

private data class ConditionOption(
    val value: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val badge: String? = null
)