package com.vitaliy.strengthmachines

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StrengthMachinesDashboard() }
    }
}

data class Exercise(
    val id: String,
    val name: String,
    val shortName: String,
    val targetSets: Int,
    val reps: String,
    val restSeconds: Int,
    val focus: String,
    val note: String,
    val imageRes: Int,
    val exerciseTimerSeconds: Int? = null,
    val howTo: List<String> = emptyList()
)

data class Workout(val id: String, val title: String, val exercises: List<Exercise>)

data class ActiveTimer(
    val exerciseId: String,
    val label: String,
    val remaining: Int,
    val totalSeconds: Int,
    val action: TimerAction
)

sealed class TimerAction {
    data object WarmupComplete : TimerAction()
    data class RepSetComplete(val exerciseId: String, val setsDone: Int, val totalSets: Int) : TimerAction()
    data class TimedSetComplete(val exerciseId: String, val setsDone: Int, val totalSets: Int, val restSeconds: Int) : TimerAction()
    data object RestOnly : TimerAction()
}

private val green = Color(0xFF16A34A)
private val darkGreen = Color(0xFF047857)
private val navy = Color(0xFF061526)
private val navySoft = Color(0xFF0B2239)
private val pageBg = Color(0xFFF6F8FB)
private val muted = Color(0xFF64748B)

private val workoutA = Workout(
    id = "A",
    title = "Workout A",
    exercises = listOf(
        Exercise("a-leg-press", "Leg Press Machine", "Leg Press", 3, "10–12 reps", 90, "Quads, glutes, hamstrings", "Keep your back flat on the pad and do not lock your knees at the top.", R.drawable.a_leg_press),
        Exercise("a-leg-curl", "Seated or Lying Leg Curl", "Leg Curl", 3, "10–12 reps", 75, "Hamstrings", "Control the weight on the way back. No swinging.", R.drawable.a_leg_curl),
        Exercise("a-lat-pulldown", "Lat Pulldown to Chest", "Lat Pulldown", 3, "10–12 reps", 90, "Back and biceps", "Pull elbows down, keep chest tall, and avoid leaning too far back.", R.drawable.a_lat_pulldown),
        Exercise("a-chest-press", "Machine Chest Press", "Chest Press", 3, "8–12 reps", 90, "Chest, shoulders, triceps", "Set the handles near chest height and press with controlled speed.", R.drawable.a_chest_press),
        Exercise("a-shoulder-press", "Machine Shoulder Press", "Shoulder Press", 2, "10–12 reps", 75, "Shoulders and triceps", "Keep ribs down and avoid shrugging your shoulders.", R.drawable.a_shoulder_press),
        Exercise("a-triceps", "Cable Triceps Pushdown", "Triceps Pushdown", 2, "12–15 reps", 60, "Triceps", "Keep elbows near your body and finish with straight arms.", R.drawable.a_triceps),
        Exercise("a-plank", "Plank", "Plank", 3, "30 sec", 45, "Core", "Keep your body in a straight line. Stop if your lower back hurts.", R.drawable.a_plank, exerciseTimerSeconds = 30)
    )
)

private val workoutB = Workout(
    id = "B",
    title = "Workout B",
    exercises = listOf(
        Exercise("b-leg-extension", "Leg Extension Machine", "Leg Extension", 3, "10–12 reps", 75, "Quads", "Move smoothly and avoid kicking the weight up.", R.drawable.b_leg_extension),
        Exercise("b-seated-row", "Seated Cable Row", "Seated Row", 3, "10–12 reps", 90, "Back and biceps", "Pull the handle to your lower ribs and squeeze shoulder blades gently.", R.drawable.b_seated_row),
        Exercise("b-hack-squat", "Leg Press or Hack Squat Machine", "Hack Squat", 3, "8–12 reps", 90, "Legs and glutes", "Use a range of motion you can control without pain.", R.drawable.b_hack_squat),
        Exercise("b-pec-deck", "Pec Deck Machine", "Pec Deck", 3, "12 reps", 75, "Chest", "Keep shoulders relaxed and avoid bouncing at the end range.", R.drawable.b_pec_deck),
        Exercise("b-rear-delt", "Reverse Pec Deck / Rear Delt Fly", "Rear Delt Fly", 2, "12–15 reps", 60, "Rear shoulders and upper back", "Lead with elbows and use light weight.", R.drawable.b_rear_delt),
        Exercise("b-biceps", "Machine or Cable Biceps Curl", "Biceps Curl", 2, "12–15 reps", 60, "Biceps", "Keep elbows still and lower the weight slowly.", R.drawable.b_biceps),
        Exercise("b-crunch", "Machine Crunch or Mat Crunch", "Crunch", 3, "12–15 reps", 60, "Core", "Move with control and avoid pulling on your neck.", R.drawable.b_crunch)
    )
)



private val workoutC = Workout(
    id = "C",
    title = "Workout C",
    exercises = listOf(
        Exercise("c-chest-fly", "Outdoor Chest Fly Machine", "Chest Fly", 3, "10–12 reps", 75, "Chest and front shoulders", "Keep a small bend in your elbows and bring the arms together under control.", R.drawable.c_chest_fly),
        Exercise("c-rear-delt", "Outdoor Reverse Fly / Rear Delt Machine", "Reverse Fly", 2, "12–15 reps", 60, "Rear delts and upper back", "Open the arms wide and lead with the elbows instead of the wrists.", R.drawable.c_rear_delt),
        Exercise("c-low-row", "Outdoor Low Row Machine", "Low Row", 3, "10–12 reps", 75, "Mid-back and biceps", "Pull toward your waist and keep your chest lifted.", R.drawable.c_low_row),
        Exercise("c-supported-row", "Chest-Supported Row Machine", "Supported Row", 3, "10–12 reps", 75, "Upper back and lats", "Keep your torso pressed into the pad and squeeze at the end of each rep.", R.drawable.c_chest_supported_row),
        Exercise("c-leg-extension", "Outdoor Leg Extension Machine", "Leg Extension", 3, "12 reps", 60, "Quadriceps", "Lift smoothly, pause briefly at the top, and lower with control.", R.drawable.c_leg_extension),
        Exercise("c-dip-station", "Dip Station / Parallel Bars", "Dips", 3, "8–12 reps", 75, "Chest, shoulders, triceps", "Keep shoulders down and only go as low as you can without pain.", R.drawable.c_dip_station),
        Exercise("c-chest-press", "Outdoor Chest Press Machine", "Chest Press", 3, "10–12 reps", 75, "Chest, shoulders, triceps", "Push forward in a straight path and avoid shrugging the shoulders.", R.drawable.c_chest_press),
        Exercise("c-ab-bench", "Outdoor Ab Bench Crunch", "Ab Crunch", 3, "12–15 reps", 45, "Abs and core", "Exhale as you crunch and keep the movement slow and controlled.", R.drawable.c_ab_bench),
        Exercise("c-preacher-curl", "Preacher Curl Machine", "Preacher Curl", 2, "10–12 reps", 60, "Biceps", "Keep your upper arms planted on the pad and do not swing the weight.", R.drawable.c_preacher_curl),
        Exercise("c-shoulder-press", "Outdoor Shoulder Press Machine", "Shoulder Press", 2, "10–12 reps", 75, "Shoulders and triceps", "Press overhead with a steady tempo and stop before your lower back arches.", R.drawable.c_shoulder_press)
    )
)



