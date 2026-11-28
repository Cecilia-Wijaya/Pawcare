package org.umn.projekutssemester5.feature.adoption

import android.graphics.Bitmap
import android.net.Uri

data class AdoptionFormUiState(
    // Step 1: Basic Info
    val petName: String = "",
    val animalType: String = "Cat", // Cat, Dog, Other
    val customAnimalType: String = "",
    val age: String = "",
    val weight: String = "",
    val gender: String = "Male", // Male, Female
    val color: String = "",

    // Step 2: Photo
    val capturedBitmap: Bitmap? = null,
    val pickedImageUri: Uri? = null,

    // Step 3: Health, Personality, About
    val isVaccinated: Boolean = false,
    val isSpayedNeutered: Boolean = false,
    val isDewormed: Boolean = false,
    val healthNotes: String = "",
    val selectedPersonalities: List<String> = emptyList(),
    val about: String = "",

    // Step 4: Contact & Submission
    val ownerName: String = "",
    val contactPhone: String = "",
    val submitAttempted: Boolean = false,
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false
) {
    val displayAnimalType: String
        get() = if (animalType == "Other" && customAnimalType.isNotBlank()) customAnimalType else animalType

    val hasPhoto: Boolean
        get() = capturedBitmap != null || pickedImageUri != null

    val isStep1Valid: Boolean
        get() = petName.isNotBlank() &&
                age.isNotBlank() &&
                weight.isNotBlank() &&
                color.isNotBlank() &&
                (animalType != "Other" || customAnimalType.isNotBlank())

    val isStep3Valid: Boolean
        get() = about.isNotBlank()

    val isContactValid: Boolean
        get() = ownerName.isNotBlank() &&
                contactPhone.isNotBlank() &&
                contactPhone.all { it.isDigit() } &&
                contactPhone.length in 9..14
}
