package com.flatrock.famousquotequiz

import android.app.Application
import com.flatrock.famousquotequiz.domain.usecase.quiz.ClearQuizOnLogoutUseCase
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class QuizApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Inject
    lateinit var clearQuizOnLogout: ClearQuizOnLogoutUseCase

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch(start = CoroutineStart.UNDISPATCHED) { clearQuizOnLogout() }
    }
}
