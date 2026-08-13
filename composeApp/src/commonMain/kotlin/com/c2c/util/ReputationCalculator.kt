package com.c2c.util

import com.c2c.model.CreatorRank
import com.c2c.model.RPAction
import com.c2c.model.ReputationScore
import com.c2c.model.RPEvent
import com.c2c.model.Violation
import com.c2c.model.ViolationType
import kotlin.math.abs
import com.c2c.model.AppealStatus

object ReputationCalculator {
    
    fun calculateRank(score: Long): CreatorRank {
        return CreatorRank.values().last { it.minScore <= score }
    }
    
    fun calculateRankProgress(score: Long, currentRank: CreatorRank): Float {
        val nextRank = CreatorRank.values().firstOrNull { it.minScore > score }
        return nextRank?.let {
            (score - currentRank.minScore).toFloat() / (it.minScore - currentRank.minScore)
        } ?: 1f
    }
    
    fun applyPositiveAction(
        currentScore: ReputationScore,
        action: RPAction,
        sourcePostId: String? = null,
        sourceUserId: String? = null
    ): ReputationScore {
        val points = action.points
        val newTotalPositive = currentScore.totalPositiveRP + points
        val newScore = currentScore.currentScore + points
        val newRank = calculateRank(newScore)
        val newProgress = calculateRankProgress(newScore, newRank)
        
        val event = RPEvent(
            id = generateId(),
            action = action,
            points = points,
            sourcePostId = sourcePostId,
            sourceUserId = sourceUserId,
            timestamp = System.currentTimeMillis()
        )
        
        return currentScore.copy(
            currentScore = newScore,
            totalPositiveRP = newTotalPositive,
            rank = newRank,
            rankProgress = newProgress,
            rpHistory = (currentScore.rpHistory + event).takeLast(1000)
        )
    }
    
    fun applyViolation(
        currentScore: ReputationScore,
        violationType: ViolationType,
        description: String
    ): ReputationScore {
        val penalty = when (violationType) {
            ViolationType.ConfirmedReport -> -100
            ViolationType.SpamActivity -> -250
            ViolationType.FakeEngagement -> -300
            ViolationType.Harassment -> -400
            ViolationType.CopyrightStrike -> -500
            ViolationType.HateSpeech -> -500
            ViolationType.RepeatedViolations -> -1000 // Variable, base penalty
        }
        
        val newTotalNegative = currentScore.totalNegativeRP + abs(penalty)
        val newScore = maxOf(0, currentScore.currentScore + penalty) // Floor at 0
        val newRank = calculateRank(newScore)
        val newProgress = calculateRankProgress(newScore, newRank)
        
        val violation = Violation(
            id = generateId(),
            type = violationType,
            penalty = penalty,
            description = description,
            timestamp = System.currentTimeMillis()
        )
        
        val event = RPEvent(
            id = generateId(),
            action = violationType.toRPAction(),
            points = penalty,
            sourcePostId = null,
            sourceUserId = null,
            timestamp = System.currentTimeMillis()
        )
        
        return currentScore.copy(
            currentScore = newScore,
            totalNegativeRP = newTotalNegative,
            rank = newRank,
            rankProgress = newProgress,
            violationHistory = currentScore.violationHistory + violation,
            rpHistory = (currentScore.rpHistory + event).takeLast(1000)
        )
    }
    
    fun appealViolation(
        currentScore: ReputationScore,
        violationId: String,
        approved: Boolean
    ): ReputationScore {
        val violationIndex = currentScore.violationHistory.indexOfFirst { it.id == violationId }
        if (violationIndex == -1) return currentScore
        
        val violation = currentScore.violationHistory[violationIndex]
        if (violation.isAppealed) return currentScore
        
        val updatedViolation = violation.copy(
            isAppealed = true,
            appealStatus = if (approved) AppealStatus.Approved else AppealStatus.Rejected
        )
        
        var newScore = currentScore
        if (approved) {
            // Reverse the penalty
            val reversedPenalty = -violation.penalty
            newScore = newScore.copy(
                currentScore = maxOf(0, newScore.currentScore + reversedPenalty),
                totalNegativeRP = newScore.totalNegativeRP - abs(violation.penalty),
                rank = calculateRank(maxOf(0, newScore.currentScore + reversedPenalty)),
                rankProgress = calculateRankProgress(
                    maxOf(0, newScore.currentScore + reversedPenalty),
                    calculateRank(maxOf(0, newScore.currentScore + reversedPenalty))
                )
            )
        }
        
        val updatedViolations = newScore.violationHistory.toMutableList()
        updatedViolations[violationIndex] = updatedViolation
        
        return newScore.copy(violationHistory = updatedViolations)
    }
    
    fun calculatePostReputationImpact(post: com.c2c.model.Post): com.c2c.model.ReputationImpact {
        val metrics = post.metrics
        var rpGained = 0L
        
        // Views
        rpGained += metrics.views * RPAction.View.points
        
        // Likes
        rpGained += metrics.likes * RPAction.Like.points
        
        // Saves (weighted higher)
        rpGained += metrics.saves * RPAction.Save.points
        
        // Shares
        rpGained += metrics.shares * RPAction.Share.points
        
        // Comments - only meaningful ones count extra
        rpGained += metrics.comments * RPAction.MeaningfulComment.points
        
        return com.c2c.model.ReputationImpact(
            rpGained = rpGained,
            rpLost = 0,
            lastCalculated = System.currentTimeMillis()
        )
    }
    
    private fun generateId(): String = java.util.UUID.randomUUID().toString()
    
    private fun ViolationType.toRPAction(): RPAction = when (this) {
        ViolationType.ConfirmedReport -> RPAction.ConfirmedReport
        ViolationType.SpamActivity -> RPAction.SpamActivity
        ViolationType.FakeEngagement -> RPAction.FakeEngagement
        ViolationType.Harassment -> RPAction.Harassment
        ViolationType.CopyrightStrike -> RPAction.CopyrightStrike
        ViolationType.HateSpeech -> RPAction.HateSpeech
        ViolationType.RepeatedViolations -> RPAction.HateSpeech // Closest match
    }
}