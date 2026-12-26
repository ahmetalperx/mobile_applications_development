package com.example.predlozak_1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StepViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _stepCount = MutableStateFlow(0)
    val stepCount: StateFlow<Int> = _stepCount.asStateFlow()

    private val _lastSavedMilestone = MutableStateFlow(0)
    val lastSavedMilestone: StateFlow<Int> = _lastSavedMilestone.asStateFlow()

    private val _status = MutableStateFlow("Accelerometer active (threshold > 12)")
    val status: StateFlow<String> = _status.asStateFlow()

    private val _milestoneNotification = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val milestoneNotification: SharedFlow<Int> = _milestoneNotification.asSharedFlow()

    private var lastStepTimestampMs: Long = 0L
    private var isReadyForNextPeak: Boolean = true

    fun onAccelerometerMagnitude(magnitude: Float, timestampMs: Long = System.currentTimeMillis()) {
        if (magnitude < 10.8f) {
            isReadyForNextPeak = true
        }

        if (magnitude > 12f && isReadyForNextPeak && timestampMs - lastStepTimestampMs > 300L) {
            lastStepTimestampMs = timestampMs
            isReadyForNextPeak = false
            val updatedSteps = _stepCount.value + 1
            _stepCount.value = updatedSteps
            checkMilestone(updatedSteps)
        }
    }

    private fun checkMilestone(currentSteps: Int) {
        if (currentSteps >= _lastSavedMilestone.value + 50) {
            val milestone = _lastSavedMilestone.value + 50
            _lastSavedMilestone.value = milestone
            _milestoneNotification.tryEmit(milestone)
            saveStepsToFirestore(milestone)
        }
    }

    private fun saveStepsToFirestore(steps: Int) {
        val data = hashMapOf(
            "steps" to steps,
            "timestamp" to FieldValue.serverTimestamp()
        )
        viewModelScope.launch {
            db.collection("Steps")
                .add(data)
                .addOnSuccessListener {
                    _status.value = "Saved $steps steps to Firestore."
                }
                .addOnFailureListener {
                    _status.value = "Milestone $steps reached (Firestore save failed)."
                }
        }
    }
}
