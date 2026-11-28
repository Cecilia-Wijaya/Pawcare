package org.umn.projekutssemester5.feature.adoption

enum class AnimalSpecies(val displayName: String) {
    ALL("All Pets"),
    CAT("Cats"),
    DOG("Dogs"),
    SMALL_PET("Small Pets")
}

data class Animal(
    val id: String,
    val name: String,
    val species: AnimalSpecies,
    val breed: String,
    val age: String,
    val weight: String,
    val sex: String,
    val color: String,
    val distanceKm: Double,
    val shelterName: String,
    val shelterVerified: Boolean = true,
    val imageUrl: String,
    val statusText: String = "Ready for Adoption",
    val isFavorite: Boolean = false,
    val healthBadges: List<String> = emptyList(),
    val personalityTraits: List<String> = emptyList(),
    val feedBadges: List<String> = emptyList(),
    val aboutDescription: String = "",
    val submittedByUserId: String? = null,
    val ownerName: String? = null,
    val ownerPhone: String? = null
) {
    /** True kalau animal ini berasal dari submission "Open Adoption" user biasa, bukan shelter resmi. */
    val isUserSubmitted: Boolean
        get() = ownerName != null
}
