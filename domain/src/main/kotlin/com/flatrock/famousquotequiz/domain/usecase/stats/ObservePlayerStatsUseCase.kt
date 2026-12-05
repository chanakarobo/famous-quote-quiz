package com.flatrock.famousquotequiz.domain.usecase.stats

import com.flatrock.famousquotequiz.domain.model.PlayerStats
import com.flatrock.famousquotequiz.domain.repository.StatsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePlayerStatsUseCase @Inject constructor(
    private val statsRepository: StatsRepository,
) {
    operator fun invoke(): Flow<PlayerStats> = statsRepository.observeStats()
}