private val workoutD = Workout(
    id = "D",
    title = "Workout D",
    exercises = listOf(
        Exercise("d-bodyweight-squat", "Bodyweight Squat", "Squat", 3, "12–15 reps", 60, "Quads, glutes, core", "Sit back like into a chair, keep heels down, and stand up with control.", R.drawable.d_bodyweight_squat, howTo = listOf("Stand with feet about shoulder-width apart.", "Push hips back and bend knees like sitting into a chair.", "Lower until comfortable, keeping chest up and heels down.", "Drive through your heels to stand back up.")),
        Exercise("d-pushup", "Push-Up or Knee Push-Up", "Push-Up", 3, "8–15 reps", 75, "Chest, shoulders, triceps", "Use a knee or wall version if a floor push-up is too hard.", R.drawable.d_pushup, howTo = listOf("Place hands slightly wider than shoulders.", "Keep body straight from head to heels or knees.", "Lower chest toward the floor by bending elbows.", "Push back up without letting the hips sag.")),
        Exercise("d-glute-bridge", "Glute Bridge", "Glute Bridge", 3, "12–15 reps", 60, "Glutes and hamstrings", "Press through your heels and squeeze your glutes at the top.", R.drawable.d_glute_bridge, howTo = listOf("Lie on your back with knees bent and feet flat.", "Brace your core and press through your heels.", "Lift hips until knees, hips, and shoulders form a line.", "Lower slowly and repeat.")),
        Exercise("d-reverse-lunge", "Reverse Lunge", "Reverse Lunge", 3, "10 reps per leg", 60, "Legs, glutes, balance", "Step back softly and keep your front knee tracking over the middle of your foot.", R.drawable.d_reverse_lunge, howTo = listOf("Stand tall with feet hip-width apart.", "Step one leg back and lower both knees.", "Keep most of the weight on the front foot.", "Push through the front foot to return to standing, then switch sides.")),
        Exercise("d-pike-pushup", "Pike Push-Up", "Pike Push-Up", 2, "8–12 reps", 75, "Shoulders and triceps", "Keep hips high and bend the elbows to lower the head toward the floor.", R.drawable.d_pike_pushup, howTo = listOf("Start in a high-hip position like an inverted V.", "Place hands shoulder-width apart.", "Bend elbows and lower head between the hands.", "Press back up while keeping hips high.")),
        Exercise("d-standing-calf-raise", "Standing Calf Raise", "Calf Raise", 3, "15–20 reps", 45, "Calves and ankles", "Hold on to a wall for balance and move through a full range of motion.", R.drawable.d_standing_calf_raise, howTo = listOf("Stand tall holding a wall or chair lightly.", "Lift your heels as high as possible.", "Pause briefly at the top.", "Lower heels slowly back to the floor.")),
        Exercise("d-superman", "Superman", "Superman", 2, "12–15 reps", 45, "Lower back and upper back", "Lift arms and legs gently off the floor and avoid overextending the neck.", R.drawable.d_superman, howTo = listOf("Lie face down with arms stretched forward.", "Lift chest, arms, and legs slightly off the floor.", "Keep neck neutral and squeeze the back gently.", "Lower with control and repeat.")),
        Exercise("d-bird-dog", "Bird Dog", "Bird Dog", 2, "10 reps per side", 45, "Core, back, stability", "Reach opposite arm and leg long while keeping your torso steady.", R.drawable.d_bird_dog, howTo = listOf("Start on hands and knees.", "Brace your core and keep your spine neutral.", "Extend opposite arm and leg until straight.", "Return slowly and repeat on the other side.")),
        Exercise("d-dead-bug", "Dead Bug", "Dead Bug", 2, "10 reps per side", 45, "Deep core and coordination", "Keep your lower back lightly pressed to the floor as opposite arm and leg move.", R.drawable.d_dead_bug, howTo = listOf("Lie on your back with arms up and knees bent at 90 degrees.", "Press your lower back gently into the floor.", "Lower opposite arm and leg slowly toward the floor.", "Return to start and alternate sides.")),
        Exercise("d-side-plank", "Side Plank", "Side Plank", 2, "20 sec per side", 40, "Obliques, shoulders, core", "Keep your body in a straight line and drop to the knees if needed.", R.drawable.d_side_plank, exerciseTimerSeconds = 20, howTo = listOf("Support your body on one forearm with feet stacked or staggered.", "Lift hips so your body forms a straight line.", "Keep the shoulder directly over the elbow.", "Hold, breathe steadily, then switch sides."))
    )
)


