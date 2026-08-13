package com.c2c.repository;

import com.c2c.model.BloomGarden;
import com.c2c.model.Post;
import com.c2c.model.User;
import kotlinx.coroutines.flow.StateFlow;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\bf\u0018\u00002\u00020\u0001J#\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00040\b2\u0006\u0010\t\u001a\u00020\nH&\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u000b\u0010\fJ<\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00040\b2\u0006\u0010\u000e\u001a\u00020\n2\u0006\u0010\u000f\u001a\u00020\n2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u00a6@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u0014\u0010\u0015J$\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00040\b2\u0006\u0010\u000e\u001a\u00020\nH\u00a6@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u0017\u0010\u0018R\u0018\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003X\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\u0005\u0010\u0006\u0082\u0002\u000b\n\u0002\b!\n\u0005\b\u00a1\u001e0\u0001\u00a8\u0006\u0019"}, d2 = {"Lcom/c2c/repository/BloomRepository;", "", "userGarden", "Lkotlinx/coroutines/flow/StateFlow;", "Lcom/c2c/model/BloomGarden;", "getUserGarden", "()Lkotlinx/coroutines/flow/StateFlow;", "getFriendGarden", "Lkotlin/Result;", "friendId", "", "getFriendGarden-IoAF18A", "(Ljava/lang/String;)Ljava/lang/Object;", "plantBloom", "creatorId", "creatorUsername", "creatorRank", "Lcom/c2c/model/CreatorRank;", "seedType", "Lcom/c2c/model/SeedType;", "plantBloom-yxL6bBk", "(Ljava/lang/String;Ljava/lang/String;Lcom/c2c/model/CreatorRank;Lcom/c2c/model/SeedType;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "recordInteraction", "recordInteraction-gIAlu-s", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "composeApp_debug"})
public abstract interface BloomRepository {
    
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.StateFlow<com.c2c.model.BloomGarden> getUserGarden();
}