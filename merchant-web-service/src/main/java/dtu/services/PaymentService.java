package dtu.services;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import dtu.CorrelationId;
import dtu.EventTypes;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.TokenId;
import dtu.exceptions.PaymentException;
import messaging.Event;
import messaging.MessageQueue;

public class PaymentService {
    private MessageQueue eventBus;

    private Map<CorrelationId, CompletableFuture<PaymentResult>> correlations = new ConcurrentHashMap<>();

    public PaymentService(MessageQueue eventBus) {
        this.eventBus = eventBus;
        this.eventBus.addHandler(EventTypes.PAYMENT_COMPLETED, this::handlePaymentCompleted);
        this.eventBus.addHandler(EventTypes.PAYMENT_FAILED, this::handlePaymentFailed);
    }

    public void pay(MerchantId merchantId, TokenId customerTokenId, Integer amount) throws PaymentException {
        CorrelationId correlationId = CorrelationId.generate();
        CompletableFuture<PaymentResult> future = new CompletableFuture<>();
        correlations.put(correlationId, future);
        
        PaymentRequest request = new PaymentRequest(merchantId, customerTokenId, amount);
        Event event = new Event(EventTypes.PAYMENT_REQUESTED,
            new Object[] { request, correlationId });
        eventBus.publish(event);

        PaymentResult result = correlations.get(correlationId).orTimeout(3, TimeUnit.SECONDS).join();
        if (!result.success()) {
            throw new PaymentException(result.errorMessage());
        }
    }

    public void handlePaymentCompleted(Event event) {
        PaymentResponse response = event.getArgument(0, PaymentResponse.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<PaymentResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new PaymentResult(
                response.customerId(), 
                response.merchantId(), 
                response.customerTokenId(), 
                response.amount(), 
                true, 
                null));
        }
    }

    public void handlePaymentFailed(Event event) {
        String errorMessage = event.getArgument(0, String.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<PaymentResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new PaymentResult(
                null,
                null, 
                null, 
                null, 
                false, 
                errorMessage));
        }
    }

    private record PaymentRequest(MerchantId merchantId, TokenId customerTokenId, int amount) {}
    
    private record PaymentResponse(CustomerId customerId, MerchantId merchantId, TokenId customerTokenId, Integer amount) {}

    private record PaymentResult(CustomerId customerId, MerchantId merchantId, TokenId customerTokenId, Integer amount, boolean success, String errorMessage) {}
}