private val workoutE = Workout(
    id = "E",
    title = "Workout E • Back Strength",
    exercises = listOf(
        Exercise("e-prone-y-raise", "Prone Y Raise", "Prone Y Raise", 2, "12–15 reps", 45, "Upper back, lower traps, posture", "Use slow movement. Keep your neck relaxed and thumbs pointing up.", R.drawable.e_prone_y_raise, howTo = listOf("Lie face down with arms overhead in a Y shape.", "Brace your core lightly and keep your neck neutral.", "Lift your arms a little off the floor without shrugging.", "Lower slowly and repeat.")),
        Exercise("e-prone-t-raise", "Prone T Raise", "Prone T Raise", 2, "12–15 reps", 45, "Rear shoulders and upper back", "Keep the movement small and controlled. Do not swing your arms.", R.drawable.e_prone_t_raise, howTo = listOf("Lie face down with arms out to the sides like a T.", "Point thumbs slightly upward.", "Squeeze shoulder blades gently and lift arms.", "Pause briefly, then lower slowly.")),
        Exercise("e-prone-w-raise", "Prone W Raise", "Prone W Raise", 2, "12–15 reps", 45, "Upper back, rear shoulders, rotator cuff", "Keep elbows bent in a W shape and squeeze the shoulder blades gently.", R.drawable.e_prone_w_raise, howTo = listOf("Lie face down on the mat with elbows bent about 90 degrees.", "Place upper arms out to the sides so your arms form a W shape.", "Lift the chest slightly and raise the elbows and hands off the floor.", "Squeeze the shoulder blades together, then lower slowly.")),
        Exercise("e-prone-i-raise", "Prone I Raise", "Prone I Raise", 2, "10–12 reps", 45, "Lower traps, upper back, posture", "Keep arms straight overhead and lift only a small distance with control.", R.drawable.e_prone_i_raise, howTo = listOf("Lie face down with arms straight overhead close to your ears.", "Keep your legs long and your neck neutral.", "Lift your arms and chest slightly off the floor without shrugging.", "Lower slowly and repeat.")),
        Exercise("e-superman-pull", "Superman Pull", "Superman Pull", 2, "10–12 reps", 45, "Lower back, lats, upper back", "Lift gently. Stop if your lower back feels sharp pain.", R.drawable.e_superman_pull, howTo = listOf("Lie face down with arms straight in front.", "Lift chest and legs slightly from the floor.", "Pull elbows toward your ribs like a lat pulldown.", "Reach forward again and lower with control.")),
        Exercise("e-bird-dog", "Bird Dog", "Bird Dog", 2, "10 reps per side", 45, "Back stability, core, balance", "Move slowly and keep your hips level.", R.drawable.e_bird_dog, howTo = listOf("Start on hands and knees.", "Brace your core and keep your spine neutral.", "Extend opposite arm and leg until straight.", "Return slowly and switch sides.")),
        Exercise("e-scapular-pushup", "Scapular Push-Up", "Scapular Push-Up", 2, "10–15 reps", 45, "Shoulder blades, serratus, upper back", "Keep elbows straight. The movement comes from the shoulder blades.", R.drawable.e_scapular_pushup, howTo = listOf("Start in a high plank or knee plank.", "Keep elbows straight and body stable.", "Let shoulder blades come together slightly.", "Push the floor away to spread shoulder blades apart.")),
        Exercise("e-prone-cobra", "Prone Cobra Hold", "Prone Cobra", 3, "20 sec", 40, "Posture, upper back, spinal control", "Keep the lift small. Think long spine, not high arch.", R.drawable.e_prone_cobra, exerciseTimerSeconds = 20, howTo = listOf("Lie face down with arms by your sides.", "Turn thumbs outward and gently squeeze shoulder blades.", "Lift chest slightly while keeping neck neutral.", "Hold and breathe steadily.")),
        Exercise("e-back-extension-hold", "Back Extension Hold", "Back Extension Hold", 3, "15–20 sec", 40, "Lower back, glutes, spinal endurance", "Lift the chest only slightly and keep the neck long. This is a gentle hold, not a high arch.", R.drawable.e_back_extension_hold, exerciseTimerSeconds = 20, howTo = listOf("Lie face down with arms by your sides and legs long.", "Brace your glutes lightly and lift your chest a little off the floor.", "Keep your gaze down and your neck neutral.", "Hold for time, then lower slowly."))
    )
)

private val workoutF = Workout(
    id = "F",
    title = "Workout F • Mobility & Posture",
    exercises = listOf(
        Exercise("f-reverse-snow-angel", "Reverse Snow Angels", "Snow Angels", 2, "8–12 reps", 45, "Upper back mobility and shoulder control", "Move slowly. Keep arms low enough that your shoulders feel comfortable.", R.drawable.e_reverse_snow_angel, howTo = listOf("Lie face down with arms by your sides.", "Lift your chest and hands slightly.", "Sweep arms outward and overhead like making a snow angel.", "Return to the start position with control.")),
        Exercise("f-prone-swimmers", "Prone Swimmers", "Prone Swimmers", 2, "8–10 reps", 45, "Upper back, shoulders, scapular control", "Sweep the arms slowly from overhead to your sides while keeping a light chest lift.", R.drawable.f_prone_swimmers, howTo = listOf("Lie face down with arms overhead.", "Lift your chest slightly off the floor.", "Sweep your arms down and back toward your hips like a swimming stroke.", "Return to the start position slowly and repeat.")),
        Exercise("f-wall-angels", "Wall Angels", "Wall Angels", 2, "10–12 reps", 45, "Posture, shoulders, upper back mobility", "Use a pain-free range. Keep ribs down and avoid forcing the shoulders.", R.drawable.e_wall_angels, howTo = listOf("Stand with your back near a wall and knees slightly bent.", "Bring arms to a goalpost shape if comfortable.", "Slide arms upward while keeping ribs down.", "Lower slowly and repeat.")),
        Exercise("f-open-book-rotation", "Open Book Rotation", "Open Book", 2, "8 reps per side", 30, "Thoracic mobility, chest opening, posture", "Keep knees stacked while rotating through the upper back, not the low back.", R.drawable.f_open_book_rotation, howTo = listOf("Lie on your side with knees bent and stacked.", "Extend both arms in front of you.", "Open the top arm across your body and rotate your chest toward the other side.", "Return slowly and repeat, then switch sides.")),
        Exercise("f-cat-cow", "Cat-Cow", "Cat-Cow", 2, "8–12 slow reps", 30, "Spinal mobility, posture, back relief", "Move slowly and smoothly with your breath. Do not force the range.", R.drawable.f_cat_cow, howTo = listOf("Start on hands and knees.", "Round your back up gently and tuck the chin for the cat position.", "Then arch the back gently, lift the chest, and look slightly forward for the cow position.", "Continue alternating slowly."))
    )
)


