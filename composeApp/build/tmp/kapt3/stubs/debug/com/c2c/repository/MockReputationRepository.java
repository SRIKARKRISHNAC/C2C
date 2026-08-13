package com.c2c.repository;

import com.c2c.model.*;
import com.c2c.util.BloomEngine;
import com.c2c.util.ReputationCalculator;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.flow.*;
import kotlinx.datetime.LocalDate;
import java.util.concurrent.ConcurrentHashMap;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\\\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J,\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00070\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0096@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u0012\u0010\u0013J.\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00070\r2\u0006\u0010\u0015\u001a\u00020\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u000fH\u0096@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u0018\u0010\u0019J,\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00070\r2\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u000fH\u0096@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u001e\u0010\u001fJ!\u0010 \u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\"0!0\rH\u0016\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b#\u0010$J!\u0010%\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020&0!0\rH\u0016\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\'\u0010$R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00070\tX\u0096\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000b\u0082\u0002\u000b\n\u0002\b!\n\u0005\b\u00a1\u001e0\u0001\u00a8\u0006("}, d2 = {"Lcom/c2c/repository/MockReputationRepository;", "Lcom/c2c/repository/ReputationRepository;", "userRepository", "Lcom/c2c/repository/UserRepository;", "(Lcom/c2c/repository/UserRepository;)V", "_userReputation", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/c2c/model/ReputationScore;", "userReputation", "Lkotlinx/coroutines/flow/StateFlow;", "getUserReputation", "()Lkotlinx/coroutines/flow/StateFlow;", "appealViolation", "Lkotlin/Result;", "violationId", "", "approved", "", "appealViolation-0E7RQCE", "(Ljava/lang/String;ZLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "applyPositiveAction", "action", "Lcom/c2c/model/RPAction;", "sourcePostId", "applyPositiveAction-0E7RQCE", "(Lcom/c2c/model/RPAction;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "applyViolation", "violationType", "Lcom/c2c/model/ViolationType;", "description", "applyViolation-0E7RQCE", "(Lcom/c2c/model/ViolationType;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getReputationHistory", "", "Lcom/c2c/model/RPEvent;", "getReputationHistory-d1pmJ48", "()Ljava/lang/Object;", "getViolationHistory", "Lcom/c2c/model/Violation;", "getViolationHistory-d1pmJ48", "composeApp_debug"})
public final class MockReputationRepository implements com.c2c.repository.ReputationRepository {
    @org.jetbrains.annotations.NotNull()
    private final com.c2c.repository.UserRepository userRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.c2c.model.ReputationScore> _userReputation = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.c2c.model.ReputationScore> userReputation = null;
    
    public MockReputationRepository(@org.jetbrains.annotations.NotNull()
    com.c2c.repository.UserRepository userRepository) {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public kotlinx.coroutines.flow.StateFlow<com.c2c.model.ReputationScore> getUserReputation() {
        return null;
    }
}