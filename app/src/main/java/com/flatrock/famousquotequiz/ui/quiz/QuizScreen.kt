package com.flatrock.famousquotequiz.ui.quiz

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.flatrock.famousquotequiz.ui.theme.FamousQuoteQuizTheme

@Composable
fun QuizScreen(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Quiz")
    }
}

@Preview(showBackground = true)
@Composable
private fun QuizScreenPreview() {
    FamousQuoteQuizTheme { QuizScreen() }
}