private val workoutG = Workout(
    id = "G",
    title = "Workout G • Legs & Core Stability",
    exercises = listOf(
        Exercise("g-side-lying-leg-raise", "Side-Lying Leg Raise", "Side Leg Raise", 2, "12–15 reps per side", 45, "Glute medius, hips, pelvis stability", "Keep your hips stacked and lift the top leg without rolling backward.", R.drawable.g_side_lying_leg_raise, howTo = listOf("Lie on your side with legs straight.", "Keep hips stacked and brace your core lightly.", "Lift the top leg slowly without rotating your body.", "Lower with control and switch sides.")),
        Exercise("g-clamshell", "Clamshell", "Clamshell", 2, "12–15 reps per side", 45, "Side glutes and hip stability", "Keep feet together and open the top knee like a shell.", R.drawable.g_clamshell, howTo = listOf("Lie on your side with knees bent.", "Keep feet together and hips stacked.", "Open the top knee without rolling your pelvis backward.", "Close slowly and repeat, then switch sides.")),
        Exercise("g-single-leg-glute-bridge", "Single-Leg Glute Bridge", "Single-Leg Bridge", 2, "8–12 reps per side", 60, "Glutes, hamstrings, pelvis control", "Keep hips level. Use regular glute bridge if this is too hard.", R.drawable.g_single_leg_glute_bridge, howTo = listOf("Lie on your back with one knee bent and the other leg lifted.", "Press through the heel of the working leg.", "Lift hips until your body forms a straight line.", "Lower slowly and repeat, then switch sides.")),
        Exercise("g-wall-sit", "Wall Sit", "Wall Sit", 3, "20–30 sec", 45, "Quads, knees, leg endurance", "Keep back on the wall and knees comfortable. Do not go too low if knees hurt.", R.drawable.g_wall_sit, exerciseTimerSeconds = 30, howTo = listOf("Stand with your back against a wall.", "Slide down until your knees are bent comfortably.", "Keep feet flat and knees tracking over toes.", "Hold for time, then stand up slowly.")),
        Exercise("g-tibialis-raise", "Tibialis Raise", "Tibialis Raise", 2, "15–20 reps", 45, "Front shins, ankles, knee support", "Lift toes toward your shins while heels stay on the floor.", R.drawable.g_tibialis_raise, howTo = listOf("Stand with your back near a wall and heels on the floor.", "Lean slightly back if needed for balance.", "Lift your toes up toward your shins.", "Lower slowly and repeat.")),
        Exercise("g-hollow-body-hold", "Hollow Body Hold", "Hollow Hold", 3, "15–25 sec", 45, "Deep core, abs, body tension", "Keep lower back close to the floor. Bend knees if needed.", R.drawable.g_hollow_body_hold, exerciseTimerSeconds = 20, howTo = listOf("Lie on your back and press lower back gently to the floor.", "Lift shoulders and legs slightly.", "Reach arms overhead or forward depending on your level.", "Hold with steady breathing.")),
        Exercise("g-heel-taps", "Heel Taps", "Heel Taps", 2, "12–16 reps per side", 45, "Abs, obliques, pelvis control", "Move from the ribs and waist, not by pulling the neck.", R.drawable.g_heel_taps, howTo = listOf("Lie on your back with knees bent and feet flat.", "Lift your shoulders slightly if comfortable.", "Reach one hand toward the same-side heel.", "Return to center and alternate sides."))
    )
)

private val workoutH = Workout(
    id = "H",
    title = "Workout H • Mobility & Recovery",
    exercises = listOf(
        Exercise("h-childs-pose", "Child's Pose", "Child's Pose", 2, "30 sec", 30, "Back relaxation, hips, breathing", "Breathe slowly and let the back relax.", R.drawable.h_childs_pose, exerciseTimerSeconds = 30, howTo = listOf("Kneel on the floor with knees comfortable.", "Sit hips back toward your heels.", "Reach arms forward and lower your chest.", "Hold and breathe slowly.")),
        Exercise("h-thread-the-needle", "Thread the Needle", "Thread Needle", 2, "8 reps per side", 30, "Upper back rotation and shoulder mobility", "Rotate gently. Do not force the shoulder.", R.drawable.h_thread_the_needle, howTo = listOf("Start on hands and knees.", "Slide one arm under the other arm across the floor.", "Let your upper back rotate gently.", "Return to start and switch sides.")),
        Exercise("h-hip-flexor-stretch", "Hip Flexor Stretch", "Hip Flexor", 2, "30 sec per side", 30, "Hip flexors, pelvis position, lower back comfort", "Keep ribs down and squeeze the back glute gently.", R.drawable.h_hip_flexor_stretch, exerciseTimerSeconds = 30, howTo = listOf("Start in a half-kneeling lunge position.", "Tuck the pelvis slightly and squeeze the back glute.", "Shift forward gently until you feel the front of the hip.", "Hold, then switch sides.")),
        Exercise("h-hamstring-stretch", "Hamstring Stretch", "Hamstring Stretch", 2, "30 sec per side", 30, "Hamstrings, hips, lower back comfort", "Keep the stretch mild. Do not bounce.", R.drawable.h_hamstring_stretch, exerciseTimerSeconds = 30, howTo = listOf("Sit or lie with one leg extended.", "Keep the back long and hinge gently at the hips.", "Stop when you feel a mild stretch behind the thigh.", "Hold and breathe, then switch sides.")),
        Exercise("h-chest-doorway-stretch", "Chest Doorway Stretch", "Chest Stretch", 2, "30 sec", 30, "Chest, shoulders, posture", "Keep the stretch comfortable and avoid shoulder pinching.", R.drawable.h_chest_doorway_stretch, exerciseTimerSeconds = 30, howTo = listOf("Place forearms on a doorway or wall corner.", "Step one foot forward gently.", "Let the chest open without arching the lower back.", "Hold and breathe slowly.")),
        Exercise("h-shoulder-cars", "Shoulder CARs", "Shoulder CARs", 2, "5 slow circles per side", 30, "Shoulder control and mobility", "Move slowly through a pain-free range.", R.drawable.h_shoulder_cars, howTo = listOf("Stand tall and brace your core lightly.", "Move one arm in a slow controlled circle.", "Keep ribs down and avoid shrugging.", "Repeat both directions, then switch sides.")),
        Exercise("h-neck-side-stretch", "Neck Side Stretch", "Neck Stretch", 2, "20 sec per side", 30, "Neck, upper traps, relaxation", "Very gentle only. Do not pull hard on the head.", R.drawable.h_neck_side_stretch, exerciseTimerSeconds = 20, howTo = listOf("Sit or stand tall.", "Tilt one ear gently toward the same-side shoulder.", "Keep the opposite shoulder relaxed.", "Hold softly, then switch sides."))
    )
)


