package com.c2c.util;

import com.c2c.model.CreatorRank;
import com.c2c.model.RPAction;
import com.c2c.model.ReputationScore;
import com.c2c.model.RPEvent;
import com.c2c.model.Violation;
import com.c2c.model.ViolationType;
import com.c2c.model.AppealStatus;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0004\b\u00c7\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u001e\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tJ.\u0010\n\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u000b\u001a\u00020\f2\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\u00072\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u0007J\u001e\u0010\u000f\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0007J\u000e\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016J\u000e\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aJ\u0016\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001d\u001a\u00020\u0018J\b\u0010\u001e\u001a\u00020\u0007H\u0002J\f\u0010\u001f\u001a\u00020\f*\u00020\u0011H\u0002\u00a8\u0006 "}, d2 = {"Lcom/c2c/util/ReputationCalculator;", "", "()V", "appealViolation", "Lcom/c2c/model/ReputationScore;", "currentScore", "violationId", "", "approved", "", "applyPositiveAction", "action", "Lcom/c2c/model/RPAction;", "sourcePostId", "sourceUserId", "applyViolation", "violationType", "Lcom/c2c/model/ViolationType;", "description", "calculatePostReputationImpact", "Lcom/c2c/model/ReputationImpact;", "post", "Lcom/c2c/model/Post;", "calculateRank", "Lcom/c2c/model/CreatorRank;", "score", "", "calculateRankProgress", "", "currentRank", "generateId", "toRPAction", "composeApp_debug"})
public final class ReputationCalculator {
    @org.jetbrains.annotations.NotNull()
    public static final com.c2c.util.ReputationCalculator INSTANCE = null;
    
    private ReputationCalculator() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.c2c.model.CreatorRank calculateRank(long score) {
        return null;
    }
    
    public final float calculateRankProgress(long score, @org.jetbrains.annotations.NotNull()
    com.c2c.model.CreatorRank currentRank) {
        return 0.0F;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.c2c.model.ReputationScore applyPositiveAction(@org.jetbrains.annotations.NotNull()
    com.c2c.model.ReputationScore currentScore, @org.jetbrains.annotations.NotNull()
    com.c2c.model.RPAction action, @org.jetbrains.annotations.Nullable()
    java.lang.String sourcePostId, @org.jetbrains.annotations.Nullable()
    java.lang.String sourceUserId) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.c2c.model.ReputationScore applyViolation(@org.jetbrains.annotations.NotNull()
    com.c2c.model.ReputationScore currentScore, @org.jetbrains.annotations.NotNull()
    com.c2c.model.ViolationType violationType, @org.jetbrains.annotations.NotNull()
    java.lang.String description) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.c2c.model.ReputationScore appealViolation(@org.jetbrains.annotations.NotNull()
    com.c2c.model.ReputationScore currentScore, @org.jetbrains.annotations.NotNull()
    java.lang.String violationId, boolean approved) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.c2c.model.ReputationImpact calculatePostReputationImpact(@org.jetbrains.annotations.NotNull()
    com.c2c.model.Post post) {
        return null;
    }
    
    private final java.lang.String generateId() {
        return null;
    }
    
    private final com.c2c.model.RPAction toRPAction(com.c2c.model.ViolationType $this$toRPAction) {
        return null;
    }
}