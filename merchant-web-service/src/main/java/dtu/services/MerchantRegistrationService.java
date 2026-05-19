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

public class MerchantRegistrationService {
    private MessageQueue eventBus;

    private Map<CorrelationId, CompletableFuture<MerchantRegistrationResult>> correlations = new ConcurrentHashMap<>();

    public MerchantRegistrationService(MessageQueue eventBus) {
        this.eventBus = eventBus;
        this.eventBus.addHandler(EventTypes.MERCHANT_REGISTRATION_COMPLETED, this::handleMerchantRegistrationCompleted);
        this.eventBus.addHandler(EventTypes.MERCHANT_REGISTRATION_FAILED, this::handleMerchantRegistrationFailed);
    }

    public MerchantId registerMerchant(String firstName, String lastName, String cprNumber, String bankAccountId) throws MerchantException {
        CorrelationId correlationId = CorrelationId.generate();
        CompletableFuture<MerchantRegistrationResult> future = new CompletableFuture<>();
        correlations.put(correlationId, future);

        MerchantRegistrationRequest request = new MerchantRegistrationRequest(firstName, lastName, cprNumber, bankAccountId);
        Event event = new Event(EventTypes.MERCHANT_REGISTRATION_REQUESTED, 
            new Object[] { request, correlationId });
        eventBus.publish(event);

        MerchantRegistrationResult result = correlations.get(correlationId).orTimeout(3, TimeUnit.SECONDS).join();
        if (!result.success()) {
            throw new MerchantException(result.errorMessage());
        }

        return result.merchantId();
    }

    public void handleMerchantRegistrationCompleted(Event event) {
        MerchantRegistrationResponse response = event.getArgument(0, MerchantRegistrationResponse.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<MerchantRegistrationResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new MerchantRegistrationResult(response.merchantId(), true, null));
        }
    }

    public void handleMerchantRegistrationFailed(Event event) {
        String errorMessage = event.getArgument(0, String.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<MerchantRegistrationResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new MerchantRegistrationResult(null, false, errorMessage));
        }
    }

    private record MerchantRegistrationRequest(String firstName, String lastName, String cprNumber, String bankAccountId) {}

    private record MerchantRegistrationResponse(MerchantId merchantId, String bankAccountId) {}

    private record MerchantRegistrationResult(MerchantId merchantId, boolean success, String errorMessage) {}
}
