package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RacingCatalog
import com.example.model.CarCustomization
import com.example.model.ContactFormState
import com.example.model.GalleryCategory
import com.example.model.GalleryItem
import com.example.model.LeaderboardEntry
import com.example.model.NeonOption
import com.example.model.PaintFinish
import com.example.model.RacingSection
import com.example.model.RacingTrack
import com.example.model.SpoilerStyle
import com.example.model.Supercar
import com.example.model.SupercarCategory
import com.example.model.WheelStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CarRacingUiState(
    val isLoadingSplash: Boolean = true,
    val loadingProgress: Float = 0f,
    val currentSection: RacingSection = RacingSection.HOME,
    val selectedCarCategory: SupercarCategory = SupercarCategory.ALL,
    val inspectedSupercar: Supercar? = null,
    val activeRaceCar: Supercar = RacingCatalog.supercars.first(),
    val selectedTrack: RacingTrack = RacingCatalog.tracks.first(),
    val customization: CarCustomization = CarCustomization(
        paint = RacingCatalog.paintFinishes.first(),
        wheelStyle = WheelStyle.TURBINE_FORGED,
        neon = NeonOption.ELECTRIC_BLUE,
        spoiler = SpoilerStyle.GT_CARBON_WING,
    ),
    val leaderboard: List<LeaderboardEntry> = RacingCatalog.initialLeaderboard,
    val selectedGalleryCategory: GalleryCategory = GalleryCategory.ALL,
    val lightboxItem: GalleryItem? = null,
    val contactForm: ContactFormState = ContactFormState(),
    val lastRaceScoreEarned: Int? = null,
)

class RacingViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CarRacingUiState())
    val uiState: StateFlow<CarRacingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val steps = 20
            for (i in 1..steps) {
                delay(45L)
                _uiState.update { it.copy(loadingProgress = i / steps.toFloat()) }
            }
            delay(180L)
            _uiState.update { it.copy(isLoadingSplash = false) }
        }
    }

    fun navigateTo(section: RacingSection) {
        _uiState.update { it.copy(currentSection = section) }
    }

    fun selectCarCategory(category: SupercarCategory) {
        _uiState.update { it.copy(selectedCarCategory = category) }
    }

    fun inspectSupercar(car: Supercar?) {
        _uiState.update { it.copy(inspectedSupercar = car) }
    }

    fun selectActiveRaceCar(car: Supercar) {
        _uiState.update { it.copy(activeRaceCar = car, inspectedSupercar = null) }
    }

    fun selectTrack(track: RacingTrack) {
        _uiState.update { it.copy(selectedTrack = track) }
    }

    fun updatePaint(paint: PaintFinish) {
        _uiState.update { it.copy(customization = it.customization.copy(paint = paint)) }
    }

    fun updateWheelStyle(wheelStyle: WheelStyle) {
        _uiState.update { it.copy(customization = it.customization.copy(wheelStyle = wheelStyle)) }
    }

    fun updateNeon(neon: NeonOption) {
        _uiState.update { it.copy(customization = it.customization.copy(neon = neon)) }
    }

    fun updateSpoiler(spoiler: SpoilerStyle) {
        _uiState.update { it.copy(customization = it.customization.copy(spoiler = spoiler)) }
    }

    fun recordRaceScore(pointsEarned: Int, bestLapTime: String) {
        _uiState.update { state ->
            val updated = state.leaderboard.map { entry ->
                if (entry.isUser) {
                    val newPoints = entry.points + pointsEarned
                    entry.copy(
                        points = newPoints,
                        carName = "${state.activeRaceCar.brand} (${state.customization.paint.name})",
                        trackName = state.selectedTrack.name,
                        bestLap = bestLapTime,
                    )
                } else {
                    entry
                }
            }.sortedByDescending { it.points }
                .mapIndexed { index, entry -> entry.copy(rank = index + 1) }

            state.copy(
                leaderboard = updated,
                lastRaceScoreEarned = pointsEarned,
            )
        }
    }

    fun clearRaceScoreBanner() {
        _uiState.update { it.copy(lastRaceScoreEarned = null) }
    }

    fun selectGalleryCategory(category: GalleryCategory) {
        _uiState.update { it.copy(selectedGalleryCategory = category) }
    }

    fun openLightbox(item: GalleryItem?) {
        _uiState.update { it.copy(lightboxItem = item) }
    }

    fun updateContactName(name: String) {
        _uiState.update {
            it.copy(
                contactForm = it.contactForm.copy(
                    name = name,
                    errorMessage = null,
                    submitted = false,
                ),
            )
        }
    }

    fun updateContactEmail(email: String) {
        _uiState.update {
            it.copy(
                contactForm = it.contactForm.copy(
                    email = email,
                    errorMessage = null,
                    submitted = false,
                ),
            )
        }
    }

    fun updateContactMessage(message: String) {
        _uiState.update {
            it.copy(
                contactForm = it.contactForm.copy(
                    message = message,
                    errorMessage = null,
                    submitted = false,
                ),
            )
        }
    }

    fun submitContactForm() {
        val form = _uiState.value.contactForm
        val trimmedName = form.name.trim()
        val trimmedEmail = form.email.trim()
        val trimmedMsg = form.message.trim()

        val error = when {
            trimmedName.length < 2 -> "Please enter your driver name."
            !trimmedEmail.contains("@") || !trimmedEmail.contains(".") -> "Please enter a valid email address."
            trimmedMsg.length < 8 -> "Please enter a message of at least 8 characters."
            else -> null
        }

        if (error != null) {
            _uiState.update { it.copy(contactForm = form.copy(errorMessage = error)) }
        } else {
            _uiState.update {
                it.copy(
                    contactForm = ContactFormState(submitted = true),
                )
            }
        }
    }
}
