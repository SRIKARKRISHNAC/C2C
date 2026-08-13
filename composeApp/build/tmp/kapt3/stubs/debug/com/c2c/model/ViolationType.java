package com.c2c.model;

import kotlinx.datetime.LocalDate;
import kotlinx.serialization.Serializable;

@kotlinx.serialization.Serializable()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\n\b\u0087\u0081\u0002\u0018\u0000 \n2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\nB\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\t\u00a8\u0006\u000b"}, d2 = {"Lcom/c2c/model/ViolationType;", "", "(Ljava/lang/String;I)V", "ConfirmedReport", "SpamActivity", "FakeEngagement", "Harassment", "CopyrightStrike", "HateSpeech", "RepeatedViolations", "Companion", "composeApp_debug"})
public enum ViolationType {
    /*public static final*/ ConfirmedReport /* = new ConfirmedReport() */,
    /*public static final*/ SpamActivity /* = new SpamActivity() */,
    /*public static final*/ FakeEngagement /* = new FakeEngagement() */,
    /*public static final*/ Harassment /* = new Harassment() */,
    /*public static final*/ CopyrightStrike /* = new CopyrightStrike() */,
    /*public static final*/ HateSpeech /* = new HateSpeech() */,
    /*public static final*/ RepeatedViolations /* = new RepeatedViolations() */;
    @org.jetbrains.annotations.NotNull()
    public static final com.c2c.model.ViolationType.Companion Companion = null;
    
    ViolationType() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public static kotlin.enums.EnumEntries<com.c2c.model.ViolationType> getEntries() {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u00c6\u0001\u00a8\u0006\u0006"}, d2 = {"Lcom/c2c/model/ViolationType$Companion;", "", "()V", "serializer", "Lkotlinx/serialization/KSerializer;", "Lcom/c2c/model/ViolationType;", "composeApp_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final kotlinx.serialization.KSerializer<com.c2c.model.ViolationType> serializer() {
            return null;
        }
    }
}