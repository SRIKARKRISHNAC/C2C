package com.c2c.ui.screen;

import androidx.compose.foundation.layout.*;
import androidx.compose.material3.*;
import androidx.compose.runtime.Composable;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.text.font.FontWeight;
import com.c2c.model.GemPackage;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000(\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010 \n\u0000\n\u0002\u0018\u0002\n\u0000\u001a$\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u00032\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00010\u0005H\u0007\u001a@\u0010\u0006\u001a\u00020\u00012\u0006\u0010\u0007\u001a\u00020\b2\f\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00030\n2\f\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00010\f2\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00010\u0005H\u0007\u00a8\u0006\r"}, d2 = {"GemPackageItem", "", "pkg", "Lcom/c2c/model/GemPackage;", "onPurchaseClick", "Lkotlin/Function1;", "GemShopScreen", "currentGems", "", "packages", "", "onBackClick", "Lkotlin/Function0;", "composeApp_debug"})
public final class GemShopScreenKt {
    
    @kotlin.OptIn(markerClass = {androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable()
    public static final void GemShopScreen(int currentGems, @org.jetbrains.annotations.NotNull()
    java.util.List<com.c2c.model.GemPackage> packages, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onBackClick, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.c2c.model.GemPackage, kotlin.Unit> onPurchaseClick) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void GemPackageItem(@org.jetbrains.annotations.NotNull()
    com.c2c.model.GemPackage pkg, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.c2c.model.GemPackage, kotlin.Unit> onPurchaseClick) {
    }
}