package org.umn.projekutssemester5.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.umn.projekutssemester5.navigation.AppDestination
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary

@Composable
fun PawCareBottomNavigation(
    currentDestination: AppDestination,
    onDestinationSelected: (AppDestination) -> Unit,
    isCreateMenuOpen: Boolean = false,
    onToggleCreateMenu: () -> Unit = {},
    onReportClick: () -> Unit = {},
    onAdoptionClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Kartu Popup "Create new" yang melayang di atas tombol tengah
        AnimatedVisibility(
            visible = isCreateMenuOpen,
            enter = fadeIn(animationSpec = tween(180)) +
                    scaleIn(
                        initialScale = 0.82f,
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    ) +
                    slideInVertically(
                        initialOffsetY = { it / 3 },
                        animationSpec = tween(180)
                    ),
            exit = fadeOut(animationSpec = tween(150)) +
                    scaleOut(
                        targetScale = 0.82f,
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    ) +
                    slideOutVertically(
                        targetOffsetY = { it / 3 },
                        animationSpec = tween(150)
                    ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-76).dp)
        ) {
            CreateNewMenuCard(
                onReportClick = onReportClick,
                onAdoptionClick = onAdoptionClick
            )
        }

        // Floating Rounded Navbar surface (Kapsul navigasi 4 tab)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 10.dp,
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home Destination
                NavItem(
                    destination = AppDestination.HOME,
                    isSelected = currentDestination == AppDestination.HOME && !isCreateMenuOpen,
                    onSelect = { onDestinationSelected(AppDestination.HOME) },
                    modifier = Modifier.weight(1f)
                )

                // Reports Destination
                NavItem(
                    destination = AppDestination.REPORTS,
                    isSelected = currentDestination == AppDestination.REPORTS && !isCreateMenuOpen,
                    onSelect = { onDestinationSelected(AppDestination.REPORTS) },
                    modifier = Modifier.weight(1f)
                )

                // Plus Center Button Spacer
                Box(modifier = Modifier.weight(1f))

                // Adopt Destination
                NavItem(
                    destination = AppDestination.ADOPT,
                    isSelected = currentDestination == AppDestination.ADOPT && !isCreateMenuOpen,
                    onSelect = { onDestinationSelected(AppDestination.ADOPT) },
                    modifier = Modifier.weight(1f)
                )

                // Profile Destination
                NavItem(
                    destination = AppDestination.PROFILE,
                    isSelected = currentDestination == AppDestination.PROFILE && !isCreateMenuOpen,
                    onSelect = { onDestinationSelected(AppDestination.PROFILE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Animasi rotasi tombol tengah
        val rotation by animateFloatAsState(
            targetValue = if (isCreateMenuOpen) 45f else 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "fabRotation"
        )

        // Central Floating Button (berubah "+" menjadi "x" ketika diklik)
        Box(
            modifier = Modifier
                .offset(y = (-28).dp)
                .size(56.dp)
                .shadow(elevation = 8.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(PawCareCoral)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = Color.White)
                ) { onToggleCreateMenu() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = if (isCreateMenuOpen) "Close menu" else "Create new",
                tint = Color.White,
                modifier = Modifier
                    .size(30.dp)
                    .graphicsLayer { rotationZ = rotation }
            )
        }
    }
}

@Composable
fun CreateNewMenuCard(
    onReportClick: () -> Unit,
    onAdoptionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        color = Color.White,
        shadowElevation = 14.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 26.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Create new",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4A5568)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(36.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tombol Kiri: Report
                CreateOptionItem(
                    title = "Report",
                    icon = Icons.AutoMirrored.Outlined.Assignment,
                    backgroundColor = Color(0xFFB93C2C),
                    shadowColor = Color(0xFFB93C2C),
                    onClick = onReportClick
                )

                // Tombol Kanan: Adoption
                CreateOptionItem(
                    title = "Adoption",
                    icon = Icons.Outlined.FavoriteBorder,
                    backgroundColor = Color(0xFF1D543F),
                    shadowColor = Color(0xFF1D543F),
                    onClick = onAdoptionClick
                )
            }
        }
    }
}

@Composable
private fun CreateOptionItem(
    title: String,
    icon: ImageVector,
    backgroundColor: Color,
    shadowColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .offset(y = 5.dp)
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                shadowColor.copy(alpha = 0.50f),
                                shadowColor.copy(alpha = 0.18f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        ambientColor = shadowColor,
                        spotColor = shadowColor
                    )
                    .clip(CircleShape)
                    .background(backgroundColor)
                    .border(width = 2.dp, color = Color.White, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A202C)
        )
    }
}

@Composable
private fun NavItem(
    destination: AppDestination,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconColor = if (isSelected) PawCareCoral else PawCareTextSecondary
    val textColor = if (isSelected) PawCareCoral else PawCareTextSecondary
    val iconVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon

    Column(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onSelect)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = iconVector,
            contentDescription = destination.title,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = destination.title,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = textColor
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PawCareBottomNavigationPreview() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF7F8FA))
            .padding(vertical = 30.dp)
    ) {
        PawCareBottomNavigation(
            currentDestination = AppDestination.ADOPT,
            onDestinationSelected = {},
            isCreateMenuOpen = true
        )
    }
}
