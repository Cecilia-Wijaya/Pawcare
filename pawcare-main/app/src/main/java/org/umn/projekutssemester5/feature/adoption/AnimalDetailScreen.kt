package org.umn.projekutssemester5.feature.adoption

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import io.github.jan.supabase.auth.auth
import org.umn.projekutssemester5.data.remote.SupabaseConfig
import org.umn.projekutssemester5.ui.theme.GenderFemaleBg
import org.umn.projekutssemester5.ui.theme.GenderFemaleText
import org.umn.projekutssemester5.ui.theme.GenderMaleBg
import org.umn.projekutssemester5.ui.theme.GenderMaleText
import org.umn.projekutssemester5.ui.theme.PawCareBackground
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary
import org.umn.projekutssemester5.ui.theme.SoftGreenBg
import org.umn.projekutssemester5.ui.theme.SoftGreenText


@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun AnimalDetailScreen(
    animalId: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val animal = remember(animalId) { AnimalRepository.getAnimalById(animalId) } ?: return
    var isFavorite by remember { mutableStateOf(animal.isFavorite) }

    val currentUserId = remember { SupabaseConfig.client.auth.currentUserOrNull()?.id }
    val isOwner = animal.submittedByUserId != null && animal.submittedByUserId == currentUserId

    var showEditDialog by remember { mutableStateOf(false) }
    var editedDescription by remember(animal.id) { mutableStateOf(animal.aboutDescription) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // LAYER 1: Static Hero Image Background (Fixed at top)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .align(Alignment.TopCenter)
        ) {
            AsyncImage(
                model = animal.imageUrl,
                contentDescription = animal.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // LAYER 2: Scrollable Expandable Detail Content Card
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            // Transparent top spacer to reveal static hero image initially
            item {
                Spacer(modifier = Modifier.height(230.dp))
            }

            // Sticky Header: Top Drag Indicator Handle & Title Card
            // Docks at the top so handle never passes through or vanishes
            stickyHeader {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = Color.White,
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, start = 20.dp, end = 20.dp, bottom = 12.dp)
                    ) {
                        // Top Drag Indicator Handle
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(PawCareBorder)
                                .align(Alignment.CenterHorizontally)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Animal Name, Gender Pill, and ID Number
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = animal.name,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = PawCareTextPrimary
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            // Gender Badge Pill
                            val isFemale = animal.sex.equals("Female", ignoreCase = true)
                            Surface(
                                color = if (isFemale) GenderFemaleBg else GenderMaleBg,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = if (isFemale) "♀" else "♂",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFemale) GenderFemaleText else GenderMaleText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            // ID Badge
                            Surface(
                                color = PawCareBackground,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "ID #${animal.id}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PawCareTextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "${animal.breed} • ${animal.age} old",
                            fontSize = 15.sp,
                            color = PawCareTextSecondary
                        )
                    }
                }
            }

            // Scrollable Inner Detail Content
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        // Quick Attributes Grid (Age, Weight, Sex, Color)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AttributeBox("Age", animal.age.replace("years", "yrs"), modifier = Modifier.weight(1f))
                            AttributeBox("Weight", animal.weight, modifier = Modifier.weight(1f))
                            AttributeBox("Sex", animal.sex, modifier = Modifier.weight(1f))
                            AttributeBox("Color", animal.color, modifier = Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Health & Medical Section
                        Text(
                            text = "Health & Medical",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PawCareTextPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            animal.healthBadges.forEach { badge ->
                                BadgePill(text = "✓ $badge", containerColor = SoftGreenBg, textColor = SoftGreenText)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Personality Traits Section
                        Text(
                            text = "Personality Traits",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PawCareTextPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            animal.personalityTraits.forEach { trait ->
                                BadgePill(text = trait, containerColor = PawCareBackground, textColor = PawCareTextPrimary)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // About Description Section
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PawCareBackground)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "About ${animal.name}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PawCareTextPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = editedDescription,
                                    fontSize = 14.sp,
                                    color = PawCareTextSecondary,
                                    lineHeight = 20.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Owner Contact Card - nama & no. telp pemilik (hasil submission Open Adoption),
                        // atau random (deterministic berdasarkan id) buat animal lama yang belum ada data owner-nya.
                        val (displayOwnerName, displayOwnerPhone) = remember(animal.id) {
                            ownerContactFor(animal)
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PawCareBackground)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(SoftGreenBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Owner",
                                        tint = SoftGreenText,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = displayOwnerName,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PawCareTextPrimary
                                    )
                                    Text(
                                        text = displayOwnerPhone,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = SoftGreenText
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(100.dp))
                    }
                }
            }
        }

        // Floating Heart Favorite Button
        IconButton(
            onClick = {
                isFavorite = !isFavorite
                AnimalRepository.toggleFavorite(animal.id)
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.9f))
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (isFavorite) PawCareCoral else PawCareTextSecondary
            )
        }

        // LAYER 3: Fixed Bottom Action Bar (Chat + Adopt Button)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speech bubble Chat Button
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PawCareBackground)
                        .border(1.dp, PawCareBorder, RoundedCornerShape(16.dp))
                        .clickable {
                            Toast.makeText(context, "Opening chat with shelter for ${animal.name}...", Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Chat,
                        contentDescription = "Chat",
                        tint = PawCareTextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Adopt Button (atau Edit Description kalau ini listing milik user yang login)
                Button(
                    onClick = {
                        if (isOwner) {
                            editedDescription = animal.aboutDescription
                            showEditDialog = true
                        } else {
                            Toast.makeText(context, "Adoption request sent for ${animal.name}! Shelter will contact you shortly.", Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PawCareCoral)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isOwner) "Edit Description" else "Adopt ${animal.name}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (showEditDialog) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                title = { Text("Edit Description") },
                text = {
                    OutlinedTextField(
                        value = editedDescription,
                        onValueChange = { editedDescription = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 6
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        AnimalRepository.updateAboutDescription(animal.id, editedDescription)
                        showEditDialog = false
                        Toast.makeText(context, "Description updated.", Toast.LENGTH_SHORT).show()
                    }) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

private val randomOwnerFirstNames = listOf(
    "Sarah", "Michael", "Dewi", "Budi", "Rina", "Andi", "Clara", "Fajar", "Siti", "Reza"
)
private val randomOwnerLastNames = listOf(
    "Wijaya", "Santoso", "Pratama", "Lestari", "Putri", "Kusuma", "Hartono", "Saputra"
)

/**
 * Nama & no. telp owner buat ditampilkan di card kontak. Kalau animal.ownerName sudah ada
 * (hasil submission Open Adoption beneran), pakai itu. Kalau belum (animal lama/seed shelter),
 * generate random tapi deterministic (seed dari animal.id) biar konsisten tiap dibuka.
 */
private fun ownerContactFor(animal: Animal): Pair<String, String> {
    if (animal.ownerName != null && animal.ownerPhone != null) {
        return animal.ownerName to animal.ownerPhone
    }

    val random = kotlin.random.Random(animal.id.hashCode())
    val name = "${randomOwnerFirstNames.random(random)} ${randomOwnerLastNames.random(random)}"
    val phone = "08${(10..99).random(random)}-${(1000..9999).random(random)}-${(1000..9999).random(random)}"
    return name to phone
}

@Composable
private fun AttributeBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = PawCareBackground,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                color = PawCareTextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
        }
    }
}

@Composable
private fun BadgePill(
    text: String,
    containerColor: Color,
    textColor: Color
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AnimalDetailScreenPreview() {
    AnimalDetailScreen(
        animalId = "R-4092",
        onBackClick = {}
    )
}
