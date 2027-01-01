package com.bubblefloat.jee

import android.content.SharedPreferences

/**
 * Lightweight persistence over the existing `jee_mvp` SharedPreferences — chosen over Room
 * for Step 1 (1 file, 0 new dependencies). All keys are per-question unless noted.
 */
class LocalStore(private val prefs: SharedPreferences) {

    fun answer(id: String): Int = prefs.getInt("ans_$id", -1)
    fun saveAnswer(id: String, v: Int) = prefs.edit().putInt("ans_$id", v).apply()

    fun hintStep(id: String): Int = prefs.getInt("hint_$id", 0)
    fun saveHintStep(id: String, v: Int) = prefs.edit().putInt("hint_$id", v).apply()

    fun mistakeTag(id: String): String = prefs.getString("tag_$id", "") ?: ""
    fun saveMistakeTag(id: String, v: String) = prefs.edit().putString("tag_$id", v).apply()

    fun elapsed(id: String): Int = prefs.getInt("time_$id", 0)
    fun saveElapsed(id: String, v: Int) = prefs.edit().putInt("time_$id", v).apply()

    fun note(id: String): String = prefs.getString("note_$id", "") ?: ""
    fun saveNote(id: String, v: String) = prefs.edit().putString("note_$id", v).apply()

    fun noteAsHint(): Boolean = prefs.getBoolean("note_as_hint", false)
    fun saveNoteAsHint(v: Boolean) = prefs.edit().putBoolean("note_as_hint", v).apply()
}
