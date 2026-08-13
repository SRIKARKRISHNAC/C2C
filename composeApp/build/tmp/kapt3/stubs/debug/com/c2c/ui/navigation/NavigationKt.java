package com.c2c.ui.navigation;

import androidx.compose.runtime.*;
import androidx.navigation.NavType;
import com.c2c.ui.screen.*;
import com.c2c.model.*;
import kotlinx.datetime.LocalDate;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000(\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\u001a4\u0010\u0000\u001a\u00020\u00012\b\u0010\u0002\u001a\u0004\u0018\u00010\u00032\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00010\u00052\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00010\u0007H\u0007\u001a\u0010\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bH\u0002\u001a\u0010\u0010\f\u001a\u00020\u00032\u0006\u0010\r\u001a\u00020\u000bH\u0002\u00a8\u0006\u000e"}, d2 = {"AppNavHost", "", "currentUser", "Lcom/c2c/model/User;", "onLoginSuccess", "Lkotlin/Function1;", "onLogout", "Lkotlin/Function0;", "generateMockPost", "Lcom/c2c/model/Post;", "postId", "", "generateMockUser", "userId", "composeApp_debug"})
public final class NavigationKt {
    
    @androidx.compose.runtime.Composable()
    public static final void AppNavHost(@org.jetbrains.annotations.Nullable()
    com.c2c.model.User currentUser, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.c2c.model.User, kotlin.Unit> onLoginSuccess, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onLogout) {
    }
    
    private static final com.c2c.model.User generateMockUser(java.lang.String userId) {
        return null;
    }
    
    private static final com.c2c.model.Post generateMockPost(java.lang.String postId) {
        return null;
    }
}