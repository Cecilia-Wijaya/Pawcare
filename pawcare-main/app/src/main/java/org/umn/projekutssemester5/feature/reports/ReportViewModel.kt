package org.umn.projekutssemester5.feature.reports

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel bersama untuk seluruh alur Emergency Report.
 */
class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    fun startNewReport() {
        _uiState.value = ReportUiState()
    }

    fun selectAnimalType(type: String) {
        _uiState.update {
            it.copy(
                selectedAnimalType = type,
                animalLabel = type
            )
        }
    }

    fun selectCondition(condition: String) {
        _uiState.update {
            it.copy(
                selectedCondition = condition,
                conditionLabel = condition
            )
        }
    }

    fun onPhotoCaptured(bitmap: Bitmap) {
        _uiState.update {
            it.copy(
                photoStatus = PhotoStatus.CAPTURED,
                capturedBitmap = bitmap,
                pickedImageUri = null
            )
        }
    }

    fun onPhotoPicked(uri: Uri) {
        _uiState.update {
            it.copy(
                photoStatus = PhotoStatus.CAPTURED,
                capturedBitmap = null,
                pickedImageUri = uri
            )
        }
    }

    fun retakePhoto() {
        _uiState.update {
            it.copy(
                photoStatus = PhotoStatus.EMPTY,
                capturedBitmap = null,
                pickedImageUri = null
            )
        }
    }

    fun updateLocation(
        latitude: Double,
        longitude: Double,
        title: String? = null,
        subtitle: String? = null
    ) {
        _uiState.update {
            it.copy(
                latitude = latitude,
                longitude = longitude,
                locationTitle = title ?: it.locationTitle,
                locationSubtitle = subtitle ?: it.locationSubtitle
            )
        }
    }

    fun onNotesChange(value: String) {
        _uiState.update {
            it.copy(notes = value.take(ReportValidator.NOTES_MAX))
        }
    }

    fun toggleDescriptor(descriptor: String) {
        _uiState.update { state ->
            val current = state.notes

            val newNotes = if (current.contains(descriptor, ignoreCase = true)) {
                tidyNotes(current.replace(descriptor, "", ignoreCase = true))
            } else {
                val appended = if (current.isBlank()) {
                    descriptor
                } else {
                    "${current.trimEnd().trimEnd(',')}, $descriptor"
                }

                if (appended.length > ReportValidator.NOTES_MAX) {
                    current
                } else {
                    appended
                }
            }

            state.copy(notes = newNotes)
        }
    }

    fun toggleFlash() {
        _uiState.update {
            it.copy(flashOn = !it.flashOn)
        }
    }

    private fun tidyNotes(text: String): String =
        text.replace(Regex("(\\s*,\\s*)+"), ", ")
            .trim()
            .trim(',')
            .trim()

    fun onPhoneChange(value: String) {
        _uiState.update {
            it.copy(
                contactPhone = value
                    .filter { character -> character.isDigit() }
                    .take(ReportValidator.PHONE_MAX)
            )
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                contactEmail = value
                    .filterNot { character -> character.isWhitespace() }
                    .take(100)
            )
        }
    }

    fun submitReport() {
        if (_uiState.value.isSubmitting) return

        _uiState.update {
            it.copy(submitAttempted = true)
        }

        val current = _uiState.value

        // Foto belum wajib selama fungsi kamera/galeri belum diaktifkan.
        if (
            current.phoneError != null ||
            current.emailError != null ||
            current.notesError != null
        ) {
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true)
            }

            try {
                val context = getApplication<Application>().applicationContext
                val report = ReportRepository.submitReport(
                    state = _uiState.value,
                    context = context
                )

                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submittedReportId = report.id
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false
                    )
                }
            }
        }
    }

    fun consumeSubmission() {
        _uiState.update {
            it.copy(submittedReportId = null)
        }
    }

    fun saveDraft() {
        ReportRepository.saveDraft(_uiState.value)
    }

    fun simulatePhotoCapture() {
        _uiState.update {
            it.copy(
                photoStatus = PhotoStatus.CAPTURED,
                capturedBitmap = null,
                pickedImageUri = null
            )
        }
    }
}