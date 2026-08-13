package com.c2c.repository;

import com.c2c.model.*;
import com.c2c.util.BloomEngine;
import com.c2c.util.ReputationCalculator;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.flow.*;
import kotlinx.datetime.LocalDate;
import java.util.concurrent.ConcurrentHashMap;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0007\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J#\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b2\u0006\u0010\f\u001a\u00020\rH\u0016\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u000e\u0010\u000fJ<\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b2\u0006\u0010\u0011\u001a\u00020\r2\u0006\u0010\u0012\u001a\u00020\r2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0096@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u0017\u0010\u0018J$\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b2\u0006\u0010\u0011\u001a\u00020\rH\u0096@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u001a\u0010\u001bR\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00050\u0007X\u0096\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\b\u0010\t\u0082\u0002\u000b\n\u0002\b!\n\u0005\b\u00a1\u001e0\u0001\u00a8\u0006\u001c"}, d2 = {"Lcom/c2c/repository/MockBloomRepository;", "Lcom/c2c/repository/BloomRepository;", "()V", "_userGarden", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/c2c/model/BloomGarden;", "userGarden", "Lkotlinx/coroutines/flow/StateFlow;", "getUserGarden", "()Lkotlinx/coroutines/flow/StateFlow;", "getFriendGarden", "Lkotlin/Result;", "friendId", "", "getFriendGarden-IoAF18A", "(Ljava/lang/String;)Ljava/lang/Object;", "plantBloom", "creatorId", "creatorUsername", "creatorRank", "Lcom/c2c/model/CreatorRank;", "seedType", "Lcom/c2c/model/SeedType;", "plantBloom-yxL6bBk", "(Ljava/lang/String;Ljava/lang/String;Lcom/c2c/model/CreatorRank;Lcom/c2c/model/SeedType;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "recordInteraction", "recordInteraction-gIAlu-s", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "composeApp_debug"})
public final class MockBloomRepository implements com.c2c.repository.BloomRepository {
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.c2c.model.BloomGarden> _userGarden = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.c2c.model.BloomGarden> userGarden = null;
    
    public MockBloomRepository() {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public kotlinx.coroutines.flow.StateFlow<com.c2c.model.BloomGarden> getUserGarden() {
        return null;
    }
}