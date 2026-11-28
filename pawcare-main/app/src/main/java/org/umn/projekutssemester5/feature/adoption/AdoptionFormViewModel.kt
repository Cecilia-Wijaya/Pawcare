package org.umn.projekutssemester5.feature.adoption

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.projekutssemester5.data.models.AnimalInsertPayload
import org.umn.projekutssemester5.data.models.AnimalTagInsertPayload
import org.umn.projekutssemester5.data.remote.SupabaseConfig
import org.umn.projekutssemester5.data.repositories.ImageRepository
import java.util.UUID

class AdoptionFormViewModel(application: Application) : AndroidViewModel(application) {

    private val supabase = SupabaseConfig.client
    private val imageRepository = ImageRepository(bucketName = "adoption-request-images")

    private val _uiState = MutableStateFlow(AdoptionFormUiState())
    val uiState: StateFlow<AdoptionFormUiState> = _uiState.asStateFlow()

    fun resetForm() {
        _uiState.value = AdoptionFormUiState()
    }

    // Step 1: Basic Info Updates
    fun updatePetName(name: String) {
        _uiState.update { it.copy(petName = name) }
    }

    fun selectAnimalType(type: String) {
        _uiState.update { it.copy(animalType = type) }
    }

    fun updateCustomAnimalType(custom: String) {
        _uiState.update { it.copy(customAnimalType = custom) }
    }

    fun updateAge(age: String) {
        _uiState.update { it.copy(age = age) }
    }

    fun updateWeight(weight: String) {
        _uiState.update { it.copy(weight = weight) }
    }

    fun selectGender(gender: String) {
        _uiState.update { it.copy(gender = gender) }
    }

    fun updateColor(color: String) {
        _uiState.update { it.copy(color = color) }
    }

    // Step 2: Photo Updates
    fun onPhotoCaptured(bitmap: Bitmap) {
        _uiState.update {
            it.copy(
                capturedBitmap = bitmap,
                pickedImageUri = null
            )
        }
    }

    fun onPhotoPicked(uri: Uri) {
        _uiState.update {
            it.copy(
                capturedBitmap = null,
                pickedImageUri = uri
            )
        }
    }

    fun removePhoto() {
        _uiState.update {
            it.copy(
                capturedBitmap = null,
                pickedImageUri = null
            )
        }
    }

    // Step 3: Health, Personality, About Updates
    fun toggleVaccinated() {
        _uiState.update { it.copy(isVaccinated = !it.isVaccinated) }
    }

    fun toggleSpayedNeutered() {
        _uiState.update { it.copy(isSpayedNeutered = !it.isSpayedNeutered) }
    }

    fun toggleDewormed() {
        _uiState.update { it.copy(isDewormed = !it.isDewormed) }
    }

    fun updateHealthNotes(notes: String) {
        _uiState.update { it.copy(healthNotes = notes) }
    }

    fun togglePersonality(trait: String) {
        _uiState.update { state ->
            val updated = if (state.selectedPersonalities.contains(trait)) {
                state.selectedPersonalities - trait
            } else {
                state.selectedPersonalities + trait
            }
            state.copy(selectedPersonalities = updated)
        }
    }

    fun updateAbout(about: String) {
        _uiState.update { it.copy(about = about) }
    }

    // Step 4: Contact & Submit
    fun updateOwnerName(name: String) {
        _uiState.update { it.copy(ownerName = name) }
    }

    fun updateContactPhone(phone: String) {
        val filtered = phone.filter { it.isDigit() }.take(14)
        _uiState.update { it.copy(contactPhone = filtered) }
    }

    /**
     * Upload foto (kalau ada) ke bucket adoption-request-images, lalu langsung insert
     * data form ke tbl_animals + tbl_animal_tag (sama pola kayak shelter animal & report).
     */
    fun submitAdoptionForm(onSuccess: () -> Unit) {
        _uiState.update { it.copy(submitAttempted = true) }

        if (!_uiState.value.isContactValid) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }

            try {
                val state = _uiState.value
                val context = getApplication<Application>().applicationContext

                val uploadedImagePath = imageRepository.uploadReportImage(
                    context = context,
                    bitmap = state.capturedBitmap,
                    uri = state.pickedImageUri
                )
                val imageUrl = uploadedImagePath?.let { imageRepository.getImageUrl(it) }

                val currentUserId = supabase.auth.currentUserOrNull()?.id

                // Langsung insert ke tbl_animals supaya muncul di Adoption Feed
                // (tidak ada mekanisme approval admin, jadi langsung tampil).
                val newAnimalId = "OA-${UUID.randomUUID().toString().take(8)}"
                val parsedWeight = Regex("[0-9]+(\\.[0-9]+)?")
                    .find(state.weight)
                    ?.value
                    ?.toDoubleOrNull()
                    ?: 0.0

                val animalPayload = AnimalInsertPayload(
                    animalId = newAnimalId,
                    name = state.petName,
                    species = state.displayAnimalType,
                    breed = state.displayAnimalType,
                    age = state.age,
                    weight = parsedWeight,
                    sex = state.gender,
                    color = state.color,
                    shelterId = null,
                    imageUrl = imageUrl,
                    aboutDescription = state.about,
                    submittedByUserId = currentUserId,
                    ownerName = state.ownerName,
                    ownerPhone = state.contactPhone
                )

                supabase.from("tbl_animals").insert(animalPayload)

                val healthTags = buildList {
                    if (state.isVaccinated) add("Vaccinated")
                    if (state.isSpayedNeutered) add("Spayed/Neutered")
                    if (state.isDewormed) add("Dewormed")
                }
                val animalTagPayloads = buildList {
                    healthTags.forEach { value ->
                        add(AnimalTagInsertPayload(animalId = newAnimalId, tagType = "health", tagValue = value))
                        add(AnimalTagInsertPayload(animalId = newAnimalId, tagType = "feed", tagValue = value))
                    }
                    state.selectedPersonalities.forEach { trait ->
                        add(AnimalTagInsertPayload(animalId = newAnimalId, tagType = "personality", tagValue = trait))
                    }
                }
                if (animalTagPayloads.isNotEmpty()) {
                    supabase.from("tbl_animal_tag").insert(animalTagPayloads)
                }

                AnimalRepository.refreshFromSupabase()

                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        isSubmitted = true
                    )
                }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false) }
                android.util.Log.e("AdoptionFormViewModel", "submitAdoptionForm failed", e)
            }
        }
    }
}
