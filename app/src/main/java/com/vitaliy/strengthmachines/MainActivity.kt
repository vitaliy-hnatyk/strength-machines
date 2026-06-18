package com.vitaliy.strengthmachines

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StrengthMachinesApp()
        }
    }
}

data class Exercise(
    val name: String,
    val targetSets: Int,
    val reps: String,
    val restSeconds: Int,
    val note: String = "",
    val exerciseTimerSeconds: Int? = null
)

data class Workout(
    val id: String,
    val title: String,
    val exercises: List<Exercise>
)

private val workoutA = Workout(
    id = "A",
    title = "Workout A",
    exercises = listOf(
        Exercise("Machine Leg Press", 3, "10–12 reps", 120),
        Exercise("Seated or Lying Leg Curl", 3, "10–12 reps", 90),
        Exercise("Lat Pulldown to Chest", 3, "10–12 reps", 120),
        Exercise("Machine Chest Press", 3, "8–12 reps", 120),
        Exercise("Machine Shoulder Press", 2, "10–12 reps", 90),
        Exercise("Cable Triceps Pushdown", 2, "12–15 reps", 60),
        Exercise("Plank", 3, "20–40 seconds", 60, "Use the timer. When the final plank timer finishes, this exercise is marked complete.", 40)
    )
)

private val workoutB = Workout(
    id = "B",
    title = "Workout B",
    exercises = listOf(
        Exercise("Machine Leg Extension", 3, "10–12 reps", 90),
        Exercise("Seated Cable Row", 3, "10–12 reps", 120),
        Exercise("Leg Press or Hack Squat Machine", 3, "8–12 reps", 120),
        Exercise("Pec Deck Chest Fly", 3, "12 reps", 90),
        Exercise("Reverse Pec Deck Rear Delt Fly", 2, "12–15 reps", 60),
        Exercise("Machine or Cable Biceps Curl", 2, "12–15 reps", 60),
        Exercise("Machine Crunch or Mat Crunch", 3, "12–15 reps", 60, "Keep the movement controlled. Do not pull your neck.")
    )
)

@Composable
fun StrengthMachinesApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("training_progress", Context.MODE_PRIVATE) }
    val workouts = remember { listOf(workoutA, workoutB) }
    val completed = remember { mutableStateMapOf<String, Boolean>() }
    var selectedTab by rememberSaveable { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        workouts.forEach { workout ->
            workout.exercises.forEachIndexed { index, _ ->
                val key = progressKey(workout.id, index)
                completed[key] = prefs.getBoolean(key, false)
            }
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Header()
                TabRow(selectedTabIndex = selectedTab) {
                    workouts.forEachIndexed { index, workout ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(workout.title) }
                        )
                    }
                }

                val workout = workouts[selectedTab]
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { WeeklyScheduleCard() }
                    item { WarmUpTimerCard() }
                    item { SafetyCard() }
                    item {
                        Text(
                            text = workout.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    itemsIndexed(workout.exercises) { index, exercise ->
                        val key = progressKey(workout.id, index)
                        ExerciseCard(
                            workoutId = workout.id,
                            exerciseIndex = index,
                            exercise = exercise,
                            checked = completed[key] == true,
                            onCheckedChange = { isChecked ->
                                completed[key] = isChecked
                                prefs.edit().putBoolean(key, isChecked).apply()
                            }
                        )
                    }
                    item { ProgressionCard() }
                    item {
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                workout.exercises.forEachIndexed { index, _ ->
                                    val key = progressKey(workout.id, index)
                                    completed[key] = false
                                    prefs.edit().putBoolean(key, false).apply()
                                }
                            }
                        ) {
                            Text("Reset this workout")
                        }
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }
}

private fun progressKey(workoutId: String, index: Int): String = "${workoutId}_exercise_$index"

