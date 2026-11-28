package org.umn.projekutssemester5.feature.adoption

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.tooling.preview.Preview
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
import org.umn.projekutssemester5.ui.theme.SoftGreenBg
import org.umn.projekutssemester5.ui.theme.SoftGreenText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdoptionFeedScreen(
    onAnimalClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(AnimalSpecies.ALL) }
    val allAnimals = remember { AnimalRepository.getAllAnimals() }

    LaunchedEffect(Unit) {
        AnimalRepository.refreshFromSupabase()
    }

    // Filtered list based strictly on search (name & species) and selected category chip
    val filteredAnimals = allAnimals.filter { animal ->
        val matchesCategory = when (selectedCategory) {
            AnimalSpecies.ALL -> true
            else -> animal.species == selectedCategory
        }
        val query = searchQuery.trim()
        val matchesSearch = query.isBlank() ||
                animal.name.contains(query, ignoreCase = true) ||
                animal.species.displayName.contains(query, ignoreCase = true) ||
                animal.species.name.contains(query, ignoreCase = true)

        matchesCategory && matchesSearch
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = PawCareBackground
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Header & Search section spans both columns
            item(span = { GridItemSpan(2) }) {
                Column {
                    // Section Heading
                    Text(
                        text = "Find a Companion",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = PawCareTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Rescued animals ready for a loving, forever home.",
                        fontSize = 14.sp,
                        color = PawCareTextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Search input & Filter Icon Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    "Search by name or species (e.g. Luna, Cat)...",
                                    fontSize = 13.sp,
                                    color = PawCareTextSecondary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = PawCareTextSecondary
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = PawCareCoral,
                                unfocusedBorderColor = PawCareBorder
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.dp, PawCareBorder, CircleShape)
                                .clickable { searchQuery = "" },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Filter",
                                tint = PawCareTextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Category Filter Chips (Scrollable row)
                    CategoryFilterRow(
                        selectedCategory = selectedCategory,
                        onCategorySelect = { selectedCategory = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // Grid Items (Animal Cards)
            if (filteredAnimals.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Pets,
                                contentDescription = null,
                                tint = PawCareTextSecondary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No animals found matching search.",
                                fontSize = 14.sp,
                                color = PawCareTextSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredAnimals, key = { it.id }) { animal ->
                    AnimalCard(
                        animal = animal,
                        onCardClick = { onAnimalClick(animal.id) },
                        onFavoriteClick = { AnimalRepository.toggleFavorite(animal.id) }
                    )
                }
            }

            // Bottom Spacing for Bottom Navigation
            item(span = { GridItemSpan(2) }) {
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }
}

@Composable
private fun CategoryFilterRow(
    selectedCategory: AnimalSpecies,
    onCategorySelect: (AnimalSpecies) -> Unit
) {
    val categories = listOf(
        AnimalSpecies.ALL to "All Pets",
        AnimalSpecies.CAT to "Cats",
        AnimalSpecies.DOG to "Dogs",
        AnimalSpecies.SMALL_PET to "Small Pets"
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { (species, label) ->
            val isSelected = selectedCategory == species
            Surface(
                color = if (isSelected) PawCareCoral else Color.White,
                shape = RoundedCornerShape(20.dp),
                border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, PawCareBorder),
                modifier = Modifier.clickable { onCategorySelect(species) }
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else PawCareTextPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimalCard(
    animal: Animal,
    onCardClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Animal Photo with Status Badge and Heart Favorite Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.1f)
            ) {
                AsyncImage(
                    model = animal.imageUrl,
                    contentDescription = animal.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Top-left Status Chip ("READY TO ADOPT")
                Surface(
                    color = SoftGreenBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.TopStart)
                ) {
                    Text(
                        text = "READY TO ADOPT",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftGreenText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Top-right Favorite Button
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(32.dp)
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f))
                ) {
                    Icon(
                        imageVector = if (animal.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (animal.isFavorite) PawCareCoral else PawCareTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Card Body Details
            Column(
                modifier = Modifier.padding(10.dp)
            ) {
                // Name & Verified Badge & Distance
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = animal.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PawCareTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Verified",
                        tint = SoftGreenText,
                        modifier = Modifier.size(14.dp)
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    if (animal.distanceKm > 0.0) {
                        Text(
                            text = "${animal.distanceKm} km away",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PawCareCoral
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Age & Breed/Sex
                Text(
                    text = "${animal.age} • ${animal.sex} ${animal.color}",
                    fontSize = 11.sp,
                    color = PawCareTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Location / Shelter
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = PawCareTextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = animal.shelterName,
                        fontSize = 10.sp,
                        color = PawCareTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Feed Badges (Vaccinated, Spayed, etc.)
                if (animal.feedBadges.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        animal.feedBadges.take(3).forEach { badgeText ->
                            Surface(
                                color = SoftGreenBg,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "✓ $badgeText",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = SoftGreenText,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Action Button "Meet [Name]"
                Button(
                    onClick = onCardClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PawCareCoral),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Meet ${animal.name}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdoptionFeedScreenPreview() {
    AdoptionFeedScreen(onAnimalClick = {})
}
