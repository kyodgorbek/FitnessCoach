package com.yodgorbek.fitnesscoach.data.repository

import com.yodgorbek.fitnesscoach.domain.model.ExerciseDefinition
import com.yodgorbek.fitnesscoach.domain.repository.ExerciseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class StaticExerciseRepository : ExerciseRepository {
    
    // 🏋️‍♂️ Master Catalog (Commercial Grade Selection)
    private val masterCatalog = listOf(
        ExerciseDefinition("Bench Press", "Chest", "Barbell", "Pectorals", "https://www.youtube.com/watch?v=tuwHzzDosGc"),
        ExerciseDefinition("Deadlift", "Lower Body", "Barbell", "Hamstrings/Back", "https://www.youtube.com/watch?v=op9kVnSso6Q"),
        ExerciseDefinition("Squat", "Lower Body", "Barbell", "Quads/Glutes", "https://www.youtube.com/watch?v=gcNh17Ckjgg"),
        ExerciseDefinition("Overhead Press", "Shoulders", "Barbell", "Deltoids", "https://www.youtube.com/watch?v=2yjwxt_Zyko"),
        ExerciseDefinition("Barbell Row", "Back", "Barbell", "Lats", "https://www.youtube.com/watch?v=9efgcAjQW7E"),
        ExerciseDefinition("Push-ups", "Chest", "Bodyweight", "Pectorals", "https://www.youtube.com/watch?v=IODxDxX7oi4"),
        ExerciseDefinition("Pull-ups", "Back", "Bodyweight", "Lats", "https://www.youtube.com/watch?v=eGo4IYlbE5g"),
        ExerciseDefinition("Planks", "Core", "Bodyweight", "Abs", "https://www.youtube.com/watch?v=ASdvN_XEl_c"),
        ExerciseDefinition("Bicep Curls", "Arms", "Dumbbell", "Biceps", "https://www.youtube.com/watch?v=ykJmrZ5v0Oo"),
        ExerciseDefinition("Tricep Dips", "Arms", "Bodyweight", "Triceps", "https://www.youtube.com/watch?v=2z8JmcrW-As"),
        ExerciseDefinition("Lunges", "Lower Body", "Bodyweight", "Quads", "https://www.youtube.com/watch?v=QOVaHwm-Q6U"),
        ExerciseDefinition("Russian Twists", "Core", "Bodyweight", "Obliques", "https://www.youtube.com/watch?v=wj9U0Nn13X4"),
        ExerciseDefinition("Face Pulls", "Shoulders", "Cable", "Rear Delts", "https://www.youtube.com/watch?v=rep-qVOkqgk"),
        ExerciseDefinition("Leg Extensions", "Lower Body", "Machine", "Quads", "https://www.youtube.com/watch?v=YyvSfVLYAqo"),
        ExerciseDefinition("Hamstring Curls", "Lower Body", "Machine", "Hamstrings", "https://www.youtube.com/watch?v=n5Aclf3VnVs"),
        ExerciseDefinition("Lateral Raises", "Shoulders", "Dumbbell", "Side Delts", "https://www.youtube.com/watch?v=3VcKaXpzqRo"),
        ExerciseDefinition("Calf Raises", "Lower Body", "Bodyweight", "Calves", "https://www.youtube.com/watch?v=gwLzBJYoWlI"),
        ExerciseDefinition("Lat Pulldown", "Back", "Machine", "Lats", "https://www.youtube.com/watch?v=CAwf7n6Luuc"),
        ExerciseDefinition("Arnold Press", "Shoulders", "Dumbbell", "Deltoids", "https://www.youtube.com/watch?v=6Z15_WdXmVw"),
        ExerciseDefinition("Diamond Pushups", "Arms", "Bodyweight", "Triceps", "https://www.youtube.com/watch?v=J0DnG1_S92I")
    )

    override fun getAllExercises(): Flow<List<ExerciseDefinition>> = flowOf(masterCatalog)

    override fun getExercisesByMuscle(muscle: String): Flow<List<ExerciseDefinition>> {
        return flowOf(masterCatalog.filter { it.bodyPart.equals(muscle, ignoreCase = true) })
    }
}
