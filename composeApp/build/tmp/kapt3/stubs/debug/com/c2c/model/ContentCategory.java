package com.c2c.model;

import kotlinx.datetime.LocalDateTime;
import kotlinx.serialization.Serializable;

@kotlinx.serialization.Serializable()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0012\b\u0087\u0081\u0002\u0018\u0000 \u00122\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0012B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011\u00a8\u0006\u0013"}, d2 = {"Lcom/c2c/model/ContentCategory;", "", "(Ljava/lang/String;I)V", "Education", "Entertainment", "Technology", "Lifestyle", "Gaming", "Music", "Art", "Science", "Business", "Health", "Travel", "Food", "Fashion", "Sports", "Other", "Companion", "composeApp_debug"})
public enum ContentCategory {
    /*public static final*/ Education /* = new Education() */,
    /*public static final*/ Entertainment /* = new Entertainment() */,
    /*public static final*/ Technology /* = new Technology() */,
    /*public static final*/ Lifestyle /* = new Lifestyle() */,
    /*public static final*/ Gaming /* = new Gaming() */,
    /*public static final*/ Music /* = new Music() */,
    /*public static final*/ Art /* = new Art() */,
    /*public static final*/ Science /* = new Science() */,
    /*public static final*/ Business /* = new Business() */,
    /*public static final*/ Health /* = new Health() */,
    /*public static final*/ Travel /* = new Travel() */,
    /*public static final*/ Food /* = new Food() */,
    /*public static final*/ Fashion /* = new Fashion() */,
    /*public static final*/ Sports /* = new Sports() */,
    /*public static final*/ Other /* = new Other() */;
    @org.jetbrains.annotations.NotNull()
    public static final com.c2c.model.ContentCategory.Companion Companion = null;
    
    ContentCategory() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public static kotlin.enums.EnumEntries<com.c2c.model.ContentCategory> getEntries() {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u00c6\u0001\u00a8\u0006\u0006"}, d2 = {"Lcom/c2c/model/ContentCategory$Companion;", "", "()V", "serializer", "Lkotlinx/serialization/KSerializer;", "Lcom/c2c/model/ContentCategory;", "composeApp_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final kotlinx.serialization.KSerializer<com.c2c.model.ContentCategory> serializer() {
            return null;
        }
    }
}