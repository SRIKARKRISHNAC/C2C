package com.c2c.model;

import kotlinx.datetime.LocalDateTime;
import kotlinx.serialization.Serializable;

@kotlinx.serialization.Serializable()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u000e\b\u0087\u0081\u0002\u0018\u0000 \u000e2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u000eB\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\r\u00a8\u0006\u000f"}, d2 = {"Lcom/c2c/model/NotificationType;", "", "(Ljava/lang/String;I)V", "Like", "Comment", "Save", "Share", "Follow", "Mention", "ReputationChange", "RankUp", "Violation", "GemReceived", "System", "Companion", "composeApp_debug"})
public enum NotificationType {
    /*public static final*/ Like /* = new Like() */,
    /*public static final*/ Comment /* = new Comment() */,
    /*public static final*/ Save /* = new Save() */,
    /*public static final*/ Share /* = new Share() */,
    /*public static final*/ Follow /* = new Follow() */,
    /*public static final*/ Mention /* = new Mention() */,
    /*public static final*/ ReputationChange /* = new ReputationChange() */,
    /*public static final*/ RankUp /* = new RankUp() */,
    /*public static final*/ Violation /* = new Violation() */,
    /*public static final*/ GemReceived /* = new GemReceived() */,
    /*public static final*/ System /* = new System() */;
    @org.jetbrains.annotations.NotNull()
    public static final com.c2c.model.NotificationType.Companion Companion = null;
    
    NotificationType() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public static kotlin.enums.EnumEntries<com.c2c.model.NotificationType> getEntries() {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u00c6\u0001\u00a8\u0006\u0006"}, d2 = {"Lcom/c2c/model/NotificationType$Companion;", "", "()V", "serializer", "Lkotlinx/serialization/KSerializer;", "Lcom/c2c/model/NotificationType;", "composeApp_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final kotlinx.serialization.KSerializer<com.c2c.model.NotificationType> serializer() {
            return null;
        }
    }
}