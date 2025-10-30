package com.ari.d20.ui.theme

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import com.ari.d20.R
import kotlin.math.sqrt
import android.media.MediaPlayer

@SuppressLint("ServiceCast")
@Composable
fun DiceRollerWithSensor(context: Context) {
    val diceImages: List<Int> = listOf(
        R.drawable.d20_purple_1,
        R.drawable.d20_purple_2,
        R.drawable.d20_purple_3,
        R.drawable.d20_purple_4,
        R.drawable.d20_purple_5,
        R.drawable.d20_purple_6,
        R.drawable.d20_purple_7,
        R.drawable.d20_purple_8,
        R.drawable.d20_purple_9,
        R.drawable.d20_purple_10,
        R.drawable.d20_purple_11,
        R.drawable.d20_purple_12,
        R.drawable.d20_purple_13,
        R.drawable.d20_purple_14,
        R.drawable.d20_purple_15,
        R.drawable.d20_purple_16,
        R.drawable.d20_purple_17,
        R.drawable.d20_purple_18,
        R.drawable.d20_purple_19,
        R.drawable.d20_purple_20,

        // R.drawable.dice_5,
        // R.drawable.dice_6
    )

    var diceFace by remember { mutableStateOf(diceImages.random()) }

    val rotation = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }

    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }

    val shakeThreshold = 12f
    var lastShakeTime by remember { mutableStateOf(0L) }

    // MediaPlayer para reproducir el sonido
    val mediaPlayer = remember {
        MediaPlayer.create(context, R.raw.dice_roll)
    }

    DisposableEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    val x = it.values[0]
                    val y = it.values[1]
                    val z = it.values[2]
                    val acceleration = sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH

                    val currentTime = System.currentTimeMillis()
                    if (acceleration > shakeThreshold && currentTime - lastShakeTime > 1000) {
                        lastShakeTime = currentTime
                        diceFace = diceImages.random()
                        mediaPlayer.start() // Reproducir sonido
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)

        onDispose {
            sensorManager.unregisterListener(listener)
            mediaPlayer.release() // Liberar recursos
        }
    }

    // Animaciones combinadas cuando cambia la cara del dado
    LaunchedEffect(diceFace) {
        rotation.snapTo(0f)
        scale.snapTo(1f)

        rotation.animateTo(
            targetValue = 360f,
            animationSpec = tween(durationMillis = 500, easing = LinearEasing)
        )

        scale.animateTo(1.2f, animationSpec = tween(100))
        scale.animateTo(1f, animationSpec = tween(100))
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = diceFace),
            contentDescription = "Dice face",
            modifier = Modifier
                .size(150.dp)
                .graphicsLayer {
                    rotationZ = rotation.value
                    scaleX = scale.value
                    scaleY = scale.value
                }
        )
        Text("Sacudí el celular para tirar el dado")
    }
}
