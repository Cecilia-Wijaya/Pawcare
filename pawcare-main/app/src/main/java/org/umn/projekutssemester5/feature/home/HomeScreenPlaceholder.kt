package org.umn.projekutssemester5.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import io.github.jan.supabase.auth.auth
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import org.umn.projekutssemester5.data.remote.SupabaseConfig
import org.umn.projekutssemester5.feature.adoption.Animal
import org.umn.projekutssemester5.feature.adoption.AnimalRepository
import org.umn.projekutssemester5.ui.theme.MintGreenBg
import org.umn.projekutssemester5.ui.theme.MintGreenText
import org.umn.projekutssemester5.ui.theme.PawCareBackground
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralDark
import org.umn.projekutssemester5.ui.theme.PawCareCoralLight
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary

/** Rapikan username/email jadi "Title Case" buat sapaan, mis. "jundi.muhandis" -> "Jundi Muhandis". */
private fun formatHomeUsername(raw: String): String {
    val words = raw.trim().replace(Regex("[._-]+"), " ").trim()
        .split(Regex("\\s+"))
        .filter(String::isNotBlank)
    return words.joinToString(" ") { word ->
        word.replaceFirstChar { character ->
            if (character.isLowerCase()) character.titlecase() else character.toString()
        }
    }
}

private data class HomeRescue(
    val name: String,
    val distance: String,
    val status: String,
    val imageUrl: String
)

@Composable
fun HomeScreenPlaceholder(
    onReportClick: () -> Unit = {},
    onAdoptClick: () -> Unit = {},
    onAnimalClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var displayName by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val user = SupabaseConfig.client.auth.currentUserOrNull()
        val usernameMeta = user?.userMetadata?.get("username")?.jsonPrimitive?.contentOrNull
            ?.takeIf { it.isNotBlank() }
        val fallbackFromEmail = user?.email?.substringBefore("@")
        displayName = formatHomeUsername(usernameMeta ?: fallbackFromEmail.orEmpty())
    }

    val animals = AnimalRepository.getAllAnimals()
    val rescues = remember(animals.size) {
        listOf(
            HomeRescue(
                name = "Ginger Kitten",
                distance = "0.8 km away",
                status = "On the way",
                imageUrl = animals.getOrNull(0)?.imageUrl.orEmpty()
            ),
            HomeRescue(
                name = "Golden Stray",
                distance = "1.4 km away",
                status = "Reported",
                imageUrl = animals.getOrNull(1)?.imageUrl.orEmpty()
            )
        )
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = PawCareBackground
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 22.dp,
                top = 24.dp,
                end = 22.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Column {
                    Surface(
                        shape = CircleShape,
                        color = MintGreenBg
                    ) {
                        Text(
                            text = "●  All data synced (Online)",
                            color = MintGreenText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = if (displayName.isNotBlank()) "Hi, $displayName 👋" else "Hi there 👋",
                        fontSize = 29.sp,
                        fontWeight = FontWeight.Bold,
                        color = PawCareTextPrimary
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(
                        text = "Every report can make a difference.",
                        fontSize = 16.sp,
                        color = PawCareTextSecondary
                    )
                }
            }

            item {
                ReportCard(onClick = onReportClick)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeading(
                        title = "♡ Nearby Rescues",
                        action = "Live map",
                        onActionClick = onAdoptClick
                    )

                    rescues.forEach { rescue ->
                        RescueCard(
                            rescue = rescue,
                            onClick = onAdoptClick
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeading(
                        title = "♥ Ready for Adoption",
                        action = "Meet them →",
                        onActionClick = onAdoptClick
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(animals.take(5), key = { it.id }) { animal ->
                            HomeAnimalCard(
                                animal = animal,
                                onClick = { onAnimalClick(animal.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = PawCareCoral),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(PawCareCoral, PawCareCoralDark)
                    )
                )
                .padding(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
            )

            Column {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "✦  EMERGENCY ACTION",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "+ Report an Animal",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Found an injured, lost, or stray pet? Rescuers are standing by.",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    contentPadding = PaddingValues(vertical = 9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = PawCareCoralDark
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Pets,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "Start Instant Report",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(
    title: String,
    action: String,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = PawCareTextPrimary
        )

        Spacer(Modifier.weight(1f))

        Text(
            text = action,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = PawCareCoral,
            modifier = Modifier.clickable(onClick = onActionClick)
        )
    }
}

@Composable
private fun RescueCard(
    rescue: HomeRescue,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        color = Color.White,
        border = BorderStroke(1.dp, PawCareBorder)
    ) {
        Row(
            modifier = Modifier.padding(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = rescue.imageUrl,
                contentDescription = rescue.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(PawCareCoralLight)
            )

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rescue.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PawCareTextPrimary
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = PawCareTextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = rescue.distance,
                        fontSize = 10.sp,
                        color = PawCareTextSecondary
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = if (rescue.status == "Reported") {
                    PawCareCoralLight
                } else {
                    Color(0xFFEDE7FF)
                }
            ) {
                Text(
                    text = rescue.status,
                    color = if (rescue.status == "Reported") {
                        PawCareCoralDark
                    } else {
                        Color(0xFF7251B5)
                    },
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeAnimalCard(
    animal: Animal,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(220.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .background(PawCareCoralLight)
            ) {
                AsyncImage(
                    model = animal.imageUrl,
                    contentDescription = animal.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = animal.age,
                        color = PawCareTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                IconButton(
                    onClick = { AnimalRepository.toggleFavorite(animal.id) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .size(34.dp)
                        .background(Color.White.copy(alpha = 0.92f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (animal.isFavorite) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Outlined.FavoriteBorder
                        },
                        contentDescription = "Favorite ${animal.name}",
                        tint = if (animal.isFavorite) PawCareCoral else PawCareTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(Modifier.padding(10.dp)) {
                Text(
                    text = animal.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PawCareTextPrimary
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${animal.age} · ${animal.breed}",
                    fontSize = 10.sp,
                    color = PawCareTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}