private val workoutI = Workout(
    id = "I",
    title = "Workout I • Balance, Feet & Joints",
    exercises = listOf(
        Exercise("i-single-leg-stand", "Single-Leg Stand", "Single-Leg Stand", 2, "20–30 sec per side", 30, "Balance, feet, ankles, knee control", "Stand near a wall or chair if you need support.", R.drawable.i_single_leg_stand, exerciseTimerSeconds = 30, howTo = listOf("Stand tall with feet hip-width apart.", "Lift one foot slightly from the floor.", "Keep hips level and eyes forward.", "Hold for time, then switch sides.")),
        Exercise("i-single-leg-rdl", "Single-Leg Romanian Deadlift", "Single-Leg RDL", 2, "8–10 reps per side", 45, "Hamstrings, glutes, balance, hip hinge", "Move slowly and keep your back long. Hold a wall if balance is difficult.", R.drawable.i_single_leg_rdl, howTo = listOf("Stand on one leg with a soft knee.", "Hinge at the hips and let the other leg reach back.", "Keep your spine long and hips square.", "Return to standing with control and switch sides.")),
        Exercise("i-step-up", "Step-Up", "Step-Up", 2, "8–12 reps per side", 45, "Quads, glutes, knees, balance", "Use a stable step. Keep the knee tracking over the toes.", R.drawable.i_step_up, howTo = listOf("Place one foot fully on a stable step.", "Press through that foot and stand tall on the step.", "Control the lowering phase.", "Repeat and switch sides.")),
        Exercise("i-lateral-lunge", "Lateral Lunge", "Lateral Lunge", 2, "8–10 reps per side", 45, "Side hips, inner thighs, knees, mobility", "Keep one leg straight and sit the hips back on the bending side.", R.drawable.i_lateral_lunge, howTo = listOf("Stand tall and step to one side.", "Bend the stepping knee and push hips back.", "Keep the other leg mostly straight.", "Push back to the start and repeat.")),
        Exercise("i-cossack-squat", "Cossack Squat", "Cossack Squat", 2, "6–8 reps per side", 60, "Hip mobility, adductors, side leg strength", "Use a shallow range at first. Hold support if needed.", R.drawable.i_cossack_squat, howTo = listOf("Stand with feet wide.", "Shift weight to one side and bend that knee.", "Keep the other leg straight and heel down if possible.", "Return to center and alternate sides.")),
        Exercise("i-ankle-circles", "Ankle Circles", "Ankle Circles", 2, "8 circles each direction per side", 30, "Ankles, feet, joint mobility", "Move slowly and make smooth circles.", R.drawable.i_ankle_circles, howTo = listOf("Stand or sit tall.", "Lift one foot slightly.", "Circle the ankle slowly in one direction.", "Reverse direction and switch sides.")),
        Exercise("i-toe-raises-spreads", "Toe Raises / Toe Spreads", "Toe Raises", 2, "12–15 reps", 30, "Feet, toes, arch control, balance", "Keep the movement small and controlled.", R.drawable.i_toe_raises_spreads, howTo = listOf("Stand with feet flat.", "Lift the toes while keeping heels down.", "Spread the toes if possible.", "Relax and repeat."))
    )
)

private val workoutJ = Workout(
    id = "J",
    title = "Workout J • Light Cardio & Conditioning",
    exercises = listOf(
        Exercise("j-march-in-place", "March in Place", "March in Place", 3, "45 sec", 30, "Light cardio, hips, coordination", "Keep it low impact and comfortable.", R.drawable.j_march_in_place, exerciseTimerSeconds = 45, howTo = listOf("Stand tall.", "Lift one knee, then the other like marching.", "Swing arms naturally.", "Keep breathing steady.")),
        Exercise("j-step-touch", "Step Touch", "Step Touch", 3, "45 sec", 30, "Light cardio, coordination, hips", "Step side to side without jumping.", R.drawable.j_step_touch, exerciseTimerSeconds = 45, howTo = listOf("Stand tall with soft knees.", "Step one foot to the side.", "Bring the other foot in to tap.", "Continue side to side at an easy pace.")),
        Exercise("j-low-impact-jumping-jack", "Low-Impact Jumping Jack", "Low-Impact Jack", 3, "30–45 sec", 30, "Cardio, shoulders, hips", "No jumping. Step out one side at a time.", R.drawable.j_low_impact_jumping_jack, exerciseTimerSeconds = 45, howTo = listOf("Stand tall with arms by your sides.", "Step one foot out while raising arms.", "Step back to center.", "Alternate sides smoothly.")),
        Exercise("j-shadow-boxing", "Shadow Boxing Light", "Shadow Boxing", 3, "45 sec", 30, "Cardio, shoulders, core rotation", "Keep punches light and controlled.", R.drawable.j_shadow_boxing, exerciseTimerSeconds = 45, howTo = listOf("Stand with feet comfortable.", "Keep hands near chest.", "Punch lightly forward and alternate arms.", "Move smoothly and breathe.")),
        Exercise("j-high-knees-low-impact", "High Knees Low Impact", "Low-Impact Knees", 3, "30–45 sec", 30, "Cardio, hip flexors, core", "Lift knees without bouncing or jumping.", R.drawable.j_high_knees_low_impact, exerciseTimerSeconds = 45, howTo = listOf("Stand tall.", "Lift one knee toward hip height if comfortable.", "Lower it and lift the other knee.", "Keep the pace controlled.")),
        Exercise("j-standing-cross-crawl", "Standing Cross Crawl", "Cross Crawl", 2, "12 reps per side", 30, "Coordination, core, balance", "Move slowly and keep balance first.", R.drawable.j_standing_cross_crawl, howTo = listOf("Stand tall.", "Lift one knee and bring the opposite elbow toward it.", "Return to standing.", "Alternate sides with control.")),
        Exercise("j-bear-plank-hold", "Bear Plank Hold", "Bear Plank", 3, "15–25 sec", 45, "Core, shoulders, quads", "Keep knees close to the floor and back flat.", R.drawable.j_bear_plank_hold, exerciseTimerSeconds = 20, howTo = listOf("Start on hands and knees.", "Tuck toes and lift knees slightly from the floor.", "Keep back flat and brace your core.", "Hold for time, then lower slowly."))
    )
)
private val allWorkouts = listOf(workoutA, workoutB, workoutC, workoutD, workoutE, workoutF, workoutG, workoutH, workoutI, workoutJ)

