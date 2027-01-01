package com.bubblefloat.jee

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import com.bubblefloat.jee.ui.theme.JeeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JeeTheme {
                val questions = remember { QuestionRepo.load(applicationContext) }
                PracticeScreen(questions)
            }
        }
    }
}
