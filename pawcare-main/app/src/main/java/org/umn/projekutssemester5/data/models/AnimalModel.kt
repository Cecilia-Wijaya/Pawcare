package org.umn.projekutssemester5.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Representasi baris data dari tbl_shelters di Supabase.
 */
@Serializable
data class ShelterEntity(
    @SerialName("shelter_id")
    val shelterId: Int,

    @SerialName("name")
    val name: String,

    @SerialName("verified")
    val verified: Boolean? = true
)

/**
 * Representasi baris data dari tbl_animals di Supabase.
 */
@Serializable
data class AnimalEntity(
    @SerialName("animal_id")
    val animalId: String,

    @SerialName("name")
    val name: String,

    @SerialName("species")
    val species: String,

    @SerialName("breed")
    val breed: String,

    @SerialName("age")
    val age: String,

    @SerialName("weight")
    val weight: Double,

    @SerialName("sex")
    val sex: String,

    @SerialName("color")
    val color: String,

    @SerialName("distance_km")
    val distanceKm: Double? = 0.0,

    @SerialName("shelter_id")
    val shelterId: Int? = null,

    @SerialName("image_url")
    val imageUrl: String? = null,

    @SerialName("status_text")
    val statusText: String? = "Ready for Adoption",

    @SerialName("is_favorite")
    val isFavorite: Boolean? = false,

    @SerialName("about_description")
    val aboutDescription: String? = null,

    @SerialName("submitted_by_user_id")
    val submittedByUserId: String? = null,

    @SerialName("owner_name")
    val ownerName: String? = null,

    @SerialName("owner_phone")
    val ownerPhone: String? = null
)

/**
 * DTO untuk INSERT animal baru ke tbl_animals, dipakai waktu submission "Open Adoption"
 * (pemilik hewan pribadi) langsung dipublish ke katalog adopsi.
 */
@Serializable
data class AnimalInsertPayload(
    @SerialName("animal_id")
    val animalId: String,

    @SerialName("name")
    val name: String,

    @SerialName("species")
    val species: String,

    @SerialName("breed")
    val breed: String,

    @SerialName("age")
    val age: String,

    @SerialName("weight")
    val weight: Double,

    @SerialName("sex")
    val sex: String,

    @SerialName("color")
    val color: String,

    @SerialName("distance_km")
    val distanceKm: Double = 0.0,

    @SerialName("shelter_id")
    val shelterId: Int? = null,

    @SerialName("image_url")
    val imageUrl: String? = null,

    @SerialName("status_text")
    val statusText: String = "Ready for Adoption",

    @SerialName("is_favorite")
    val isFavorite: Boolean = false,

    @SerialName("about_description")
    val aboutDescription: String,

    @SerialName("submitted_by_user_id")
    val submittedByUserId: String? = null,

    @SerialName("owner_name")
    val ownerName: String? = null,

    @SerialName("owner_phone")
    val ownerPhone: String? = null
)

/**
 * DTO untuk INSERT baris baru ke tbl_animal_tag (tanpa tag_id, auto-generated).
 */
@Serializable
data class AnimalTagInsertPayload(
    @SerialName("animal_id")
    val animalId: String,

    @SerialName("tag_type")
    val tagType: String,

    @SerialName("tag_value")
    val tagValue: String
)

/**
 * DTO parsial untuk update kolom about_description saja di tbl_animals.
 */
@Serializable
data class AboutDescriptionUpdatePayload(
    @SerialName("about_description")
    val aboutDescription: String
)

/**
 * Representasi baris data dari tbl_animal_tag di Supabase.
 * tag_type membedakan kategori: "health", "personality", atau "feed".
 */
@Serializable
data class AnimalTagEntity(
    @SerialName("tag_id")
    val tagId: Int,

    @SerialName("animal_id")
    val animalId: String,

    @SerialName("tag_type")
    val tagType: String,

    @SerialName("tag_value")
    val tagValue: String
)

/**
 * DTO parsial untuk update kolom is_favorite saja di tbl_animals.
 */
@Serializable
data class FavoriteUpdatePayload(
    @SerialName("is_favorite")
    val isFavorite: Boolean
)