@Composable
fun StrengthMachinesDashboard() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("strength_dashboard_progress", Context.MODE_PRIVATE) }
    val completed = remember { mutableStateMapOf<String, Boolean>() }
    val setsDone = remember { mutableStateMapOf<String, Int>() }
    var warmupDone by rememberSaveable { mutableStateOf(prefs.getBoolean("warmup_done", false)) }
    var selectedWorkoutId by rememberSaveable { mutableStateOf("A") }
    var selectedView by rememberSaveable { mutableStateOf("workouts") }
    var activeTimer by remember { mutableStateOf<ActiveTimer?>(null) }

    LaunchedEffect(Unit) {
        allWorkouts.flatMap { it.exercises }.forEach { exercise ->
            completed[exercise.id] = prefs.getBoolean("completed_${exercise.id}", false)
            setsDone[exercise.id] = prefs.getInt("sets_${exercise.id}", 0)
        }
    }

    LaunchedEffect(activeTimer) {
        val timer = activeTimer ?: return@LaunchedEffect
        if (timer.remaining <= 0) return@LaunchedEffect
        delay(1000)
        activeTimer = timer.copy(remaining = timer.remaining - 1)
    }

    LaunchedEffect(activeTimer?.remaining) {
        val timer = activeTimer ?: return@LaunchedEffect
        if (timer.remaining != 0) return@LaunchedEffect

        when (val action = timer.action) {
            TimerAction.WarmupComplete -> {
                warmupDone = true
                prefs.edit().putBoolean("warmup_done", true).apply()
                activeTimer = null
            }
            is TimerAction.RepSetComplete -> {
                updateExerciseProgress(prefs, action.exerciseId, action.setsDone, action.setsDone >= action.totalSets, setsDone, completed)
                activeTimer = null
            }
            is TimerAction.TimedSetComplete -> {
                val isComplete = action.setsDone >= action.totalSets
                updateExerciseProgress(prefs, action.exerciseId, action.setsDone, isComplete, setsDone, completed)
                activeTimer = if (isComplete) null else ActiveTimer(action.exerciseId, "Rest before next timed set", action.restSeconds, action.restSeconds, TimerAction.RestOnly)
            }
            TimerAction.RestOnly -> activeTimer = null
        }
    }

    val selectedWorkout = allWorkouts.first { it.id == selectedWorkoutId }
    val completedCount = allWorkouts.flatMap { it.exercises }.count { completed[it.id] == true }
    val totalExercises = allWorkouts.sumOf { it.exercises.size }
    val overallPercent = if (totalExercises == 0) 0 else ((completedCount.toFloat() / totalExercises) * 100).toInt()
    val completedWorkouts = allWorkouts.count { workout -> workout.exercises.all { completed[it.id] == true } }

    MaterialTheme {
        Surface(color = pageBg, modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val wide = maxWidth >= 900.dp
                if (wide) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        DashboardSidebar(selectedView, { selectedView = it }, overallPercent, completedWorkouts) {
                            resetAll(prefs, completed, setsDone) { warmupDone = false }
                            activeTimer = null
                        }
                        DashboardContent(
                            selectedView = selectedView,
                            selectedWorkout = selectedWorkout,
                            selectedWorkoutId = selectedWorkoutId,
                            onWorkoutSelect = { selectedWorkoutId = it },
                            warmupDone = warmupDone,
                            activeTimer = activeTimer,
                            onStartWarmup = {
                                warmupDone = false
                                prefs.edit().putBoolean("warmup_done", false).apply()
                                activeTimer = ActiveTimer("warmup", "Time remaining", 7 * 60, 7 * 60, TimerAction.WarmupComplete)
                            },
                            completed = completed,
                            setsDone = setsDone,
                            onStartRest = { exercise ->
                                val nextSets = ((setsDone[exercise.id] ?: 0) + 1).coerceAtMost(exercise.targetSets)
                                activeTimer = ActiveTimer(exercise.id, if (nextSets >= exercise.targetSets) "Final rest timer" else "Rest timer", exercise.restSeconds, exercise.restSeconds, TimerAction.RepSetComplete(exercise.id, nextSets, exercise.targetSets))
                            },
                            onStartTimedSet = { exercise ->
                                val nextSets = ((setsDone[exercise.id] ?: 0) + 1).coerceAtMost(exercise.targetSets)
                                val seconds = exercise.exerciseTimerSeconds ?: 30
                                activeTimer = ActiveTimer(exercise.id, "${exercise.shortName} timer", seconds, seconds, TimerAction.TimedSetComplete(exercise.id, nextSets, exercise.targetSets, exercise.restSeconds))
                            },
                            onToggleComplete = { exercise, isChecked ->
                                if (activeTimer?.exerciseId == exercise.id) activeTimer = null
                                updateExerciseProgress(prefs, exercise.id, if (isChecked) exercise.targetSets else 0, isChecked, setsDone, completed)
                            },
                            onResetWorkout = {
                                activeTimer = null
                                resetWorkout(prefs, selectedWorkout, completed, setsDone)
                            }
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        MobileHeader(
                            selectedWorkoutId = selectedWorkoutId,
                            onWorkoutSelect = { selectedWorkoutId = it },
                            selectedView = selectedView,
                            onViewSelect = { selectedView = it }
                        )
                        DashboardContent(
                            selectedView = selectedView,
                            selectedWorkout = selectedWorkout,
                            selectedWorkoutId = selectedWorkoutId,
                            onWorkoutSelect = { selectedWorkoutId = it },
                            warmupDone = warmupDone,
                            activeTimer = activeTimer,
                            onStartWarmup = {
                                warmupDone = false
                                prefs.edit().putBoolean("warmup_done", false).apply()
                                activeTimer = ActiveTimer("warmup", "Time remaining", 7 * 60, 7 * 60, TimerAction.WarmupComplete)
                            },
                            completed = completed,
                            setsDone = setsDone,
                            onStartRest = { exercise ->
                                val nextSets = ((setsDone[exercise.id] ?: 0) + 1).coerceAtMost(exercise.targetSets)
                                activeTimer = ActiveTimer(exercise.id, if (nextSets >= exercise.targetSets) "Final rest timer" else "Rest timer", exercise.restSeconds, exercise.restSeconds, TimerAction.RepSetComplete(exercise.id, nextSets, exercise.targetSets))
                            },
                            onStartTimedSet = { exercise ->
                                val nextSets = ((setsDone[exercise.id] ?: 0) + 1).coerceAtMost(exercise.targetSets)
                                val seconds = exercise.exerciseTimerSeconds ?: 30
                                activeTimer = ActiveTimer(exercise.id, "${exercise.shortName} timer", seconds, seconds, TimerAction.TimedSetComplete(exercise.id, nextSets, exercise.targetSets, exercise.restSeconds))
                            },
                            onToggleComplete = { exercise, isChecked ->
                                if (activeTimer?.exerciseId == exercise.id) activeTimer = null
                                updateExerciseProgress(prefs, exercise.id, if (isChecked) exercise.targetSets else 0, isChecked, setsDone, completed)
                            },
                            onResetWorkout = {
                                activeTimer = null
                                resetWorkout(prefs, selectedWorkout, completed, setsDone)
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun updateExerciseProgress(
    prefs: android.content.SharedPreferences,
    exerciseId: String,
    newSetsDone: Int,
    isCompleted: Boolean,
    setsDone: androidx.compose.runtime.snapshots.SnapshotStateMap<String, Int>,
    completed: androidx.compose.runtime.snapshots.SnapshotStateMap<String, Boolean>
) {
    setsDone[exerciseId] = newSetsDone
    completed[exerciseId] = isCompleted
    prefs.edit()
        .putInt("sets_$exerciseId", newSetsDone)
        .putBoolean("completed_$exerciseId", isCompleted)
        .apply()
}

private fun resetWorkout(
    prefs: android.content.SharedPreferences,
    workout: Workout,
    completed: androidx.compose.runtime.snapshots.SnapshotStateMap<String, Boolean>,
    setsDone: androidx.compose.runtime.snapshots.SnapshotStateMap<String, Int>
) {
    val editor = prefs.edit()
    workout.exercises.forEach { exercise ->
        completed[exercise.id] = false
        setsDone[exercise.id] = 0
        editor.putBoolean("completed_${exercise.id}", false)
        editor.putInt("sets_${exercise.id}", 0)
    }
    editor.apply()
}

private fun resetAll(
    prefs: android.content.SharedPreferences,
    completed: androidx.compose.runtime.snapshots.SnapshotStateMap<String, Boolean>,
    setsDone: androidx.compose.runtime.snapshots.SnapshotStateMap<String, Int>,
    onWarmupReset: () -> Unit
) {
    val editor = prefs.edit().putBoolean("warmup_done", false)
    allWorkouts.flatMap { it.exercises }.forEach { exercise ->
        completed[exercise.id] = false
        setsDone[exercise.id] = 0
        editor.putBoolean("completed_${exercise.id}", false)
        editor.putInt("sets_${exercise.id}", 0)
    }
    editor.apply()
    onWarmupReset()
}

@Composable
private fun DashboardSidebar(
    selectedView: String,
    onViewSelect: (String) -> Unit,
    overallPercent: Int,
    completedWorkouts: Int,
    onResetAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(255.dp)
            .fillMaxHeight()
            .background(Brush.verticalGradient(listOf(navy, Color(0xFF020617))))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x2934D399)),
                contentAlignment = Alignment.Center
            ) { Text("▮▮", color = Color(0xFFBBF7D0), fontWeight = FontWeight.Black) }
            Text("Strength\nMachines", color = Color.White, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
        }

        NavButton("🏋️ Workouts", selectedView == "workouts") { onViewSelect("workouts") }
        NavButton("📈 Progress", selectedView == "progress") { onViewSelect("progress") }
        NavButton("ⓘ About", selectedView == "about") { onViewSelect("about") }

        Spacer(modifier = Modifier.weight(1f))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)), shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Overall Progress", color = Color.White, fontWeight = FontWeight.Bold)
                ProgressCircle(overallPercent)
                Text("$completedWorkouts of ${allWorkouts.size} workouts completed", color = Color(0xFFCBD5E1), style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = onResetAll, modifier = Modifier.fillMaxWidth()) { Text("Reset progress", color = Color.White) }
            }
        }
    }
}

