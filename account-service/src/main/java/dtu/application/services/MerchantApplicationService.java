package dtu.application.services;

import dtu.CorrelationId;
import dtu.application.EventTypes;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.service.MerchantService;
import dtu.exceptions.MerchantException;
import messaging.Event;
import messaging.MessageQueue;

public class MerchantApplicationService {
    MerchantService merchantService;
    MessageQueue eventBus;

    public MerchantApplicationService(MerchantService merchantService, MessageQueue eventBus) {
        this.merchantService = merchantService;
        this.eventBus = eventBus;
        this.eventBus.addHandler(EventTypes.MERCHANT_REGISTRATION_REQUESTED, this::handleMerchantRegistrationRequested);
        this.eventBus.addHandler(EventTypes.MERCHANT_UNREGISTRATION_REQUESTED, this::handleMerchantUnregistrationRequested);
    }

    public void handleMerchantRegistrationRequested(Event event) {
        MerchantRegistrationRequest request = event.getArgument(0, MerchantRegistrationRequest.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        try {
            MerchantId merchantId = merchantService.register(
                request.firstName(),
                request.lastName(),
                request.cprNumber(),
                request.bankAccountId()
            );

            MerchantRegistrationResponse response = new MerchantRegistrationResponse(merchantId, request.bankAccountId());

            Event merchantRegistrationCompletedEvent = new Event(EventTypes.MERCHANT_REGISTRATION_COMPLETED,
                new Object[] { response, correlationId });

            eventBus.publish(merchantRegistrationCompletedEvent);
        } catch (MerchantException e) {
            Event rejectedEvent = new Event(EventTypes.MERCHANT_REGISTRATION_FAILED,
                new Object[] { e.getMessage(), correlationId });

            eventBus.publish(rejectedEvent);
        } catch (Exception e) {
            Event rejectedEvent = new Event(EventTypes.MERCHANT_REGISTRATION_FAILED,
                new Object[] { "Internal error. Check the logs.", correlationId });

            eventBus.publish(rejectedEvent);
        }
    }

    public void handleMerchantUnregistrationRequested(Event event) {
        MerchantUnregistrationRequest request = event.getArgument(0, MerchantUnregistrationRequest.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        try {
            merchantService.unregister(request.merchantId());

            MerchantUnregistrationResponse response = new MerchantUnregistrationResponse(request.merchantId());

            Event merchantUnregistrationCompletedEvent = new Event(EventTypes.MERCHANT_UNREGISTRATION_COMPLETED,
                new Object[] { response, correlationId });

            eventBus.publish(merchantUnregistrationCompletedEvent);
        } catch (MerchantException e) {
            Event rejectedEvent = new Event(EventTypes.MERCHANT_UNREGISTRATION_FAILED,
                new Object[] { e.getMessage(), correlationId });

            eventBus.publish(rejectedEvent);
        } catch (Exception e) {
            Event rejectedEvent = new Event(EventTypes.MERCHANT_UNREGISTRATION_FAILED,
                new Object[] { "Internal error. Check the logs.", correlationId });

            eventBus.publish(rejectedEvent);
        }
    }

    public record MerchantRegistrationRequest(String firstName, String lastName, String cprNumber, String bankAccountId) {}

    public record MerchantRegistrationResponse(MerchantId merchantId, String bankAccountId) {}

    public record MerchantUnregistrationRequest(MerchantId merchantId) {}

    public record MerchantUnregistrationResponse(MerchantId merchantId) {}
}
