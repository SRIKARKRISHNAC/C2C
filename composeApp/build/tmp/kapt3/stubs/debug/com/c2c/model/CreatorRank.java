package com.c2c.model;

import kotlinx.datetime.LocalDate;
import kotlinx.serialization.Serializable;

@kotlinx.serialization.Serializable()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0010\b\u0087\u0081\u0002\u0018\u0000 \u00152\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0015B\u001f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u00a2\u0006\u0002\u0010\u0007R\u0011\u0010\u0005\u001a\u00020\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000bj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014\u00a8\u0006\u0016"}, d2 = {"Lcom/c2c/model/CreatorRank;", "", "minScore", "", "maxScore", "label", "", "(Ljava/lang/String;IJJLjava/lang/String;)V", "getLabel", "()Ljava/lang/String;", "getMaxScore", "()J", "getMinScore", "Bronze", "Silver", "Gold", "Platinum", "Diamond", "Elite", "Legendary", "Icon", "Companion", "composeApp_debug"})
public enum CreatorRank {
    /*public static final*/ Bronze /* = new Bronze(0L, 0L, null) */,
    /*public static final*/ Silver /* = new Silver(0L, 0L, null) */,
    /*public static final*/ Gold /* = new Gold(0L, 0L, null) */,
    /*public static final*/ Platinum /* = new Platinum(0L, 0L, null) */,
    /*public static final*/ Diamond /* = new Diamond(0L, 0L, null) */,
    /*public static final*/ Elite /* = new Elite(0L, 0L, null) */,
    /*public static final*/ Legendary /* = new Legendary(0L, 0L, null) */,
    /*public static final*/ Icon /* = new Icon(0L, 0L, null) */;
    private final long minScore = 0L;
    private final long maxScore = 0L;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String label = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.c2c.model.CreatorRank.Companion Companion = null;
    
    CreatorRank(long minScore, long maxScore, java.lang.String label) {
    }
    
    public final long getMinScore() {
        return 0L;
    }
    
    public final long getMaxScore() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getLabel() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public static kotlin.enums.EnumEntries<com.c2c.model.CreatorRank> getEntries() {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u00c6\u0001\u00a8\u0006\u0006"}, d2 = {"Lcom/c2c/model/CreatorRank$Companion;", "", "()V", "serializer", "Lkotlinx/serialization/KSerializer;", "Lcom/c2c/model/CreatorRank;", "composeApp_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final kotlinx.serialization.KSerializer<com.c2c.model.CreatorRank> serializer() {
            return null;
        }
    }
}