@Composable
private fun NavButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = if (selected) green else Color.Transparent, contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) { Text(label, fontWeight = FontWeight.Bold) }
}

@Composable
private fun MobileHeader(selectedWorkoutId: String, onWorkoutSelect: (String) -> Unit, selectedView: String, onViewSelect: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().background(navy).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Strength Machines", color = Color.White, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("workouts" to "Workouts", "progress" to "Progress", "about" to "About").forEach { (id, label) ->
                Button(
                    onClick = { onViewSelect(id) },
                    colors = ButtonDefaults.buttonColors(containerColor = if (selectedView == id) green else navySoft),
                    modifier = Modifier.weight(1f)
                ) { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J").forEach { id ->
                WorkoutTab(id, selectedWorkoutId == id, Modifier.weight(1f)) { onWorkoutSelect(id) }
            }
        }
    }
}

@Composable
private fun DashboardContent(
    selectedView: String,
    selectedWorkout: Workout,
    selectedWorkoutId: String,
    onWorkoutSelect: (String) -> Unit,
    warmupDone: Boolean,
    activeTimer: ActiveTimer?,
    onStartWarmup: () -> Unit,
    completed: Map<String, Boolean>,
    setsDone: Map<String, Int>,
    onStartRest: (Exercise) -> Unit,
    onStartTimedSet: (Exercise) -> Unit,
    onToggleComplete: (Exercise, Boolean) -> Unit,
    onResetWorkout: () -> Unit
) {
    val completedThisWorkout = selectedWorkout.exercises.count { completed[it.id] == true }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 260.dp),
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Today", color = green, fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelLarge)
                    Text(
                        if (selectedView == "workouts") selectedWorkout.title else selectedView.replaceFirstChar { it.uppercase() },
                        fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.displaySmall
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J").forEach { id ->
                        WorkoutTab(id, selectedWorkoutId == id) { onWorkoutSelect(id) }
                    }
                }
            }
        }

        if (selectedView == "workouts") {
            item(span = { GridItemSpan(maxLineSpan) }) {
                WarmupHero(selectedWorkout, warmupDone, activeTimer, onStartWarmup)
            }
            item { MiniStat("Schedule", "Mon / Wed / Fri", "Alternate A/B each session") }
            item { MiniStat("Intensity", "2–3 reps in reserve", "Controlled weight, clean form") }
            item { MiniStat("Workout progress", "$completedThisWorkout/${selectedWorkout.exercises.size}", "Exercises completed") }

            itemsIndexed(selectedWorkout.exercises) { index, exercise ->
                ExerciseDashboardCard(
                    index = index,
                    exercise = exercise,
                    completed = completed[exercise.id] == true,
                    setsDone = setsDone[exercise.id] ?: 0,
                    activeTimer = if (activeTimer?.exerciseId == exercise.id) activeTimer else null,
                    anotherTimerRunning = activeTimer != null && activeTimer.exerciseId != exercise.id,
                    onStartRest = { onStartRest(exercise) },
                    onStartTimed = { onStartTimedSet(exercise) },
                    onToggleComplete = { onToggleComplete(exercise, it) }
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                FooterCard(onResetWorkout)
            }
        } else if (selectedView == "progress") {
            item(span = { GridItemSpan(maxLineSpan) }) { ProgressScreen(completed) }
        } else {
            item(span = { GridItemSpan(maxLineSpan) }) { AboutScreen() }
        }
    }
}

