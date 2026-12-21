package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SaluDatabase
import com.example.data.repository.SaluRepository
import com.example.model.ExperienceLevel
import com.example.model.LeaderboardEntry
import com.example.model.LeagueStatus
import com.example.model.LearningPath
import com.example.model.ProgressState
import com.example.model.PushPermissionStatus
import com.example.model.ShopItem
import com.example.model.ShopItemType
import com.example.model.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class OnboardingMode {
    REGISTER,
    COMPLETE
}

data class ToastMessage(
    val text: String,
    val isSuccess: Boolean
)

class SaluViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SaluDatabase.getInstance(application)
    private val repository = SaluRepository(
        database = db,
        progressDao = db.progressDao(),
        profileDao = db.profileDao(),
        leagueDao = db.leagueDao()
    )

    val progress: StateFlow<ProgressState> = repository.progressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgressState())

    val profile: StateFlow<UserProfile?> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val leaderboard: StateFlow<List<LeaderboardEntry>> = repository.leaderboardFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leagueStatus: StateFlow<LeagueStatus> = repository.leagueStatusFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LeagueStatus())

    private val _heartCountdownSeconds = MutableStateFlow<Int?>(null)
    val heartCountdownSeconds: StateFlow<Int?> = _heartCountdownSeconds.asStateFlow()

    private val _showAuthModal = MutableStateFlow(false)
    val showAuthModal: StateFlow<Boolean> = _showAuthModal.asStateFlow()

    private val _onboardingMode = MutableStateFlow<OnboardingMode?>(null)
    val onboardingMode: StateFlow<OnboardingMode?> = _onboardingMode.asStateFlow()

    private val _showPushModal = MutableStateFlow(false)
    val showPushModal: StateFlow<Boolean> = _showPushModal.asStateFlow()

    private val _showNoHeartsModal = MutableStateFlow(false)
    val showNoHeartsModal: StateFlow<Boolean> = _showNoHeartsModal.asStateFlow()

    private val _showCategorySheet = MutableStateFlow(false)
    val showCategorySheet: StateFlow<Boolean> = _showCategorySheet.asStateFlow()

    private val _toast = MutableStateFlow<ToastMessage?>(null)
    val toast: StateFlow<ToastMessage?> = _toast.asStateFlow()

    private var promptedPushInSession = false

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }

        // 1-second heart regen ticker
        viewModelScope.launch {
            while (isActive) {
                repository.applyHeartRegenTick()
                _heartCountdownSeconds.value = SaluRepository.secondsUntilNextHeart(progress.value)
                delay(1000L)
            }
        }

        // Prompt incomplete onboarding automatically (e.g. Google login)
        viewModelScope.launch {
            profile.collect { prof ->
                if (prof != null && !prof.onboardingCompleted && _onboardingMode.value == null) {
                    _onboardingMode.value = OnboardingMode.COMPLETE
                }
            }
        }
    }

    fun openAuth() {
        _showAuthModal.value = true
    }

    fun closeAuth() {
        _showAuthModal.value = false
    }

    fun openRegisterOnboarding() {
        _showAuthModal.value = false
        _onboardingMode.value = OnboardingMode.REGISTER
    }

    fun closeOnboarding() {
        _onboardingMode.value = null
    }

    fun openCategorySheet() {
        _showCategorySheet.value = true
    }

    fun closeCategorySheet() {
        _showCategorySheet.value = false
    }

    fun dismissPushModal() {
        _showPushModal.value = false
    }

    fun showToast(text: String, isSuccess: Boolean) {
        viewModelScope.launch {
            _toast.value = ToastMessage(text, isSuccess)
            delay(3500L)
            if (_toast.value?.text == text) {
                _toast.value = null
            }
        }
    }

    fun loseHeart() {
        viewModelScope.launch {
            val remaining = repository.loseHeart()
            if (remaining == 0) _showNoHeartsModal.value = true
        }
    }

    /** True if the user may start this lesson; otherwise shows the "no hearts" sheet. */
    fun canStartLesson(lessonId: String): Boolean {
        val isPro = profile.value?.isPro == true
        val p = progress.value
        val ok = isPro || p.hearts > 0 || p.completedLessons.contains(lessonId)
        if (!ok) _showNoHeartsModal.value = true
        return ok
    }

    fun openNoHeartsModal() {
        _showNoHeartsModal.value = true
    }

    fun closeNoHeartsModal() {
        _showNoHeartsModal.value = false
    }

    fun buyHeartRefill() {
        viewModelScope.launch {
            if (repository.buyHeartRefill()) {
                _showNoHeartsModal.value = false
                showToast("Herzen aufgefüllt! ❤️", true)
            } else {
                showToast("Nicht genug Münzen 🪙", false)
            }
        }
    }

    fun completeLesson(lessonId: String, xpReward: Int) {
        viewModelScope.launch {
            repository.completeLesson(lessonId, xpReward)
            checkPushPromptEligibility()
        }
    }

    fun addTrainingXp(xp: Int) {
        viewModelScope.launch {
            repository.addTrainingXp(xp)
        }
    }

    fun purchaseShopItem(item: ShopItem) {
        viewModelScope.launch {
            val ok = repository.purchaseItem(item)
            if (!ok) {
                showToast("Nicht genug Münzen 🪙", false)
            } else {
                showToast("${item.name} gekauft!", true)
            }
        }
    }

    fun equipShopItem(type: ShopItemType, itemId: String?) {
        viewModelScope.launch {
            repository.equipItem(type, itemId)
        }
    }

    fun signUp(
        email: String,
        displayName: String,
        experienceLevel: ExperienceLevel,
        signupSource: String?
    ) {
        viewModelScope.launch {
            repository.signUp(
                email = email,
                displayName = displayName,
                experienceLevel = experienceLevel,
                learningPath = LearningPath.STANDARD,
                signupSource = signupSource
            )
            _onboardingMode.value = null
            showToast("Willkommen bei SaluLearn, $displayName!", true)
        }
    }

    fun signIn(email: String) {
        viewModelScope.launch {
            repository.signIn(email)
            _showAuthModal.value = false
            showToast("Erfolgreich eingeloggt!", true)
        }
    }

    fun signInWithGoogle() {
        viewModelScope.launch {
            repository.signInWithGoogle()
            _showAuthModal.value = false
        }
    }

    fun completeOnboarding(experienceLevel: ExperienceLevel, signupSource: String?) {
        viewModelScope.launch {
            repository.completeOnboardingForExistingUser(experienceLevel, signupSource)
            _onboardingMode.value = null
        }
    }

    fun updateDisplayName(newName: String) {
        viewModelScope.launch {
            repository.updateDisplayName(newName)
            showToast("Name erfolgreich geändert!", true)
        }
    }

    fun updateAvatarUri(uri: String) {
        viewModelScope.launch {
            repository.updateAvatarUri(uri)
            showToast("Profilbild aktualisiert!", true)
        }
    }

    fun updatePushPermission(granted: Boolean, isLater: Boolean) {
        viewModelScope.launch {
            val status = when {
                isLater -> PushPermissionStatus.LATER
                granted -> PushPermissionStatus.GRANTED
                else -> PushPermissionStatus.DISMISSED
            }
            repository.updatePushStatus(status, progress.value.completedLessons.size)
            _showPushModal.value = false
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            showToast("Abgemeldet", true)
        }
    }

    fun onProUpgradeClicked() {
        // TODO: Integrate Google Play Billing for SaluLearn Pro subscriptions
        showToast("SaluLearn Pro ist demnächst über Google Play verfügbar.", true)
    }

    private fun checkPushPromptEligibility() {
        if (promptedPushInSession) return
        val prof = profile.value ?: return
        if (!prof.onboardingCompleted) return
        val count = progress.value.completedLessons.size
        if (count < 1) return
        val eligible = prof.pushPermissionStatus == PushPermissionStatus.UNASKED ||
            (prof.pushPermissionStatus == PushPermissionStatus.LATER && count - prof.pushPromptLessonCount >= 3)
        if (eligible) {
            promptedPushInSession = true
            _showPushModal.value = true
        }
    }
}
