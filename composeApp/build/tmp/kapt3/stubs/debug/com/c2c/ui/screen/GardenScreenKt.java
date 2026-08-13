package com.c2c.ui.screen;

import androidx.compose.animation.*;
import androidx.compose.animation.core.*;
import androidx.compose.foundation.layout.*;
import androidx.compose.foundation.lazy.grid.GridCells;
import androidx.compose.material.icons.Icons;
import androidx.compose.material3.*;
import androidx.compose.runtime.*;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextAlign;
import com.c2c.model.*;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u00008\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u001a\u001a\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005H\u0007\u001a\u0010\u0010\u0006\u001a\u00020\u00012\u0006\u0010\u0007\u001a\u00020\bH\u0007\u001a\b\u0010\t\u001a\u00020\u0001H\u0007\u001a,\u0010\n\u001a\u00020\u00012\u0006\u0010\u000b\u001a\u00020\f2\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00010\u000e2\f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00010\u000eH\u0007\u001a\u0018\u0010\u0010\u001a\u00020\u00012\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0007\u00a8\u0006\u0015"}, d2 = {"BloomFlower", "", "rank", "Lcom/c2c/model/CreatorRank;", "alpha", "", "BloomItem", "bloom", "Lcom/c2c/model/Bloom;", "EmptyGardenView", "GardenScreen", "garden", "Lcom/c2c/model/BloomGarden;", "onBackClick", "Lkotlin/Function0;", "onShareClick", "SeasonInfoCard", "season", "Lcom/c2c/model/Season;", "biome", "Lcom/c2c/model/BiomeType;", "composeApp_debug"})
public final class GardenScreenKt {
    
    @kotlin.OptIn(markerClass = {androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable()
    public static final void GardenScreen(@org.jetbrains.annotations.NotNull()
    com.c2c.model.BloomGarden garden, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onBackClick, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onShareClick) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void SeasonInfoCard(@org.jetbrains.annotations.NotNull()
    com.c2c.model.Season season, @org.jetbrains.annotations.NotNull()
    com.c2c.model.BiomeType biome) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void EmptyGardenView() {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void BloomItem(@org.jetbrains.annotations.NotNull()
    com.c2c.model.Bloom bloom) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void BloomFlower(@org.jetbrains.annotations.NotNull()
    com.c2c.model.CreatorRank rank, float alpha) {
    }
}