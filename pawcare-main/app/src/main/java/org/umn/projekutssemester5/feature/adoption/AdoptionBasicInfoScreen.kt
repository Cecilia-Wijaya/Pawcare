package org.umn.projekutssemester5.feature.adoption

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.umn.projekutssemester5.feature.reports.components.ReportPrimaryButton
import org.umn.projekutssemester5.ui.theme.GenderFemaleBg
import org.umn.projekutssemester5.ui.theme.GenderFemaleText
import org.umn.projekutssemester5.ui.theme.GenderMaleBg
import org.umn.projekutssemester5.ui.theme.GenderMaleText
import org.umn.projekutssemester5.ui.theme.PawCareBackground
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary

@Composable
fun AdoptionBasicInfoScreen(
    uiState: AdoptionFormUiState,
    onPetNameChange: (String) -> Unit,
    onAnimalTypeSelect: (String) -> Unit,
    onCustomAnimalTypeChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onGenderSelect: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animalTypes = listOf("Cat", "Dog", "Other")
    val genders = listOf("Male", "Female")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PawCareBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 16.dp, bottom = 24.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Step Indicator
        AdoptionStepIndicator(
            currentStep = 1,
            totalSteps = 3,
            label = "BASIC INFORMATION"
        )

        // Header Title
        Column {
            Text(
                text = "Pet Information",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Enter the complete details of your pet that you want to open for adoption.",
                fontSize = 13.sp,
                color = PawCareTextSecondary,
                lineHeight = 19.sp
            )
        }

        // Card 1: Name & Pet Type
        AdoptionFormCard {
            Text(
                text = "PET NAME & TYPE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareCoral,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Pet Name Field
            OutlinedTextField(
                value = uiState.petName,
                onValueChange = onPetNameChange,
                label = { Text("Pet Name") },
                placeholder = { Text("Example: Mochi, Milo, Luna") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Pets,
                        contentDescription = null,
                        tint = PawCareCoral,
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PawCareCoral,
                    focusedLabelColor = PawCareCoral,
                    unfocusedBorderColor = PawCareBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Select Pet Type",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = PawCareTextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                animalTypes.forEach { type ->
                    val isSelected = uiState.animalType == type
                    val iconEmoji = when (type) {
                        "Cat" -> " "
                        "Dog" -> " "
                        else -> " "
                    }
                    AdoptionSelectablePill(
                        text = "$iconEmoji$type",
                        isSelected = isSelected,
                        onClick = { onAnimalTypeSelect(type) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Text input if "Other" is selected
            AnimatedVisibility(visible = uiState.animalType == "Other") {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = uiState.customAnimalType,
                        onValueChange = onCustomAnimalTypeChange,
                        label = { Text("Specify Pet Type") },
                        placeholder = { Text("Example: Rabbit, Hamster, Bird") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PawCareCoral,
                            focusedLabelColor = PawCareCoral,
                            unfocusedBorderColor = PawCareBorder
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Card 2: Age, Weight, Gender & Color
        AdoptionFormCard {
            Text(
                text = "PHYSICAL CHARACTERISTICS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareCoral,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Age & Weight Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Age
                OutlinedTextField(
                    value = uiState.age,
                    onValueChange = onAgeChange,
                    label = { Text("Age") },
                    placeholder = { Text("2 years / 5 mos") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = PawCareTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PawCareCoral,
                        focusedLabelColor = PawCareCoral,
                        unfocusedBorderColor = PawCareBorder
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )

                // Weight
                OutlinedTextField(
                    value = uiState.weight,
                    onValueChange = onWeightChange,
                    label = { Text("Weight") },
                    placeholder = { Text("4.5 kg") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.FitnessCenter,
                            contentDescription = null,
                            tint = PawCareTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PawCareCoral,
                        focusedLabelColor = PawCareCoral,
                        unfocusedBorderColor = PawCareBorder
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gender
            Text(
                text = "Gender",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = PawCareTextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                genders.forEach { gender ->
                    val isSelected = uiState.gender == gender
                    val symbol = if (gender == "Male") "♂ " else "♀ "
                    val activeBg = if (gender == "Male") GenderMaleBg else GenderFemaleBg
                    val activeText = if (gender == "Male") GenderMaleText else GenderFemaleText

                    AdoptionSelectablePill(
                        text = "$symbol$gender",
                        isSelected = isSelected,
                        selectedBg = activeBg,
                        selectedText = activeText,
                        onClick = { onGenderSelect(gender) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Color / Pattern
            OutlinedTextField(
                value = uiState.color,
                onValueChange = onColorChange,
                label = { Text("Color / Pattern") },
                placeholder = { Text("Example: Calico, Golden Brown, Grey & White") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.ColorLens,
                        contentDescription = null,
                        tint = PawCareTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PawCareCoral,
                    focusedLabelColor = PawCareCoral,
                    unfocusedBorderColor = PawCareBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Continue Button
        ReportPrimaryButton(
            text = "Continue to Photo Upload",
            enabled = uiState.isStep1Valid,
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
