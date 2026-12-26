package com.example.predlozak_1.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.predlozak_1.R
import com.example.predlozak_1.model.UserData
import com.example.predlozak_1.viewmodel.MainViewModel
import java.util.Locale

@Composable
fun MainScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel()
) {
    val heightCm by viewModel.heightCm.collectAsState()
    val weightKg by viewModel.weightKg.collectAsState()
    val heightMeters = heightCm / 100f
    val currentBmi = if (heightMeters > 0f) weightKg / (heightMeters * heightMeters) else 0f
    val bmiStatus = when {
        currentBmi <= 0f -> "No BMI data"
        currentBmi < 18.5f -> "BMI too low"
        currentBmi in 18.5f..24.9f -> "Ideal BMI"
        else -> "BMI too high"
    }
    val result by viewModel.bmiText.collectAsState()
    val status by viewModel.status.collectAsState()
    val analysisResult by viewModel.analysisResult.collectAsState()
    val isCalculating by viewModel.isCalculating.collectAsState()
    val hasProgress by viewModel.hasProgress.collectAsState()
    val progressValue by viewModel.progressValue.collectAsState()
    val progressLabel by viewModel.progressLabel.collectAsState()

    var newHeightInput by remember { mutableStateOf("") }
    var newWeightInput by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Image(
            painter = painterResource(id = R.drawable.fitness),
            contentDescription = "Background image",
            contentScale = ContentScale.Crop,
            alpha = 0.1f,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .padding(bottom = 72.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.profile_pic),
                    contentDescription = "Profile picture",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = "Hello, Miljenko", fontSize = 18.sp)
                    Text(
                        text = bmiStatus,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    if (currentBmi > 0f) {
                        Text(
                            text = String.format(
                                Locale.US,
                                "Height: %d cm | Weight: %.1f kg | BMI: %.1f",
                                heightCm,
                                weightKg,
                                currentBmi
                            ),
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.calculateBmiDifference() },
                enabled = !isCalculating
            ) {
                Text("Calculate difference from ideal BMI")
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (isCalculating) {
                CircularProgressIndicator()
            } else if (result.isNotEmpty()) {
                Text(text = result)
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextField(
                value = newHeightInput,
                onValueChange = {
                    newHeightInput = it
                    inputError = ""
                },
                label = { Text("Enter height (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            TextField(
                value = newWeightInput,
                onValueChange = {
                    newWeightInput = it
                    inputError = ""
                },
                label = { Text("Enter new weight (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (inputError.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = inputError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val weight = newWeightInput.trim().replace(',', '.').toFloatOrNull()
                        val height = newHeightInput.trim().toIntOrNull() ?: heightCm
                        if (weight == null || weight <= 0f || height <= 0) {
                            inputError = "Please enter valid weight (kg) and height (cm)."
                            return@Button
                        }
                        viewModel.saveUser(UserData(height = height, weight = weight))
                        viewModel.calculateProgressTowardsIdeal(weight, height)
                    }
                ) {
                    Text("Save new weight")
                }

                Button(
                    onClick = {
                        val targetHeight = newHeightInput.trim().toIntOrNull() ?: heightCm
                        viewModel.fetchExtremes(targetHeight)
                    }
                ) {
                    Text("Analyze data")
                }
            }

            if (status.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = status, fontSize = 13.sp)
            }

            if (analysisResult.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = analysisResult, fontSize = 14.sp)
            }

            if (hasProgress) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = progressLabel)
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progressValue },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Button(
            onClick = { navController.navigate("step_counter") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Text("Go to step counter")
        }
    }
}
