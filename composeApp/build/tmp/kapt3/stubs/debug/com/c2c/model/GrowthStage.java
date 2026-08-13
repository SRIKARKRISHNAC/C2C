package com.c2c.model;

import kotlinx.serialization.Serializable;

@kotlinx.serialization.Serializable()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u000b\b\u0087\u0081\u0002\u0018\u0000 \u000b2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u000bB\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\n\u00a8\u0006\f"}, d2 = {"Lcom/c2c/model/GrowthStage;", "", "(Ljava/lang/String;I)V", "Seed", "Sprouting", "Growing", "Blooming", "Cascading", "Steady", "Wilting", "Fossil", "Companion", "composeApp_debug"})
public enum GrowthStage {
    /*public static final*/ Seed /* = new Seed() */,
    /*public static final*/ Sprouting /* = new Sprouting() */,
    /*public static final*/ Growing /* = new Growing() */,
    /*public static final*/ Blooming /* = new Blooming() */,
    /*public static final*/ Cascading /* = new Cascading() */,
    /*public static final*/ Steady /* = new Steady() */,
    /*public static final*/ Wilting /* = new Wilting() */,
    /*public static final*/ Fossil /* = new Fossil() */;
    @org.jetbrains.annotations.NotNull()
    public static final com.c2c.model.GrowthStage.Companion Companion = null;
    
    GrowthStage() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public static kotlin.enums.EnumEntries<com.c2c.model.GrowthStage> getEntries() {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u00c6\u0001\u00a8\u0006\u0006"}, d2 = {"Lcom/c2c/model/GrowthStage$Companion;", "", "()V", "serializer", "Lkotlinx/serialization/KSerializer;", "Lcom/c2c/model/GrowthStage;", "composeApp_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final kotlinx.serialization.KSerializer<com.c2c.model.GrowthStage> serializer() {
            return null;
        }
    }
}