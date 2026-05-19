package dtu.services;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import dtu.CorrelationId;
import dtu.EventTypes;
import dtu.domain.aggregate.MerchantId;
import dtu.exceptions.MerchantException;
import messaging.Event;
import messaging.MessageQueue;

public class MerchantUnregistrationService {
    private MessageQueue eventBus;

    private Map<CorrelationId, CompletableFuture<MerchantUnregistrationResult>> correlations = new ConcurrentHashMap<>();

    public MerchantUnregistrationService(MessageQueue eventBus) {
        this.eventBus = eventBus;
        this.eventBus.addHandler(EventTypes.MERCHANT_UNREGISTRATION_COMPLETED, this::handleMerchantUnregistrationCompleted);
        this.eventBus.addHandler(EventTypes.MERCHANT_UNREGISTRATION_FAILED, this::handleMerchantUnregistrationFailed);
    }

    public void unregisterMerchant(MerchantId merchantId) throws MerchantException {
        CorrelationId correlationId = CorrelationId.generate();
        CompletableFuture<MerchantUnregistrationResult> future = new CompletableFuture<>();
        correlations.put(correlationId, future);

        MerchantUnregistrationRequest request = new MerchantUnregistrationRequest(merchantId);
        Event event = new Event(EventTypes.MERCHANT_UNREGISTRATION_REQUESTED, 
            new Object[] { request, correlationId });
        eventBus.publish(event);

        MerchantUnregistrationResult result = correlations.get(correlationId).orTimeout(3, TimeUnit.SECONDS).join();
        if (!result.success()) {
            throw new MerchantException(result.errorMessage());
        }
    }

    public void handleMerchantUnregistrationCompleted(Event event) {
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<MerchantUnregistrationResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new MerchantUnregistrationResult(true, null));
        }
    }

    public void handleMerchantUnregistrationFailed(Event event) {
        String errorMessage = event.getArgument(0, String.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<MerchantUnregistrationResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new MerchantUnregistrationResult(false, errorMessage));
        }
    }

    public record MerchantUnregistrationRequest(MerchantId merchantId) {}

    public record MerchantUnregistrationResult(boolean success, String errorMessage) {}
}