@Composable
private fun WorkoutTab(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = if (selected) green else Color.White, contentColor = if (selected) Color.White else Color(0xFF334155)),
        shape = RoundedCornerShape(10.dp)
    ) { Text("Workout $label", fontWeight = FontWeight.Black) }
}

@Composable
private fun WarmupHero(workout: Workout, warmupDone: Boolean, activeTimer: ActiveTimer?, onStartWarmup: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = when (workout.id) { "A" -> R.drawable.a_leg_press; "B" -> R.drawable.b_seated_row; "C" -> R.drawable.c_chest_fly; "D" -> R.drawable.a_plank; else -> R.drawable.e_prone_y_raise }),
                contentDescription = "Workout illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier.weight(0.42f).height(230.dp)
            )
            Column(modifier = Modifier.weight(0.58f).padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text("BEFORE TRAINING", color = green, fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelSmall)
                        Text("Warm-up", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineMedium)
                    }
                    Text(if (warmupDone) "✓ Completed" else "Not done", color = if (warmupDone) green else Color(0xFF92400E), fontWeight = FontWeight.Bold)
                }
                Text("Bike, treadmill, or elliptical — 7 minutes. Then do 1–2 light practice sets.", color = muted)
                if (activeTimer?.exerciseId == "warmup") TimerBox(activeTimer) else Button(onClick = onStartWarmup, enabled = activeTimer == null, colors = ButtonDefaults.buttonColors(containerColor = green)) { Text("Start 7-min warm-up") }
            }
        }
    }
}

@Composable
private fun MiniStat(title: String, value: String, subtitle: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(1.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title.uppercase(), color = muted, fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelSmall)
            Text(value, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = muted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ExerciseDashboardCard(
    index: Int,
    exercise: Exercise,
    completed: Boolean,
    setsDone: Int,
    activeTimer: ActiveTimer?,
    anotherTimerRunning: Boolean,
    onStartRest: () -> Unit,
    onStartTimed: () -> Unit,
    onToggleComplete: (Boolean) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(green), contentAlignment = Alignment.Center) {
                    Text("${index + 1}", color = Color.White, fontWeight = FontWeight.Black)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = completed, onCheckedChange = onToggleComplete, colors = CheckboxDefaults.colors(checkedColor = green))
                    Text(if (completed) "Done" else "Mark", color = green, fontWeight = FontWeight.Bold)
                }
            }
            Image(painter = painterResource(exercise.imageRes), contentDescription = exercise.name, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFF8FAFC)))
            Text(exercise.shortName, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
            Text(exercise.name, color = muted, style = MaterialTheme.typography.bodySmall)
            Text("${exercise.targetSets} sets × ${exercise.reps}", fontWeight = FontWeight.Black)
            Text(exercise.note, color = muted, style = MaterialTheme.typography.bodySmall)
            if (exercise.howTo.isNotEmpty()) {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("How to do it", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        exercise.howTo.forEachIndexed { stepIndex, step ->
                            Text("${stepIndex + 1}. $step", color = muted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            Text("Sets done: $setsDone/${exercise.targetSets}", color = muted, fontWeight = FontWeight.Bold)
            if (activeTimer != null) TimerBox(activeTimer)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = if (exercise.exerciseTimerSeconds == null) onStartRest else onStartTimed,
                    enabled = !completed && activeTimer == null && !anotherTimerRunning,
                    colors = ButtonDefaults.buttonColors(containerColor = green),
                    modifier = Modifier.weight(1f)
                ) { Text(if (exercise.exerciseTimerSeconds == null) "Finish set + rest" else "Start timer", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                OutlinedButton(onClick = { onToggleComplete(false) }, enabled = setsDone > 0 || completed) { Text("Clear") }
            }
        }
    }
}

@Composable
private fun TimerBox(timer: ActiveTimer) {
    val progress = if (timer.totalSeconds == 0) 0f else timer.remaining.toFloat() / timer.totalSeconds.toFloat()
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFBFDFF)), shape = RoundedCornerShape(14.dp)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.size(42.dp).clip(CircleShape).background(green), contentAlignment = Alignment.Center) { Text("⏱", color = Color.White) }
                Column {
                    Text(formatTime(timer.remaining), color = green, fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineSmall)
                    Text(timer.label, color = muted, style = MaterialTheme.typography.bodySmall)
                }
            }
            LinearProgressIndicator(progress = { progress }, color = green, trackColor = Color(0xFFE2E8F0), modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun FooterCard(onResetWorkout: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), elevation = CardDefaults.cardElevation(1.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Safety note", fontWeight = FontWeight.Black)
                Text("Stop if you feel sharp pain. First weeks should be light and focused on technique.", color = muted)
            }
            OutlinedButton(onClick = onResetWorkout) { Text("Reset workout") }
        }
    }
}

@Composable
private fun ProgressScreen(completed: Map<String, Boolean>) {
    val stats = allWorkouts.map { workout ->
        val done = workout.exercises.count { completed[it.id] == true }
        val percent = if (workout.exercises.isEmpty()) 0 else ((done.toFloat() / workout.exercises.size) * 100).toInt()
        Triple(workout.title, done, percent)
    }
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Your progress", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                stats.forEach { (title, done, percent) ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)), modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            ProgressCircle(percent)
                            Text(title, fontWeight = FontWeight.Black)
                            Text("$done exercises complete", color = muted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutScreen() {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("About this program", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineMedium)
            Text("This Android version uses Jetpack Compose: responsive grid cards, local images, timers, saved progress, and automatic completion after the final timer.", color = muted)
            Text("On a phone it becomes a stacked layout. On a tablet it can show a sidebar and multi-column workout grid like the web dashboard. Workout C adds outdoor-machine exercises from your uploaded equipment photos, and Workout D adds no-equipment home-friendly full-body exercises, Workout E focuses on back strength, Workout F adds posture mobility, Workout G adds legs and core stability, Workout H adds recovery stretching, Workout I adds balance/feet/joints, and Workout J adds light cardio/conditioning.", color = muted)
        }
    }
}

@Composable
private fun ProgressCircle(percent: Int) {
    Box(modifier = Modifier.size(108.dp).clip(CircleShape).background(navySoft), contentAlignment = Alignment.Center) {
        Text("$percent%", color = Color.White, fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineSmall)
    }
}

private fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

@Preview(showBackground = true, widthDp = 1100, heightDp = 800)
@Composable
fun StrengthMachinesDashboardPreview() {
    StrengthMachinesDashboard()
}
