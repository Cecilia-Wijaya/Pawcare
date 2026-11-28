package org.umn.projekutssemester5.feature.reports

import android.graphics.Bitmap
import android.net.Uri
import android.util.Patterns

enum class PhotoStatus { EMPTY, CAPTURING, CAPTURED }

/**
 Aturan validasi form.
 */
object ReportValidator {
    const val NOTES_MAX = 250
    const val PHONE_MIN = 9
    const val PHONE_MAX = 13

    fun validatePhone(raw: String): String? = when {
        raw.isBlank() -> "Phone number is required"
        !raw.all { it.isDigit() } -> "Phone number must contain digits only"
        raw.length < PHONE_MIN -> "Phone number is too short (min $PHONE_MIN digits)"
        raw.length > PHONE_MAX -> "Phone number is too long (max $PHONE_MAX digits)"
        else -> null
    }

    fun validateEmail(raw: String): String? = when {
        raw.isBlank() -> null
        !Patterns.EMAIL_ADDRESS.matcher(raw).matches() -> "Enter a valid email address"
        else -> null
    }

    fun validateNotes(raw: String): String? =
        if (raw.length > NOTES_MAX) "Notes cannot exceed $NOTES_MAX characters" else null
}

/**
 * State tunggal untuk seluruh flow report.
 */
data class ReportUiState(
    val selectedAnimalType: String = "Dog / Puppy",
    val selectedCondition: String = "Injured (Priority)",
    val animalLabel: String = "Dog / Puppy",
    val conditionLabel: String = "Injured (Priority)",
    val locationTitle: String = "Jl. Surya Kencana No. 42",
    val locationSubtitle: String = "Taman Kencana, Bogor Tengah",
    val locationAccuracy: String = "Accuracy: ≤3m",
    val latitude: Double = -6.589171,
    val longitude: Double = 106.799144,

    val photoStatus: PhotoStatus = PhotoStatus.EMPTY,
    val flashOn: Boolean = false,

    val notes: String = "",

    val contactPhone: String = "",
    val contactEmail: String = "",
    val submitAttempted: Boolean = false,
    val isSubmitting: Boolean = false,
    val submittedReportId: String? = null,

    val capturedBitmap: Bitmap? = null,
    val pickedImageUri: Uri? = null,
) {
    val phoneError: String? get() = ReportValidator.validatePhone(contactPhone)
    val emailError: String? get() = ReportValidator.validateEmail(contactEmail)
    val notesError: String? get() = ReportValidator.validateNotes(notes)

    val isFormValid: Boolean
        get() = phoneError == null &&
                emailError == null &&
                notesError == null}