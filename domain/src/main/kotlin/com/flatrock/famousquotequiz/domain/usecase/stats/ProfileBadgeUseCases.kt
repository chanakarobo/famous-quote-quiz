package com.flatrock.famousquotequiz.domain.usecase.stats

import com.flatrock.famousquotequiz.domain.repository.StatsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

// true while the Profile tab should show its badge
class ObserveProfileBadgeUseCase @Inject constructor(
    private val statsRepository: StatsRepository,
) {
    operator fun invoke(): Flow<Boolean> = statsRepository.observeHasUnseenResult()
}

// when the user opens the Profile tab, hides the badge
class MarkProfileSeenUseCase @Inject constructor(
    private val statsRepository: StatsRepository,
) {
    suspend operator fun invoke() = statsRepository.markResultSeen()
}
