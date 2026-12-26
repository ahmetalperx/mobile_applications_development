package com.example.predlozak_1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.predlozak_1.ui.theme.Predlozak_1Theme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Predlozak_1Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    UserPreview(
                        heightCm = 191,
                        weightKg = 100,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun UserPreview(heightCm: Int, weightKg: Int, modifier: Modifier = Modifier) {
    val heightMeters = heightCm / 100f
    val bmi = weightKg / (heightMeters * heightMeters)
    val idealBmi = 21.7f

    val bmiStatus = when {
        bmi < 18.5f -> "BMI too low"
        bmi in 18.5f..24.9f -> "Ideal BMI"
        else -> "BMI too high"
    }

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("") }

    var newWeightInput by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf("") }
    var isProgressCalculating by remember { mutableStateOf(false) }
    var hasProgressResult by remember { mutableStateOf(false) }
    var progressValue by remember { mutableFloatStateOf(0f) }
    var progressLabel by remember { mutableStateOf("") }

    Box(
        modifier = modifier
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

        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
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
                    Text(
                        text = "Hello, Miljenko",
                        fontSize = 18.sp
                    )
                    Text(
                        text = bmiStatus,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            delay(1500)
                            val difference = abs(bmi - idealBmi)
                            result = String.format(
                                Locale.US,
                                "You are %.1f away from the ideal BMI.",
                                difference
                            )
                            isLoading = false
                        }
                    },
                    enabled = !isLoading
                ) {
                    Text("Calculate difference from ideal BMI")
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (isLoading) {
                    CircularProgressIndicator()
                } else if (result.isNotEmpty()) {
                    Text(text = result)
                }

                Spacer(modifier = Modifier.height(20.dp))

                TextField(
                    value = newWeightInput,
                    onValueChange = { value ->
                        newWeightInput = value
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

                Button(
                    onClick = {
                        val parsedWeight = newWeightInput.trim().replace(',', '.').toFloatOrNull()
                        if (parsedWeight == null || parsedWeight <= 0f) {
                            inputError = "Please enter a valid positive weight in kg."
                            return@Button
                        }
                        scope.launch {
                            isProgressCalculating = true
                            delay(1000)
                            val newBmi = parsedWeight / (heightMeters * heightMeters)
                            val calculatedProgress = when {
                                newBmi > bmi -> 0f
                                newBmi <= idealBmi -> 1f
                                bmi <= idealBmi -> 1f
                                else -> ((bmi - newBmi) / (bmi - idealBmi)).coerceIn(0f, 1f)
                            }
                            progressValue = calculatedProgress
                            val percent = (calculatedProgress * 100f).roundToInt()
                            progressLabel = String.format(
                                Locale.US,
                                "New BMI: %.1f - Progress: %d%%",
                                newBmi,
                                percent
                            )
                            hasProgressResult = true
                            isProgressCalculating = false
                        }
                    },
                    enabled = !isProgressCalculating
                ) {
                    Text("Calculate Progress Towards Ideal BMI")
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isProgressCalculating) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                } else if (hasProgressResult) {
                    Text(text = progressLabel)
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progressValue },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