@Composable
private fun Header() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.workout_hero),
                contentDescription = "Workout illustration",
                modifier = Modifier.size(width = 120.dp, height = 80.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Strength Machines",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Beginner machine-based A/B plan, 3 days per week",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun WeeklyScheduleCard() {
    InfoCard(title = "Weekly schedule") {
        Text("Week 1: Monday — A, Wednesday — B, Friday — A")
        Text("Week 2: Monday — B, Wednesday — A, Friday — B")
        Text("Try to keep at least 1 rest day between workouts.")
    }
}

@Composable
private fun WarmUpTimerCard() {
    var warmUpCompleted by rememberSaveable { mutableStateOf(false) }

    InfoCard(title = "Warm-up timer") {
        Text("Do 7 minutes of light cardio, then 1–2 easy sets of your first exercise.")
        CountdownTimer(
            timerId = "warm_up_timer",
            initialSeconds = 7 * 60,
            startLabel = "Start 7-minute warm-up",
            onFinished = { warmUpCompleted = true }
        )
        Text(
            text = if (warmUpCompleted) "Warm-up completed automatically." else "The card will mark complete when the timer finishes.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun SafetyCard() {
    InfoCard(title = "Before you start") {
        Text("Choose a weight that leaves about 2–3 reps in reserve.")
        Text("Do not train through sharp pain. Move slowly and keep control of the weight.")
    }
}

@Composable
private fun ProgressionCard() {
    InfoCard(title = "Progression") {
        Text("When you can hit the top of the rep range on every set with good form, add a small amount of weight next time.")
        Text("Guide: +2.5–5 kg on big machine lifts, or +1–2.5 kg on smaller movements.")
    }
}

@Composable
private fun InfoCard(title: String, content: @Composable Column.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun ExerciseCard(
    workoutId: String,
    exerciseIndex: Int,
    exercise: Exercise,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val cardKey = "${workoutId}_$exerciseIndex"
    var setsDone by rememberSaveable(cardKey) { mutableStateOf(if (checked) exercise.targetSets else 0) }

    LaunchedEffect(checked) {
        if (!checked) setsDone = 0
        if (checked && setsDone < exercise.targetSets) setsDone = exercise.targetSets
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { isChecked ->
                        setsDone = if (isChecked) exercise.targetSets else 0
                        onCheckedChange(isChecked)
                    }
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = exercise.name, fontWeight = FontWeight.SemiBold)
                    Text(text = "Target: ${exercise.targetSets} sets × ${exercise.reps}")
                    Text(text = "Sets done: $setsDone / ${exercise.targetSets}")
                    if (exercise.note.isNotBlank()) {
                        Text(text = exercise.note, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            val isTimedExercise = exercise.exerciseTimerSeconds != null
            if (isTimedExercise) {
                CountdownTimer(
                    timerId = "exercise_timer_$cardKey",
                    initialSeconds = exercise.exerciseTimerSeconds ?: 40,
                    startLabel = "Start exercise timer",
                    onFinished = {
                        val next = (setsDone + 1).coerceAtMost(exercise.targetSets)
                        setsDone = next
                        if (next >= exercise.targetSets) onCheckedChange(true)
                    }
                )
            } else {
                Text(
                    text = "After each set, start the rest timer. When the final rest timer finishes, the exercise is marked complete.",
                    style = MaterialTheme.typography.bodySmall
                )
                CountdownTimer(
                    timerId = "rest_timer_$cardKey",
                    initialSeconds = exercise.restSeconds,
                    startLabel = "Finish set + start rest timer",
                    onFinished = {
                        val next = (setsDone + 1).coerceAtMost(exercise.targetSets)
                        setsDone = next
                        if (next >= exercise.targetSets) onCheckedChange(true)
                    }
                )
            }
        }
    }
}

@Composable
private fun CountdownTimer(
    timerId: String,
    initialSeconds: Int,
    startLabel: String,
    onFinished: () -> Unit
) {
    var secondsLeft by rememberSaveable(timerId) { mutableStateOf(initialSeconds) }
    var isRunning by rememberSaveable("running_$timerId") { mutableStateOf(false) }

    LaunchedEffect(isRunning, secondsLeft) {
        if (isRunning && secondsLeft > 0) {
            delay(1000)
            val next = secondsLeft - 1
            secondsLeft = next
            if (next == 0) {
                isRunning = false
                onFinished()
            }
        }
    }

    val progress = if (initialSeconds == 0) 0f else secondsLeft.toFloat() / initialSeconds.toFloat()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = formatTime(secondsLeft),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (secondsLeft == 0) secondsLeft = initialSeconds
                    isRunning = !isRunning
                }
            ) {
                Text(
                    when {
                        isRunning -> "Pause"
                        secondsLeft == 0 -> "Restart"
                        else -> startLabel
                    }
                )
            }
            OutlinedButton(
                onClick = {
                    isRunning = false
                    secondsLeft = initialSeconds
                }
            ) {
                Text("Reset")
            }
        }
        LinearProgressIndicator(
            progress = { 1f - progress },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

@Preview(showBackground = true)
@Composable
fun StrengthMachinesPreview() {
    StrengthMachinesApp()
}
