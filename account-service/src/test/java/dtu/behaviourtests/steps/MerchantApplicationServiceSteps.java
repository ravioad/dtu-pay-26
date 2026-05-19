package dtu.behaviourtests.steps;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import dtu.CorrelationId;
import dtu.application.services.MerchantApplicationService;
import dtu.application.services.MerchantApplicationService.MerchantRegistrationRequest;
import dtu.application.services.MerchantApplicationService.MerchantRegistrationResponse;
import dtu.application.services.MerchantApplicationService.MerchantUnregistrationRequest;
import dtu.application.services.MerchantApplicationService.MerchantUnregistrationResponse;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.service.MerchantService;
import dtu.exceptions.MerchantException;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import messaging.Event;
import messaging.MessageQueue;

public class MerchantApplicationServiceSteps {
    private MessageQueue eventBus = mock(MessageQueue.class);
    private MerchantService merchantService = mock(MerchantService.class);
    private MerchantApplicationService merchantApplicationService = new MerchantApplicationService(merchantService, eventBus);
  
    private CorrelationId correlationId;
    private Object response;

    @When("a {string} event for merchant registration is received")
    public void aEventForMerchantRegistrationIsReceived(String eventName) throws MerchantException {
        correlationId = CorrelationId.generate();

        MerchantId merchantId = MerchantId.generate();
        MerchantRegistrationRequest request = new MerchantRegistrationRequest("John", "Doe", "000000-0001", "00000000-0000-0000-0000-000000000000");
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        when(merchantService.register(request.firstName(), request.lastName(), request.cprNumber(), request.bankAccountId())).thenReturn(merchantId);
        response = new MerchantRegistrationResponse(merchantId, request.bankAccountId());

        merchantApplicationService.handleMerchantRegistrationRequested(event);
    }

    @When("a {string} event for merchant registration is received and merchant already exists")
    public void aEventForMerchantRegistrationIsReceivedAndMerchantAlreadyExists(String eventName) throws MerchantException {
        correlationId = CorrelationId.generate();

        MerchantRegistrationRequest request = new MerchantRegistrationRequest("John", "Doe", "000000-0001", "00000000-0000-0000-0000-000000000000");
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        String errorMessage = "a error message";
        response = errorMessage;
        when(merchantService.register(request.firstName(), request.lastName(), request.cprNumber(), request.bankAccountId())).thenThrow(new MerchantException(errorMessage));


        merchantApplicationService.handleMerchantRegistrationRequested(event);
    }

    @When("a {string} event for merchant unregistration is received")
    public void aEventForMerchantUnregistrationIsReceived(String eventName) throws MerchantException {
        correlationId = CorrelationId.generate();

        MerchantId merchantId = MerchantId.generate();
        MerchantUnregistrationRequest request = new MerchantUnregistrationRequest(merchantId);
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        response = new MerchantUnregistrationResponse(merchantId);

        merchantApplicationService.handleMerchantUnregistrationRequested(event);
    }

    @When("a {string} event for merchant unregistration is received and merchant does not exist")
    public void aEventForMerchantUnregistrationIsReceivedAndMerchantDoesNotExist(String eventName) throws MerchantException {
        correlationId = CorrelationId.generate();

        MerchantId merchantId = MerchantId.generate();
        MerchantUnregistrationRequest request = new MerchantUnregistrationRequest(merchantId);
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        String errorMessage = "a error message";
        response = errorMessage;
        doThrow(new MerchantException(errorMessage)).when(merchantService).unregister(merchantId);

        merchantApplicationService.handleMerchantUnregistrationRequested(event);
    }

    @Then("the {string} event for merchant is sent with the same correlation id")
    public void theEventForMerchantIsSentWithTheSameCorrelationId(String eventName) {
        Event event = new Event(eventName, new Object[] {
            response,
            correlationId,
        });

        verify(eventBus).publish(event);
    }
}
