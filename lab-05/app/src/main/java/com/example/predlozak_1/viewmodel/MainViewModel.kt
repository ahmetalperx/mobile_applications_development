package com.example.predlozak_1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.predlozak_1.model.UserData
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class MainViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val idealBmi = 21.7f

    private val _heightCm = MutableStateFlow(191)
    val heightCm: StateFlow<Int> = _heightCm.asStateFlow()

    private val _weightKg = MutableStateFlow(100f)
    val weightKg: StateFlow<Float> = _weightKg.asStateFlow()

    private val _status = MutableStateFlow("")
    val status: StateFlow<String> = _status.asStateFlow()

    private val _bmiText = MutableStateFlow("")
    val bmiText: StateFlow<String> = _bmiText.asStateFlow()

    private val _analysisResult = MutableStateFlow("")
    val analysisResult: StateFlow<String> = _analysisResult.asStateFlow()

    private val _isCalculating = MutableStateFlow(false)
    val isCalculating: StateFlow<Boolean> = _isCalculating.asStateFlow()

    private val _hasProgress = MutableStateFlow(false)
    val hasProgress: StateFlow<Boolean> = _hasProgress.asStateFlow()

    private val _progressValue = MutableStateFlow(0f)
    val progressValue: StateFlow<Float> = _progressValue.asStateFlow()

    private val _progressLabel = MutableStateFlow("")
    val progressLabel: StateFlow<String> = _progressLabel.asStateFlow()

    init {
        loadInitialData()
    }

    fun currentBmi(): Float {
        val heightMeters = _heightCm.value / 100f
        return if (heightMeters > 0f) _weightKg.value / (heightMeters * heightMeters) else 0f
    }

    fun bmiStatusLabel(): String {
        val bmi = currentBmi()
        return when {
            bmi <= 0f -> "No BMI data"
            bmi < 18.5f -> "BMI too low"
            bmi in 18.5f..24.9f -> "Ideal BMI"
            else -> "BMI too high"
        }
    }

    fun loadInitialData() {
        viewModelScope.launch {
            try {
                val doc = db.collection("bmidata").document("main").get().await()
                if (doc.exists()) {
                    val h = doc.getLong("heightCm")?.toInt()
                    val w = doc.getDouble("weightKg")?.toFloat() ?: doc.getLong("weightKg")?.toFloat()
                    if (h != null && h > 0) _heightCm.value = h
                    if (w != null && w > 0f) _weightKg.value = w
                }
            } catch (e: Exception) {
                _status.value = "Using default values (Firestore unavailable)."
            }
        }
    }

    fun saveUser(user: UserData) {
        val heightM = user.height / 100f
        val newBmi = if (heightM > 0f) user.weight / (heightM * heightM) else 0f

        val historyEntry = hashMapOf(
            "Height" to user.height,
            "Weight" to user.weight,
            "timestamp" to FieldValue.serverTimestamp()
        )
        val mainDoc = hashMapOf(
            "heightCm" to user.height,
            "weightKg" to user.weight.roundToInt(),
            "bmi" to newBmi.toDouble()
        )

        db.collection("BMI")
            .add(historyEntry)
            .addOnSuccessListener {
                _heightCm.value = user.height
                _weightKg.value = user.weight
                _status.value = "Data saved to Firebase!"
            }
            .addOnFailureListener {
                _status.value = "Error while saving."
            }

        db.collection("bmidata").document("main").set(mainDoc)
    }

    fun saveWeightHeight(weight: Float, height: Int) {
        saveUser(UserData(height = height, weight = weight))
    }

    fun fetchExtremes(heightCm: Int) {
        db.collection("BMI").get()
            .addOnSuccessListener { documents ->
                val weights = documents.mapNotNull { it.getDouble("Weight")?.toFloat() }
                if (weights.isNotEmpty()) {
                    val max = weights.maxOrNull()!!
                    val min = weights.minOrNull()!!
                    val heightM = heightCm / 100f
                    val maxBmi = max / (heightM * heightM)
                    val minBmi = min / (heightM * heightM)
                    _analysisResult.value = String.format(
                        Locale.US,
                        "Highest weight: %.1f kg (BMI: %.1f)\nLowest weight: %.1f kg (BMI: %.1f)",
                        max,
                        maxBmi,
                        min,
                        minBmi
                    )
                } else {
                    _analysisResult.value = "No data in the database."
                }
            }
            .addOnFailureListener {
                _analysisResult.value = "Error while fetching data."
            }
    }

    fun calculateBmiDifference() {
        viewModelScope.launch {
            _isCalculating.value = true
            delay(800)
            val difference = abs(currentBmi() - idealBmi)
            _bmiText.value = String.format(
                Locale.US,
                "You are %.1f away from the ideal BMI.",
                difference
            )
            _isCalculating.value = false
        }
    }

    fun calculateProgressTowardsIdeal(newWeight: Float, newHeight: Int = _heightCm.value) {
        viewModelScope.launch {
            delay(600)
            val heightM = newHeight / 100f
            if (heightM <= 0f) return@launch
            val referenceBmi = currentBmi().takeIf { it > 0f } ?: (newWeight / (heightM * heightM))
            val newBmi = newWeight / (heightM * heightM)
            val progress = when {
                newBmi > referenceBmi -> 0f
                newBmi <= idealBmi -> 1f
                referenceBmi <= idealBmi -> 1f
                else -> ((referenceBmi - newBmi) / (referenceBmi - idealBmi)).coerceIn(0f, 1f)
            }
            _progressValue.value = progress
            _progressLabel.value = String.format(
                Locale.US,
                "New BMI: %.1f - Progress: %d%%",
                newBmi,
                (progress * 100f).roundToInt()
            )
            _hasProgress.value = true
        }
    }
}
