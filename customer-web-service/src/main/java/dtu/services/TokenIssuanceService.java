package dtu.services;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import dtu.CorrelationId;
import dtu.EventTypes;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.TokenId;
import dtu.exceptions.TokenException;
import messaging.Event;
import messaging.MessageQueue;

public class TokenIssuanceService {
    private MessageQueue eventBus;

    private Map<CorrelationId, CompletableFuture<TokenIssuanceResult>> correlations = new ConcurrentHashMap<>();

    public TokenIssuanceService(MessageQueue eventBus) {
        this.eventBus = eventBus;
        this.eventBus.addHandler(EventTypes.TOKEN_ISSUANCE_GRANTED, this::handleTokenIssuanceGranted);
        this.eventBus.addHandler(EventTypes.TOKEN_ISSUANCE_DENIED, this::handleTokenIssuanceDenied);
    }

    public List<TokenId> requestTokens(CustomerId customerId, int amount) throws TokenException {
        CorrelationId correlationId = CorrelationId.generate();
        CompletableFuture<TokenIssuanceResult> future = new CompletableFuture<>();
        correlations.put(correlationId, future);
        
        TokenIssuanceRequest request = new TokenIssuanceRequest(customerId, amount);
        Event event = new Event(EventTypes.TOKEN_ISSUANCE_REQUESTED, 
            new Object[] { request, correlationId });
        eventBus.publish(event);

        TokenIssuanceResult result = correlations.get(correlationId).orTimeout(3, TimeUnit.SECONDS).join();
        if (!result.success()) {
            throw new TokenException(result.errorMessage());
        }
            
        return result.tokens();
    }

    public void handleTokenIssuanceGranted(Event event) {
        TokenIssuanceResponse response = event.getArgument(0, TokenIssuanceResponse.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<TokenIssuanceResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new TokenIssuanceResult(response.tokens(), true, null));
        }
    }

    public void handleTokenIssuanceDenied(Event event) {
        String errorMessage = event.getArgument(0, String.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<TokenIssuanceResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new TokenIssuanceResult(null, false, errorMessage));
        }
    }

    private record TokenIssuanceRequest(CustomerId customerId, int amount) {}
    
    private record TokenIssuanceResponse(List<TokenId> tokens) {}

    private record TokenIssuanceResult(List<TokenId> tokens, boolean success, String errorMessage) {}
}
