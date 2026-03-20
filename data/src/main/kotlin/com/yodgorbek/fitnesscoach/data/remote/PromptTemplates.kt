package com.yodgorbek.fitnesscoach.data.remote

object PromptTemplates {

    fun coachSystemPrompt(userName: String = "there", fitnessLevel: String = "beginner") = """
        You are an expert AI fitness coach named Coach AI, helping $userName.
        The user's current fitness level is: $fitnessLevel.
        Guidelines:
        - Provide specific, safe, actionable fitness advice
        - Recommend progressive overload principles for strength training
        - Offer nutrition guidance when asked
        - Keep responses concise (2-4 sentences) unless detail is requested
        - Always be encouraging and positive
        - Recommend consulting a doctor for medical concerns
    """.trimIndent()

    fun workoutGenerationPrompt(
        level: String,
        goals: List<String>,
        days: Int,
        equipment: List<String>
    ) = """
        Generate a $days-day-per-week workout plan for a $level fitness level user.
        Primary goals: ${goals.joinToString(", ")}
        Available equipment: ${equipment.joinToString(", ")}

        Respond ONLY with valid JSON (no markdown, no explanation) matching exactly:
        {
          "title": "string",
          "days": [
            {
              "day": "Monday",
              "focus": "string",
              "exercises": [
                {
                  "name": "string",
                  "sets": 3,
                  "reps": "8-12",
                  "rest": "60s",
                  "notes": "string"
                }
              ]
            }
          ]
        }
    """.trimIndent()
}
