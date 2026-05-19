package dtu.services;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import dtu.CorrelationId;
import dtu.EventTypes;
import dtu.domain.aggregate.CustomerId;
import dtu.exceptions.CustomerException;
import messaging.Event;
import messaging.MessageQueue;

public class CustomerUnregistrationService {
    private MessageQueue eventBus;

    private Map<CorrelationId, CompletableFuture<CustomerUnregistrationResult>> correlations = new ConcurrentHashMap<>();

    public CustomerUnregistrationService(MessageQueue eventBus) {
        this.eventBus = eventBus;
        this.eventBus.addHandler(EventTypes.CUSTOMER_UNREGISTRATION_COMPLETED, this::handleCustomerUnregistrationCompleted);
        this.eventBus.addHandler(EventTypes.CUSTOMER_UNREGISTRATION_FAILED, this::handleCustomerUnregistrationFailed);
    }

    public void unregisterCustomer(CustomerId customerId) throws CustomerException {
        CorrelationId correlationId = CorrelationId.generate();
        CompletableFuture<CustomerUnregistrationResult> future = new CompletableFuture<>();
        correlations.put(correlationId, future);

        CustomerUnregistrationRequest request = new CustomerUnregistrationRequest(customerId);
        Event event = new Event(EventTypes.CUSTOMER_UNREGISTRATION_REQUESTED, 
            new Object[] { request, correlationId });
        eventBus.publish(event);

        CustomerUnregistrationResult result = correlations.get(correlationId).orTimeout(3, TimeUnit.SECONDS).join();
        if (!result.success()) {
            throw new CustomerException(result.errorMessage());
        }
    }

    public void handleCustomerUnregistrationCompleted(Event event) {
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<CustomerUnregistrationResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new CustomerUnregistrationResult(true, null));
        }
    }

    public void handleCustomerUnregistrationFailed(Event event) {
        String errorMessage = event.getArgument(0, String.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<CustomerUnregistrationResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new CustomerUnregistrationResult(false, errorMessage));
        }
    }

    public record CustomerUnregistrationRequest(CustomerId customerId) {}

    public record CustomerUnregistrationResult(boolean success, String errorMessage) {}
}
