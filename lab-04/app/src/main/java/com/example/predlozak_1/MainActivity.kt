package com.example.predlozak_1

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.predlozak_1.ui.theme.Predlozak_1Theme
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestPermission()
        enableEdgeToEdge()
        setContent {
            Predlozak_1Theme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "main_screen",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("main_screen") {
                            MainScreen(navController = navController)
                        }
                        composable("step_screen") {
                            StepScreen(navController = navController)
                        }
                    }
                }
            }
        }
    }

    private fun requestPermission() {
        val permissionsToRequest = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsToRequest.add(Manifest.permission.ACTIVITY_RECOGNITION)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissionsToRequest.toTypedArray(),
                1
            )
        }
    }
}

@Composable
fun MainScreen(navController: NavController, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        UserPreview(modifier = Modifier.fillMaxSize())

        Button(
            onClick = { navController.navigate("step_screen") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Text("Go to step counter")
        }
    }
}

@Composable
fun UserPreview(modifier: Modifier = Modifier) {
    var heightCm by remember { mutableIntStateOf(0) }
    var weightKg by remember { mutableIntStateOf(0) }

    val heightMeters = heightCm / 100f
    val bmi = if (heightMeters > 0f) weightKg / (heightMeters * heightMeters) else 0f
    val idealBmi = 21.7f

    val bmiStatus = when {
        bmi == 0f -> "Loading BMI from Firestore..."
        bmi < 18.5f -> "BMI too low"
        bmi in 18.5f..24.9f -> "Ideal BMI"
        else -> "BMI too high"
    }

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("") }

    var newHeightInput by remember { mutableStateOf("") }
    var newWeightInput by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf("") }
    var firestoreStatus by remember { mutableStateOf("") }

    var hasProgressResult by remember { mutableStateOf(false) }
    var progressValue by remember { mutableFloatStateOf(0f) }
    var progressLabel by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            val db = FirebaseFirestore.getInstance()
            val document = db.collection("bmidata").document("main").get().await()
            if (document.exists()) {
                heightCm = document.getLong("heightCm")?.toInt() ?: 0
                weightKg = document.getLong("weightKg")?.toInt() ?: 0
                if (heightCm > 0) newHeightInput = heightCm.toString()
                if (weightKg > 0) newWeightInput = weightKg.toString()
                firestoreStatus = "Loaded from Firestore (${heightCm} cm, ${weightKg} kg)"
            }
        } catch (e: Exception) {
            firestoreStatus = "Firestore read error: ${e.localizedMessage ?: "unknown"}"
        }
    }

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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 72.dp)
        ) {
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
                    Text(text = "Hello, Miljenko", fontSize = 18.sp)
                    Text(text = bmiStatus, fontSize = 14.sp, color = Color.Gray)
                    if (bmi > 0f) {
                        Text(
                            text = String.format(
                                Locale.US,
                                "Height: %d cm | Weight: %d kg | BMI: %.1f",
                                heightCm,
                                weightKg,
                                bmi
                            ),
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = {
                        if (heightMeters <= 0f) {
                            inputError = "Height and weight must be greater than 0."
                            return@Button
                        }
                        scope.launch {
                            isLoading = true
                            delay(1000)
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

                Spacer(modifier = Modifier.height(16.dp))

                TextField(
                    value = newHeightInput,
                    onValueChange = { value ->
                        newHeightInput = value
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
                    onValueChange = { value ->
                        newWeightInput = value
                        inputError = ""
                    },
                    label = { Text("Enter weight (kg)") },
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

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val parsedWeight = newWeightInput.trim().replace(',', '.').toFloatOrNull()
                            val parsedHeight = newHeightInput.trim().toIntOrNull()
                            val hMeters = if (parsedHeight != null && parsedHeight > 0) {
                                parsedHeight / 100f
                            } else {
                                heightMeters
                            }
                            if (parsedWeight == null || parsedWeight <= 0f || hMeters <= 0f) {
                                inputError = "Please enter valid height (cm) and weight (kg)."
                                return@Button
                            }
                            scope.launch {
                                delay(1000)
                                val newBmi = parsedWeight / (hMeters * hMeters)
                                val referenceBmi = if (bmi > 0f) bmi else newBmi
                                val progress = when {
                                    newBmi > referenceBmi -> 0f
                                    newBmi <= idealBmi -> 1f
                                    referenceBmi <= idealBmi -> 1f
                                    else -> ((referenceBmi - newBmi) / (referenceBmi - idealBmi)).coerceIn(0f, 1f)
                                }
                                progressValue = progress
                                val percent = (progress * 100f).roundToInt()
                                progressLabel = String.format(
                                    Locale.US,
                                    "New BMI: %.1f - Progress: %d%%",
                                    newBmi,
                                    percent
                                )
                                hasProgressResult = true
                            }
                        }
                    ) {
                        Text("Calculate Progress")
                    }

                    Button(
                        onClick = {
                            val parsedHeight = newHeightInput.trim().toIntOrNull()
                            val parsedWeight = newWeightInput.trim().replace(',', '.').toFloatOrNull()
                            if (parsedHeight == null || parsedHeight <= 0 || parsedWeight == null || parsedWeight <= 0f) {
                                inputError = "Please enter valid height and weight."
                                return@Button
                            }
                            val hMeters = parsedHeight / 100f
                            val newBmi = parsedWeight / (hMeters * hMeters)
                            val roundedWeight = parsedWeight.roundToInt()
                            val data = hashMapOf(
                                "heightCm" to parsedHeight,
                                "weightKg" to roundedWeight,
                                "bmi" to newBmi.toDouble()
                            )
                            scope.launch {
                                try {
                                    FirebaseFirestore.getInstance()
                                        .collection("bmidata")
                                        .document("main")
                                        .set(data)
                                        .await()
                                    heightCm = parsedHeight
                                    weightKg = roundedWeight
                                    firestoreStatus = "Saved to Firestore!"
                                } catch (e: Exception) {
                                    firestoreStatus = "Save failed: ${e.localizedMessage ?: "unknown"}"
                                }
                            }
                        }
                    ) {
                        Text("Save")
                    }
                }

                if (firestoreStatus.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = firestoreStatus, fontSize = 13.sp, color = Color.DarkGray)
                }

                if (hasProgressResult) {
                    Spacer(modifier = Modifier.height(12.dp))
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

@Composable
fun StepScreen(navController: NavController, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var stepCount by remember { mutableIntStateOf(0) }
    var lastSavedMilestone by remember { mutableIntStateOf(0) }
    var statusMessage by remember { mutableStateOf("Accelerometer active (threshold > 12)") }
    var lastStepTimestampMs by remember { mutableLongStateOf(0L) }
    var isReadyForNextPeak by remember { mutableStateOf(true) }

    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    DisposableEffect(Unit) {
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    val magnitude = sqrt(x * x + y * y + z * z)
                    val now = System.currentTimeMillis()

                    if (magnitude < 10.8f) {
                        isReadyForNextPeak = true
                    }

                    if (magnitude > 12f && isReadyForNextPeak && now - lastStepTimestampMs > 300L) {
                        lastStepTimestampMs = now
                        isReadyForNextPeak = false
                        stepCount += 1

                        if (stepCount >= lastSavedMilestone + 50) {
                            val milestone = lastSavedMilestone + 50
                            lastSavedMilestone = milestone
                            sendStepMilestoneNotification(context, milestone)
                            scope.launch {
                                try {
                                    val data = hashMapOf(
                                        "steps" to milestone,
                                        "timestamp" to FieldValue.serverTimestamp()
                                    )
                                    FirebaseFirestore.getInstance()
                                        .collection("Steps")
                                        .add(data)
                                        .await()
                                    statusMessage = "Saved $milestone steps to Firestore & notified."
                                } catch (e: Exception) {
                                    statusMessage = "Milestone $milestone reached (Firestore error: ${e.localizedMessage ?: "unknown"})"
                                }
                            }
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            }
        }

        if (accelerometer != null) {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
            Log.d("step_counter", "Accelerometer registered.")
        } else {
            statusMessage = "Accelerometer sensor not available on this device."
        }

        onDispose {
            sensorManager.unregisterListener(listener)
            Log.d("step_counter", "Accelerometer unregistered.")
        }
    }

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

        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text(
                text = "Step Counter Screen",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Steps: $stepCount",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = statusMessage,
                fontSize = 14.sp,
                color = Color.DarkGray
            )
        }

        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Text("Go to main screen")
        }
    }
}

private fun sendStepMilestoneNotification(context: Context, milestone: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channelId = "steps_channel"

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Steps Notifications",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        notificationManager.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Step Milestone Reached!")
        .setContentText("Well done! You've taken more than $milestone steps!")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(milestone, notification)
}
