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

public class CustomerRegistrationService {
    private MessageQueue eventBus;

    private Map<CorrelationId, CompletableFuture<CustomerRegistrationResult>> correlations = new ConcurrentHashMap<>();

    public CustomerRegistrationService(MessageQueue eventBus) {
        this.eventBus = eventBus;
        this.eventBus.addHandler(EventTypes.CUSTOMER_REGISTRATION_COMPLETED, this::handleCustomerRegistrationCompleted);
        this.eventBus.addHandler(EventTypes.CUSTOMER_REGISTRATION_FAILED, this::handleCustomerRegistrationFailed);
    }

    public CustomerId registerCustomer(String firstName, String lastName, String cprNumber, String bankAccountId) throws CustomerException {
        CorrelationId correlationId = CorrelationId.generate();
        CompletableFuture<CustomerRegistrationResult> future = new CompletableFuture<>();
        correlations.put(correlationId, future);

        CustomerRegistrationRequest request = new CustomerRegistrationRequest(firstName, lastName, cprNumber, bankAccountId);
        Event event = new Event(EventTypes.CUSTOMER_REGISTRATION_REQUESTED, 
            new Object[] { request, correlationId });
        eventBus.publish(event);

        CustomerRegistrationResult result = correlations.get(correlationId).orTimeout(3, TimeUnit.SECONDS).join();
        if (!result.success()) {
            throw new CustomerException(result.errorMessage());
        }

        return result.customerId();
    }

    public void handleCustomerRegistrationCompleted(Event event) {
        CustomerRegistrationResponse response = event.getArgument(0, CustomerRegistrationResponse.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<CustomerRegistrationResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new CustomerRegistrationResult(response.customerId(), true, null));
        }
    }

    public void handleCustomerRegistrationFailed(Event event) {
        String errorMessage = event.getArgument(0, String.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<CustomerRegistrationResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new CustomerRegistrationResult(null, false, errorMessage));
        }
    }

    private record CustomerRegistrationRequest(String firstName, String lastName, String cprNumber, String bankAccountId) {}

    private record CustomerRegistrationResponse(CustomerId customerId, String bankAccountId) {}

    private record CustomerRegistrationResult(CustomerId customerId, boolean success, String errorMessage) {}
}
