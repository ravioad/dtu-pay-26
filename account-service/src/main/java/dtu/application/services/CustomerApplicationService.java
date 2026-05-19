package dtu.application.services;

import dtu.CorrelationId;
import dtu.application.EventTypes;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.service.CustomerService;
import dtu.exceptions.CustomerException;
import messaging.Event;
import messaging.MessageQueue;

public class CustomerApplicationService {
    CustomerService customerService;
    MessageQueue eventBus;

    public CustomerApplicationService(CustomerService customerService, MessageQueue eventBus) {
        this.customerService = customerService;
        this.eventBus = eventBus;
        this.eventBus.addHandler(EventTypes.CUSTOMER_REGISTRATION_REQUESTED, this::handleCustomerRegistrationRequested);
        this.eventBus.addHandler(EventTypes.CUSTOMER_UNREGISTRATION_REQUESTED, this::handleCustomerUnregistrationRequested);
    }

    public void handleCustomerRegistrationRequested(Event event) {
        CustomerRegistrationRequest request = event.getArgument(0, CustomerRegistrationRequest.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        try {
            CustomerId customerId = customerService.register(
                request.firstName(),
                request.lastName(),
                request.cprNumber(),
                request.bankAccountId()
            );

            CustomerRegistrationResponse response = new CustomerRegistrationResponse(customerId, request.bankAccountId());

            Event customerRegistrationCompletedEvent = new Event(EventTypes.CUSTOMER_REGISTRATION_COMPLETED,
                new Object[] { response, correlationId });

            eventBus.publish(customerRegistrationCompletedEvent);
        } catch (CustomerException e) {
            Event rejectedEvent = new Event(EventTypes.CUSTOMER_REGISTRATION_FAILED,
                new Object[] { e.getMessage(), correlationId });

            eventBus.publish(rejectedEvent);
        } catch (Exception e) {
            Event rejectedEvent = new Event(EventTypes.CUSTOMER_REGISTRATION_FAILED,
                new Object[] { "Internal error. Check the logs.", correlationId });

            eventBus.publish(rejectedEvent);
        }
    }

    public void handleCustomerUnregistrationRequested(Event event) {
        CustomerUnregistrationRequest request = event.getArgument(0, CustomerUnregistrationRequest.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        try {
            customerService.unregister(request.customerId());

            CustomerUnregistrationResponse response = new CustomerUnregistrationResponse(request.customerId());

            Event customerUnregistrationCompletedEvent = new Event(EventTypes.CUSTOMER_UNREGISTRATION_COMPLETED,
                new Object[] { response, correlationId });

            eventBus.publish(customerUnregistrationCompletedEvent);
        } catch (CustomerException e) {
            Event rejectedEvent = new Event(EventTypes.CUSTOMER_UNREGISTRATION_FAILED,
                new Object[] { e.getMessage(), correlationId });

            eventBus.publish(rejectedEvent);
        } catch (Exception e) {
            Event rejectedEvent = new Event(EventTypes.CUSTOMER_UNREGISTRATION_FAILED,
                new Object[] { "Internal error. Check the logs.", correlationId });

            eventBus.publish(rejectedEvent);
        }
    }

    public record CustomerRegistrationRequest(String firstName, String lastName, String cprNumber, String bankAccountId) {}

    public record CustomerRegistrationResponse(CustomerId customerId, String bankAccountId) {}

    public record CustomerUnregistrationRequest(CustomerId customerId) {}

    public record CustomerUnregistrationResponse(CustomerId customerId) {}
}
