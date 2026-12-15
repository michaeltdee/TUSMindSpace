package ie.tus.mindspace.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ie.tus.mindspace.ui.components.ScreenColumn

// Shows seconds as minutes and seconds, e.g. 125 -> "02:05".
fun formatTimer(seconds: Int): String {
    return "%02d:%02d".format(seconds / 60, seconds % 60)
}

// A meditation session: title, countdown, a breathing circle, and Pause/Resume and End buttons.
// When the session ends, onComplete(seconds) is called if it was saved (60+ seconds),
// otherwise onEnd() just leaves the screen.
@Composable
fun SessionScreen(
    onComplete: (Int) -> Unit,
    onEnd: () -> Unit,
    viewModel: SessionViewModel = viewModel()
) {
    val secondsDone = viewModel.totalSeconds - viewModel.secondsLeft
    // Breathe in for 4 seconds, then out for 4 seconds, over and over (seconds 0–3 in, 4–7 out...).
    // It follows the timer, so the circle also stops when the session is paused.
    val breathingIn = (secondsDone / 4) % 2 == 0
    // The circle smoothly grows to full size while breathing in, and shrinks to half while
    // breathing out. animateFloatAsState animates to the new target over 4 seconds.
    val circleScale by animateFloatAsState(
        targetValue = if (breathingIn) 1f else 0.5f,
        animationSpec = tween(durationMillis = 4000),
        label = "breathing"
    )

    // Keep the screen on while the session is running (not paused), so the phone doesn't lock.
    // DisposableEffect runs again whenever isPaused changes, and onDispose turns it off when we leave.
    val view = LocalView.current
    DisposableEffect(viewModel.isPaused) {
        view.keepScreenOn = !viewModel.isPaused
        onDispose { view.keepScreenOn = false }
    }

    // Runs when finishedSeconds changes, i.e. once the session has ended and been saved.
    LaunchedEffect(viewModel.finishedSeconds) {
        val seconds = viewModel.finishedSeconds
        if (seconds != null) {
            if (seconds >= 60) onComplete(seconds) else onEnd()
        }
    }

    // In landscape the screen is short, so the circle goes beside the timer and buttons instead of between them.
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    ScreenColumn(title = viewModel.meditation.title) {
        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BreathingCircle(circleScale, breathingIn)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    TimerText(viewModel.secondsLeft)
                    SessionButtons(viewModel)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                TimerText(viewModel.secondsLeft)
                BreathingCircle(circleScale, breathingIn)
                SessionButtons(viewModel)
            }
        }
    }
}

// The big mm:ss countdown.
@Composable
private fun TimerText(secondsLeft: Int) {
    Text(formatTimer(secondsLeft), style = MaterialTheme.typography.displayLarge)
}

// The breathing circle: a fixed 240dp box, with the coloured circle scaled inside it,
// so the things around it don't jump about as it grows and shrinks.
@Composable
private fun BreathingCircle(circleScale: Float, breathingIn: Boolean) {
    Box(modifier = Modifier.size(240.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .scale(circleScale)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
        )
        Text(if (breathingIn) "Breathe in" else "Breathe out", style = MaterialTheme.typography.titleLarge)
    }
}

// The Pause/Resume and End buttons.
@Composable
private fun SessionButtons(viewModel: SessionViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { viewModel.togglePause() }) {
            Text(if (viewModel.isPaused) "Resume" else "Pause")
        }
        OutlinedButton(onClick = { viewModel.end() }) { Text("End") }
    }
}
