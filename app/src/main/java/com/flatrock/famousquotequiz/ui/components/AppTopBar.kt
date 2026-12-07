package com.flatrock.famousquotequiz.ui.components

import androidx.annotation.StringRes
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.flatrock.famousquotequiz.R
import com.flatrock.famousquotequiz.ui.theme.FamousQuoteQuizTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(@StringRes titleRes: Int) {
    TopAppBar(
        title = { Text(stringResource(titleRes)) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun AppTopBarPreview() {
    FamousQuoteQuizTheme { AppTopBar(R.string.tab_quiz) }
}
