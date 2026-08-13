package com.c2c.ui.screen;

import androidx.compose.foundation.layout.*;
import androidx.compose.material.icons.Icons;
import androidx.compose.material.icons.filled.*;
import androidx.compose.material3.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.vector.ImageVector;
import androidx.compose.ui.text.font.FontWeight;
import com.c2c.model.*;
import com.c2c.ui.component.*;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000N\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\t\n\u0000\u001a\"\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u0007H\u0007\u001a4\u0010\b\u001a\u00020\u00012\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00010\u000e2\f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00010\u000eH\u0007\u001a\u0018\u0010\u0010\u001a\u00020\u00012\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0011\u001a\u00020\u0005H\u0007\u001a\u001e\u0010\u0012\u001a\u00020\u00012\u0006\u0010\u000b\u001a\u00020\f2\f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00010\u000eH\u0007\u001a*\u0010\u0013\u001a\u00020\u00012\u0006\u0010\u0014\u001a\u00020\u00052\u0006\u0010\u0011\u001a\u00020\u00052\u0006\u0010\u0015\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u0007H\u0007\u001a\b\u0010\u0016\u001a\u00020\u0001H\u0007\u001a\b\u0010\u0017\u001a\u00020\u0001H\u0007\u001a4\u0010\u0018\u001a\u00020\u00012\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0011\u001a\u00020\u00052\u0006\u0010\u0019\u001a\u00020\u001a2\b\b\u0002\u0010\u0006\u001a\u00020\u0007H\u0007\u00f8\u0001\u0000\u00a2\u0006\u0004\b\u001b\u0010\u001c\u001a\u0010\u0010\u001d\u001a\u00020\u00012\u0006\u0010\u001e\u001a\u00020\nH\u0007\u001a\u0016\u0010\u001f\u001a\u00020\u00012\f\u0010 \u001a\b\u0012\u0004\u0012\u00020\"0!H\u0007\u001a\f\u0010#\u001a\u00020\u0005*\u00020$H\u0002\u001a\f\u0010%\u001a\u00020\u0005*\u00020&H\u0002\u0082\u0002\u0007\n\u0005\b\u00a1\u001e0\u0001\u00a8\u0006\'"}, d2 = {"ActionIcon", "", "icon", "Landroidx/compose/ui/graphics/vector/ImageVector;", "label", "", "modifier", "Landroidx/compose/ui/Modifier;", "CreatorDashboardScreen", "reputationScore", "Lcom/c2c/model/ReputationScore;", "earnings", "Lcom/c2c/model/CreatorEarnings;", "onBackClick", "Lkotlin/Function0;", "onPayoutClick", "EarningItem", "value", "EarningsOverviewCard", "MetricCard", "title", "trend", "PerformanceMetricsGrid", "QuickActionsCard", "RPDetail", "color", "Landroidx/compose/ui/graphics/Color;", "RPDetail-9LQNqLg", "(Ljava/lang/String;Ljava/lang/String;JLandroidx/compose/ui/Modifier;)V", "ReputationOverviewCard", "score", "ViolationHistoryCard", "violations", "", "Lcom/c2c/model/Violation;", "formatCurrency", "", "kFormat", "", "composeApp_debug"})
public final class CreatorDashboardScreenKt {
    
    @kotlin.OptIn(markerClass = {androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable()
    public static final void CreatorDashboardScreen(@org.jetbrains.annotations.NotNull()
    com.c2c.model.ReputationScore reputationScore, @org.jetbrains.annotations.NotNull()
    com.c2c.model.CreatorEarnings earnings, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onBackClick, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onPayoutClick) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void ReputationOverviewCard(@org.jetbrains.annotations.NotNull()
    com.c2c.model.ReputationScore score) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void EarningsOverviewCard(@org.jetbrains.annotations.NotNull()
    com.c2c.model.CreatorEarnings earnings, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onPayoutClick) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void EarningItem(@org.jetbrains.annotations.NotNull()
    java.lang.String label, @org.jetbrains.annotations.NotNull()
    java.lang.String value) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void PerformanceMetricsGrid() {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void MetricCard(@org.jetbrains.annotations.NotNull()
    java.lang.String title, @org.jetbrains.annotations.NotNull()
    java.lang.String value, @org.jetbrains.annotations.NotNull()
    java.lang.String trend, @org.jetbrains.annotations.NotNull()
    androidx.compose.ui.Modifier modifier) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void ViolationHistoryCard(@org.jetbrains.annotations.NotNull()
    java.util.List<com.c2c.model.Violation> violations) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void QuickActionsCard() {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void ActionIcon(@org.jetbrains.annotations.NotNull()
    androidx.compose.ui.graphics.vector.ImageVector icon, @org.jetbrains.annotations.NotNull()
    java.lang.String label, @org.jetbrains.annotations.NotNull()
    androidx.compose.ui.Modifier modifier) {
    }
    
    private static final java.lang.String kFormat(long $this$kFormat) {
        return null;
    }
    
    private static final java.lang.String formatCurrency(double $this$formatCurrency) {
        return null;
    }
}