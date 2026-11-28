package org.umn.projekutssemester5.navigation

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.umn.projekutssemester5.feature.adoption.AdoptionBasicInfoScreen
import org.umn.projekutssemester5.feature.adoption.AdoptionDetailsScreen
import org.umn.projekutssemester5.feature.adoption.AdoptionFeedScreen
import org.umn.projekutssemester5.feature.adoption.AdoptionFormViewModel
import org.umn.projekutssemester5.feature.adoption.AdoptionPhotoScreen
import org.umn.projekutssemester5.feature.adoption.AdoptionReviewScreen
import org.umn.projekutssemester5.feature.adoption.AdoptionRoutes
import org.umn.projekutssemester5.feature.adoption.AdoptionSuccessScreen
import org.umn.projekutssemester5.feature.adoption.AnimalDetailScreen
import org.umn.projekutssemester5.feature.auth.LoginScreen
import org.umn.projekutssemester5.feature.auth.SplashScreen
import org.umn.projekutssemester5.feature.home.HomeScreenPlaceholder
import org.umn.projekutssemester5.feature.profile.ProfileScreenPlaceholder
import org.umn.projekutssemester5.feature.profile.AccountSettingsScreen
import org.umn.projekutssemester5.feature.profile.EditProfileScreen
import org.umn.projekutssemester5.feature.profile.NotificationPreferencesScreen
import org.umn.projekutssemester5.feature.reports.FieldNotesScreen
import org.umn.projekutssemester5.feature.reports.MyReportsScreen
import org.umn.projekutssemester5.feature.reports.ReportAnimalTypeScreen
import org.umn.projekutssemester5.feature.reports.ReportConditionScreen
import org.umn.projekutssemester5.feature.reports.ReportRepository
import org.umn.projekutssemester5.feature.reports.ReportRoutes
import org.umn.projekutssemester5.feature.reports.ReportSentScreen
import org.umn.projekutssemester5.feature.reports.ReportStartScreen
import org.umn.projekutssemester5.feature.reports.ReportTrackingDetailScreen
import org.umn.projekutssemester5.feature.reports.ReportViewModel
import org.umn.projekutssemester5.feature.reports.ReviewReportScreen
import org.umn.projekutssemester5.feature.reports.TakePhotoScreen
import org.umn.projekutssemester5.ui.components.PawCareBottomNavigation
import org.umn.projekutssemester5.ui.components.PawCareHeader
import org.umn.projekutssemester5.ui.theme.PawCareBackground

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isAuthRoute = currentRoute == null ||
        currentRoute == "splash" ||
        currentRoute == "login"

    var isCreateMenuOpen by remember { mutableStateOf(false) }

    BackHandler(enabled = isCreateMenuOpen) {
        isCreateMenuOpen = false
    }

    val reportViewModel: ReportViewModel = viewModel()
    val adoptionViewModel: AdoptionFormViewModel = viewModel()
    val currentDestination = AppDestination.fromRoute(currentRoute)

    val isDetailScreen = currentRoute?.startsWith("animalDetail") == true
    val isReportDetail = currentRoute?.startsWith("reportDetail") == true
    val isReportFlow = ReportRoutes.isReportFlow(currentRoute)
    val isSentScreen = ReportRoutes.isSentScreen(currentRoute)
    val isAdoptionForm = AdoptionRoutes.isAdoptionFlow(currentRoute)
    val isProfileSubscreen = currentRoute == "profile/edit" ||
        currentRoute == "profile/notifications" ||
        currentRoute == "profile/account"

    val headerSubtitle = when {
        isReportDetail -> "Report Detail / Tracking"
        currentRoute?.startsWith("home") == true -> "Home Dashboard"
        currentRoute?.startsWith("reports") == true -> "My Reports"
        isReportFlow -> "New Report"
        isAdoptionForm -> "Open Adoption"
        currentRoute?.startsWith("adopt") == true -> "Adoption Feed"
        currentRoute?.startsWith("profile") == true -> "User Profile"
        else -> "Adoption Feed"
    }

    val headerTitle = when {
        isReportDetail -> "Report Detail"
        isDetailScreen -> "Animal Detail"
        isReportFlow -> "Emergency Report"
        isAdoptionForm -> "Open Adoption"
        else -> "PawCare"
    }

    val exitReportTo: (AppDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(AppDestination.HOME.route) {
                saveState = false
            }
            launchSingleTop = true
            restoreState = false
        }
    }

    Scaffold(
        containerColor = PawCareBackground,
        topBar = {
            if (!isAuthRoute) {
                PawCareHeader(
                    title = headerTitle,
                    subtitle = headerSubtitle,
                    showBackButton = isDetailScreen || isReportDetail || isReportFlow ||
                        isAdoptionForm || isProfileSubscreen,
                    onBackClick = {
                        if (isSentScreen) {
                            exitReportTo(AppDestination.HOME)
                        } else {
                            navController.popBackStack()
                        }
                    },
                    onNotificationClick = {
                        Toast.makeText(context, "Notifications clicked", Toast.LENGTH_SHORT).show()
                    },
                    onProfileClick = {
                        if (currentRoute != AppDestination.PROFILE.route) {
                            navController.navigate(AppDestination.PROFILE.route) {
                                popUpTo(AppDestination.HOME.route) {
                                    saveState = !isReportFlow
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (!isAuthRoute && !isDetailScreen && !isReportDetail && !isReportFlow &&
                !isAdoptionForm && !isProfileSubscreen
            ) {
                PawCareBottomNavigation(
                    currentDestination = currentDestination,
                    isCreateMenuOpen = isCreateMenuOpen,
                    onToggleCreateMenu = { isCreateMenuOpen = !isCreateMenuOpen },
                    onReportClick = {
                        isCreateMenuOpen = false
                        reportViewModel.startNewReport()
                        navController.navigate(ReportRoutes.START)
                    },
                    onAdoptionClick = {
                        isCreateMenuOpen = false
                        adoptionViewModel.resetForm()
                        navController.navigate(AdoptionRoutes.START)
                    },
                    onDestinationSelected = { destination ->
                        isCreateMenuOpen = false
                        if (destination == AppDestination.PLUS) {
                            isCreateMenuOpen = true
                        } else if (destination == AppDestination.HOME) {
                            navController.popBackStack(
                                AppDestination.HOME.route,
                                inclusive = false
                            )
                        } else if (currentRoute != destination.route) {
                            navController.navigate(destination.route) {
                                popUpTo(AppDestination.HOME.route) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            NavHost(
                navController = navController,
                startDestination = "splash"
            ) {
                composable("splash") {
                    SplashScreen(
                        onFinished = { hasActiveSession ->
                            val destination = if (hasActiveSession) {
                                AppDestination.HOME.route
                            } else {
                                "login"
                            }
                            navController.navigate(destination) {
                                popUpTo("splash") { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable("login") {
                    LoginScreen(
                        onAuthenticated = {
                            navController.navigate(AppDestination.HOME.route) {
                                popUpTo("login") { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(AppDestination.HOME.route) {
                    HomeScreenPlaceholder(
                        onReportClick = {
                            navController.navigate(AppDestination.PLUS.route)
                        },
                        onAdoptClick = {
                            navController.navigate(AppDestination.ADOPT.route) {
                                launchSingleTop = true
                            }
                        },
                        onAnimalClick = { animalId ->
                            navController.navigate("animalDetail/$animalId")
                        }
                    )
                }

                composable(AppDestination.REPORTS.route) {
                    MyReportsScreen(
                        onReportClick = { reportId ->
                            navController.navigate("reportDetail/$reportId")
                        }
                    )
                }

                composable(
                    route = "reportDetail/{reportId}",
                    arguments = listOf(
                        navArgument("reportId") { type = NavType.StringType }
                    )
                ) { entry ->
                    val reportId = entry.arguments?.getString("reportId").orEmpty()

                    ReportTrackingDetailScreen(
                        report = ReportRepository.getReport(reportId),
                        onContactRescuer = {
                            Toast.makeText(context, "Contacting rescue team...", Toast.LENGTH_SHORT)
                                .show()
                        },
                        onShareUpdate = {
                            Toast.makeText(context, "Live update shared", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                composable(AppDestination.PLUS.route) {
                    ReportStartScreen(
                        onStartReport = {
                            reportViewModel.startNewReport()
                            navController.navigate(ReportRoutes.ANIMAL)
                        },
                        onCancel = {
                            exitReportTo(AppDestination.HOME)
                        }
                    )
                }

                composable(ReportRoutes.ANIMAL) {
                    val state by reportViewModel.uiState.collectAsState()

                    ReportAnimalTypeScreen(
                        selectedType = state.selectedAnimalType,
                        onTypeSelected = reportViewModel::selectAnimalType,
                        onContinue = {
                            navController.navigate(ReportRoutes.CONDITION)
                        }
                    )
                }

                composable(ReportRoutes.CONDITION) {
                    val state by reportViewModel.uiState.collectAsState()

                    ReportConditionScreen(
                        selectedCondition = state.selectedCondition,
                        onConditionSelected = reportViewModel::selectCondition,
                        onContinue = {
                            navController.navigate(ReportRoutes.PHOTO)
                        }
                    )
                }

                composable(ReportRoutes.PHOTO) {
                    val state by reportViewModel.uiState.collectAsState()

                    TakePhotoScreen(
                        uiState = state,
                        onCapturePhoto = reportViewModel::onPhotoCaptured,
                        onPickPhoto = reportViewModel::onPhotoPicked,
                        onRetake = reportViewModel::retakePhoto,
                        onUsePhoto = {
                            navController.navigate(ReportRoutes.NOTES)
                        },
                        onToggleFlash = reportViewModel::toggleFlash
                    )
                }

                composable(ReportRoutes.NOTES) {
                    val state by reportViewModel.uiState.collectAsState()

                    FieldNotesScreen(
                        uiState = state,
                        descriptors = ReportRepository.quickDescriptors,
                        onNotesChange = reportViewModel::onNotesChange,
                        onToggleDescriptor = reportViewModel::toggleDescriptor,
                        onContinue = {
                            navController.navigate(ReportRoutes.REVIEW)
                        },
                        onSkip = {
                            navController.navigate(ReportRoutes.REVIEW)
                        }
                    )
                }



                    composable(ReportRoutes.REVIEW) {
                        val state by reportViewModel.uiState.collectAsState()

                        ReviewReportScreen(
                            uiState = state,
                            onEditPhoto = {
                                navController.popBackStack(ReportRoutes.PHOTO, false)
                            },
                            onEditCondition = {
                                navController.popBackStack(ReportRoutes.CONDITION, false)
                            },
                            onEditNotes = {
                                navController.popBackStack(ReportRoutes.NOTES, false)
                            },
                            onPhoneChange = reportViewModel::onPhoneChange,
                            onEmailChange = reportViewModel::onEmailChange,
                            onLocationChange = reportViewModel::updateLocation,
                            onSubmit = reportViewModel::submitReport,
                            onSaveDraft = {
                                reportViewModel.saveDraft()
                                Toast.makeText(context, "Draft saved", Toast.LENGTH_SHORT).show()
                                exitReportTo(AppDestination.HOME)
                            },
                            onReportSubmitted = { reportId ->
                                navController.navigate(ReportRoutes.sent(reportId)) {
                                    popUpTo(ReportRoutes.START) { inclusive = true }
                                }
                            },
                            onSubmissionHandled = reportViewModel::consumeSubmission
                        )
                    }

                    composable(
                        route = ReportRoutes.SENT,
                        arguments = listOf(
                            navArgument(ReportRoutes.ARG_REPORT_ID) { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val reportId =
                            backStackEntry.arguments?.getString(ReportRoutes.ARG_REPORT_ID)
                                .orEmpty()

                        ReportSentScreen(
                            report = ReportRepository.getReport(reportId),
                            onTrackReport = {
                                exitReportTo(AppDestination.REPORTS)
                            },
                            onBackToHome = {
                                exitReportTo(AppDestination.HOME)
                            }
                        )
                    }

                    composable(AppDestination.ADOPT.route) {
                        AdoptionFeedScreen(
                            onAnimalClick = { animalId ->
                                navController.navigate("animalDetail/$animalId")
                            }
                        )
                    }

                    composable(
                        route = "animalDetail/{animalId}",
                        arguments = listOf(
                            navArgument("animalId") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val animalId = backStackEntry.arguments?.getString("animalId") ?: "R-4092"

                        AnimalDetailScreen(
                            animalId = animalId,
                            onBackClick = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(AppDestination.PROFILE.route) {
                        ProfileScreenPlaceholder(
                            onReportsClick = {
                                navController.navigate(AppDestination.REPORTS.route) {
                                    launchSingleTop = true
                                }
                            },
                            onAdoptionClick = {
                                navController.navigate(AppDestination.ADOPT.route) {
                                    launchSingleTop = true
                                }
                            },
                            onEditProfileClick = {
                                navController.navigate("profile/edit")
                            },
                            onNotificationsClick = {
                                navController.navigate("profile/notifications")
                            },
                            onAccountSettingsClick = {
                                navController.navigate("profile/account")
                            }
                        )
                    }

                    composable("profile/edit") {
                        EditProfileScreen(
                            onSaved = { _, _, _ ->
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("profile/notifications") {
                        NotificationPreferencesScreen()
                    }

                    composable("profile/account") {
                        AccountSettingsScreen(
                            onLoggedOut = {
                                navController.navigate("login") {
                                    popUpTo(AppDestination.HOME.route) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable("adopt/form") {
                        val state by adoptionViewModel.uiState.collectAsState()
                        AdoptionBasicInfoScreen(
                            uiState = state,
                            onPetNameChange = adoptionViewModel::updatePetName,
                            onAnimalTypeSelect = adoptionViewModel::selectAnimalType,
                            onCustomAnimalTypeChange = adoptionViewModel::updateCustomAnimalType,
                            onAgeChange = adoptionViewModel::updateAge,
                            onWeightChange = adoptionViewModel::updateWeight,
                            onGenderSelect = adoptionViewModel::selectGender,
                            onColorChange = adoptionViewModel::updateColor,
                            onContinue = {
                                navController.navigate(AdoptionRoutes.PHOTO)
                            }
                        )
                    }

                    // BASIC_INFO alias so popBackStack(AdoptionRoutes.BASIC_INFO) works from Review
                    composable(AdoptionRoutes.BASIC_INFO) {
                        val state by adoptionViewModel.uiState.collectAsState()
                        AdoptionBasicInfoScreen(
                            uiState = state,
                            onPetNameChange = adoptionViewModel::updatePetName,
                            onAnimalTypeSelect = adoptionViewModel::selectAnimalType,
                            onCustomAnimalTypeChange = adoptionViewModel::updateCustomAnimalType,
                            onAgeChange = adoptionViewModel::updateAge,
                            onWeightChange = adoptionViewModel::updateWeight,
                            onGenderSelect = adoptionViewModel::selectGender,
                            onColorChange = adoptionViewModel::updateColor,
                            onContinue = {
                                navController.navigate(AdoptionRoutes.PHOTO)
                            }
                        )
                    }

                    composable(AdoptionRoutes.PHOTO) {
                        val state by adoptionViewModel.uiState.collectAsState()
                        AdoptionPhotoScreen(
                            uiState = state,
                            onPhotoCaptured = adoptionViewModel::onPhotoCaptured,
                            onPhotoPicked = adoptionViewModel::onPhotoPicked,
                            onRemovePhoto = adoptionViewModel::removePhoto,
                            onContinue = {
                                navController.navigate(AdoptionRoutes.DETAILS)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AdoptionRoutes.DETAILS) {
                        val state by adoptionViewModel.uiState.collectAsState()
                        AdoptionDetailsScreen(
                            uiState = state,
                            onToggleVaccinated = adoptionViewModel::toggleVaccinated,
                            onToggleSpayedNeutered = adoptionViewModel::toggleSpayedNeutered,
                            onToggleDewormed = adoptionViewModel::toggleDewormed,
                            onHealthNotesChange = adoptionViewModel::updateHealthNotes,
                            onTogglePersonality = adoptionViewModel::togglePersonality,
                            onAboutChange = adoptionViewModel::updateAbout,
                            onContinue = {
                                navController.navigate(AdoptionRoutes.REVIEW)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AdoptionRoutes.REVIEW) {
                        val state by adoptionViewModel.uiState.collectAsState()
                        AdoptionReviewScreen(
                            uiState = state,
                            onOwnerNameChange = adoptionViewModel::updateOwnerName,
                            onContactPhoneChange = adoptionViewModel::updateContactPhone,
                            onEditBasicInfo = {
                                navController.popBackStack(AdoptionRoutes.BASIC_INFO, false)
                            },
                            onEditPhoto = {
                                navController.popBackStack(AdoptionRoutes.PHOTO, false)
                            },
                            onEditDetails = {
                                navController.popBackStack(AdoptionRoutes.DETAILS, false)
                            },
                            onSubmit = {
                                adoptionViewModel.submitAdoptionForm {
                                    navController.navigate(AdoptionRoutes.SUCCESS) {
                                        popUpTo(AdoptionRoutes.START) { inclusive = true }
                                    }
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AdoptionRoutes.SUCCESS) {
                        val state by adoptionViewModel.uiState.collectAsState()
                        AdoptionSuccessScreen(
                            petName = state.petName,
                            ownerName = state.ownerName,
                            onBackToHome = {
                                adoptionViewModel.resetForm()
                                navController.navigate(AppDestination.HOME.route) {
                                    popUpTo(AppDestination.HOME.route) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            onViewAdoptionFeed = {
                                adoptionViewModel.resetForm()
                                navController.navigate(AppDestination.ADOPT.route) {
                                    popUpTo(AppDestination.HOME.route) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                }

                // Dimmed Scrim overlay when create menu is open
                AnimatedVisibility(
                    visible = isCreateMenuOpen,
                    enter = fadeIn(animationSpec = tween(180)),
                    exit = fadeOut(animationSpec = tween(150))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                isCreateMenuOpen = false
                            }
                    )
                }
            }
        }
    }
