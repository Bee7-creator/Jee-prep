package com.bubblefloat.jee

import android.content.Context
import org.json.JSONArray

/** Loads questions from assets/questions_jee.json; falls back to SampleData if missing/corrupt. */
object QuestionRepo {

    fun load(context: Context): List<Question> {
        return try {
            val raw = context.assets.open("questions_jee.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            List(arr.length()) { i -> arr.getJSONObject(i).toQuestion() }
        } catch (e: Exception) {
            SampleData.fallbackQuestions
        }
    }

    private fun org.json.JSONObject.toQuestion() = Question(
        id = getString("id"),
        subject = getString("subject"),
        chapter = getString("chapter"),
        year = getInt("year"),
        isOutOfSyllabus = optBoolean("isOutOfSyllabus", false),
        prompt = getString("prompt"),
        options = getJSONArray("options").let { a -> List(a.length()) { a.getString(it) } },
        correctIndex = getInt("correctIndex"),
        hint1Formula = getString("hint1Formula"),
        hint2FirstStep = getString("hint2FirstStep"),
        solutionStandard = getString("solutionStandard"),
        solutionShortcut = getString("solutionShortcut"),
    )
}
