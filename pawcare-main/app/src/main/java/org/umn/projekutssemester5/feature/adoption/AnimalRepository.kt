package org.umn.projekutssemester5.feature.adoption

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.umn.projekutssemester5.data.models.AboutDescriptionUpdatePayload
import org.umn.projekutssemester5.data.models.AnimalEntity
import org.umn.projekutssemester5.data.models.AnimalTagEntity
import org.umn.projekutssemester5.data.models.FavoriteUpdatePayload
import org.umn.projekutssemester5.data.models.ShelterEntity
import org.umn.projekutssemester5.data.remote.SupabaseConfig

object AnimalRepository {

    private val supabase = SupabaseConfig.client
    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val animalsList: SnapshotStateList<Animal> = mutableStateListOf()

    fun getAllAnimals(): List<Animal> = animalsList

    fun getAnimalById(id: String): Animal? {
        return animalsList.find { it.id == id } ?: animalsList.firstOrNull()
    }

    /**
     * Mengambil data animal, shelter, dan tag dari Supabase lalu menggabungkannya
     * jadi list Animal yang dipakai tampilan (AdoptionFeedScreen, AnimalDetailScreen).
     */

    //3 query ke 3 tabel beda karna ga otomatis join. 39, 43, 47
    suspend fun refreshFromSupabase() {
        try {
            val animalEntities = supabase.from("tbl_animals")
                .select()
                .decodeList<AnimalEntity>()

            val shelterEntities = supabase.from("tbl_shelters")
                .select()
                .decodeList<ShelterEntity>()

            val tagEntities = supabase.from("tbl_animal_tag")
                .select()
                .decodeList<AnimalTagEntity>()

            val sheltersById = shelterEntities.associateBy { it.shelterId } //ubah list jadi map
            val tagsByAnimalId = tagEntities.groupBy { it.animalId } //di kelompokin berdasarkan animal id

            val mapped = animalEntities.map { entity -> //manual join.
                val shelter = sheltersById[entity.shelterId] //gabungin 3 tabel jadi 1 objek animal
                val tags = tagsByAnimalId[entity.animalId].orEmpty()

                val mappedSpecies = when (entity.species.lowercase().trim()) {
                    "cat", "cats", "kucing" -> AnimalSpecies.CAT
                    "dog", "dogs", "anjing" -> AnimalSpecies.DOG
                    "small_pet", "small pet", "small pets", "rabbit", "kelinci", "hamster" -> AnimalSpecies.SMALL_PET
                    else -> runCatching { AnimalSpecies.valueOf(entity.species.uppercase().trim()) }
                        .getOrDefault(AnimalSpecies.ALL)
                }

                Animal(
                    id = entity.animalId,
                    name = entity.name,
                    species = mappedSpecies,
                    breed = entity.breed,
                    age = entity.age,
                    weight = "${entity.weight} kg",
                    sex = entity.sex,
                    color = entity.color,
                    distanceKm = entity.distanceKm ?: 0.0,
                    shelterName = shelter?.name ?: "Unknown Shelter",
                    shelterVerified = shelter?.verified ?: true,
                    imageUrl = entity.imageUrl
                        ?: "https://images.unsplash.com/photo-1552053831-71594a27632d?auto=format&fit=crop&w=800&q=80",
                    statusText = entity.statusText ?: "Ready for Adoption",
                    isFavorite = entity.isFavorite ?: false,
                    healthBadges = tags.filter { it.tagType == "health" }.map { it.tagValue }, //dari 1 animal tag jadi 3 kategori
                    personalityTraits = tags.filter { it.tagType == "personality" }.map { it.tagValue },
                    feedBadges = tags.filter { it.tagType == "feed" }.map { it.tagValue },
                    aboutDescription = entity.aboutDescription.orEmpty(),
                    submittedByUserId = entity.submittedByUserId,
                    ownerName = entity.ownerName,
                    ownerPhone = entity.ownerPhone
                )
            }

            withContext(Dispatchers.Main) {
                animalsList.clear()
                animalsList.addAll(mapped)
            }
        } catch (e: Exception) {
            // Kalau fetch gagal (mis. tidak ada koneksi), biarkan data yang sudah ada di cache tetap tampil.
        }
    }

    /**
     * Toggle favorite secara optimistic di local state, lalu sinkron ke Supabase di background.
     */
    fun toggleFavorite(animalId: String) {
        val index = animalsList.indexOfFirst { it.id == animalId }
        if (index == -1) return

        val current = animalsList[index]
        val newValue = !current.isFavorite
        animalsList[index] = current.copy(isFavorite = newValue) //update local dulu

        repositoryScope.launch { //coroutine terpisah
            try {
                supabase.from("tbl_animals") //abistu baru di update
                    .update(FavoriteUpdatePayload(isFavorite = newValue)) { //kirim data baru buat update
                        filter {
                            eq("animal_id", animalId)//di update nya berdasarkan is favorite dari animal id
                        }
                    }
            } catch (e: Exception) {
                // Kalau update ke server gagal, state lokal tetap berubah;
                // akan sinkron ulang pas refreshFromSupabase() berikutnya dipanggil.
            }
        }
    }

    /**
     * Update about_description secara optimistic di local state, lalu sinkron ke Supabase.
     * Dipakai oleh pemilik hewan (hasil submission Open Adoption) buat edit deskripsi listingnya.
     */
    fun updateAboutDescription(animalId: String, newDescription: String) {
        val index = animalsList.indexOfFirst { it.id == animalId }
        if (index == -1) return

        animalsList[index] = animalsList[index].copy(aboutDescription = newDescription)

        repositoryScope.launch {
            try {
                supabase.from("tbl_animals")
                    .update(AboutDescriptionUpdatePayload(aboutDescription = newDescription)) {
                        filter {
                            eq("animal_id", animalId)
                        }
                    }
            } catch (e: Exception) {
                // State lokal tetap berubah; akan sinkron ulang pas refresh berikutnya.
            }
        }
    }
}
