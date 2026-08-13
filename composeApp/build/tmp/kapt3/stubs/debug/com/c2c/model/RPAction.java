package com.c2c.model;

import kotlinx.datetime.LocalDate;
import kotlinx.serialization.Serializable;

@kotlinx.serialization.Serializable()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0002\b\u0012\b\u0087\u0081\u0002\u0018\u0000 \u00142\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0014B\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013\u00a8\u0006\u0015"}, d2 = {"Lcom/c2c/model/RPAction;", "", "points", "", "(Ljava/lang/String;II)V", "getPoints", "()I", "View", "Like", "Save", "Share", "MeaningfulComment", "Follow", "ProfileVisit", "ConfirmedReport", "SpamActivity", "FakeEngagement", "Harassment", "CopyrightStrike", "HateSpeech", "Companion", "composeApp_debug"})
public enum RPAction {
    /*public static final*/ View /* = new View(0) */,
    /*public static final*/ Like /* = new Like(0) */,
    /*public static final*/ Save /* = new Save(0) */,
    /*public static final*/ Share /* = new Share(0) */,
    /*public static final*/ MeaningfulComment /* = new MeaningfulComment(0) */,
    /*public static final*/ Follow /* = new Follow(0) */,
    /*public static final*/ ProfileVisit /* = new ProfileVisit(0) */,
    /*public static final*/ ConfirmedReport /* = new ConfirmedReport(0) */,
    /*public static final*/ SpamActivity /* = new SpamActivity(0) */,
    /*public static final*/ FakeEngagement /* = new FakeEngagement(0) */,
    /*public static final*/ Harassment /* = new Harassment(0) */,
    /*public static final*/ CopyrightStrike /* = new CopyrightStrike(0) */,
    /*public static final*/ HateSpeech /* = new HateSpeech(0) */;
    private final int points = 0;
    @org.jetbrains.annotations.NotNull()
    public static final com.c2c.model.RPAction.Companion Companion = null;
    
    RPAction(int points) {
    }
    
    public final int getPoints() {
        return 0;
    }
    
    @org.jetbrains.annotations.NotNull()
    public static kotlin.enums.EnumEntries<com.c2c.model.RPAction> getEntries() {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u00c6\u0001\u00a8\u0006\u0006"}, d2 = {"Lcom/c2c/model/RPAction$Companion;", "", "()V", "serializer", "Lkotlinx/serialization/KSerializer;", "Lcom/c2c/model/RPAction;", "composeApp_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final kotlinx.serialization.KSerializer<com.c2c.model.RPAction> serializer() {
            return null;
        }
    }
}