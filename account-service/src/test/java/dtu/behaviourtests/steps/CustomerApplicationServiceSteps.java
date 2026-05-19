package dtu.behaviourtests.steps;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import dtu.CorrelationId;
import dtu.application.services.CustomerApplicationService;
import dtu.application.services.CustomerApplicationService.CustomerRegistrationRequest;
import dtu.application.services.CustomerApplicationService.CustomerRegistrationResponse;
import dtu.application.services.CustomerApplicationService.CustomerUnregistrationRequest;
import dtu.application.services.CustomerApplicationService.CustomerUnregistrationResponse;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.service.CustomerService;
import dtu.exceptions.CustomerException;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import messaging.Event;
import messaging.MessageQueue;

public class CustomerApplicationServiceSteps {
    private MessageQueue eventBus = mock(MessageQueue.class);
    private CustomerService customerService = mock(CustomerService.class);
    private CustomerApplicationService customerApplicationService = new CustomerApplicationService(customerService, eventBus);
  
    private CorrelationId correlationId;
    private Object response;

    @When("a {string} event for customer registration is received")
    public void aEventForCustomerRegistrationIsReceived(String eventName) throws CustomerException {
        correlationId = CorrelationId.generate();

        CustomerId customerId = CustomerId.generate();
        CustomerRegistrationRequest  request = new CustomerRegistrationRequest("John", "Doe", "000000-0001", "00000000-0000-0000-0000-000000000000");
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        when(customerService.register(request.firstName(), request.lastName(), request.cprNumber(), request.bankAccountId())).thenReturn(customerId);
        response = new CustomerRegistrationResponse(customerId, request.bankAccountId());

        customerApplicationService.handleCustomerRegistrationRequested(event);
    }

    @When("a {string} event for customer registration is received and customer already exists")
    public void aEventForCustomerRegistrationIsReceivedAndCustomerAlreadyExists(String eventName) throws CustomerException {
        correlationId = CorrelationId.generate();

        CustomerRegistrationRequest  request = new CustomerRegistrationRequest("John", "Doe", "000000-0001", "00000000-0000-0000-0000-000000000000");
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        String errorMessage = "a error message";
        response = errorMessage;
        when(customerService.register(request.firstName(), request.lastName(), request.cprNumber(), request.bankAccountId())).thenThrow(new CustomerException(errorMessage));
       
        customerApplicationService.handleCustomerRegistrationRequested(event);
    }

    @When("a {string} event for customer unregistration is received")
    public void aEventForCustomerUnregistrationIsReceived(String eventName) throws CustomerException {
        correlationId = CorrelationId.generate();

        CustomerId customerId = CustomerId.generate();
        CustomerUnregistrationRequest request = new CustomerUnregistrationRequest(customerId);
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        response = new CustomerUnregistrationResponse(customerId);

        customerApplicationService.handleCustomerUnregistrationRequested(event);
    }

    @When("a {string} event for customer unregistration is received and customer does not exist")
    public void aEventForCustomerUnregistrationIsReceivedAndCustomerDoesNotExist(String eventName) throws CustomerException {
        correlationId = CorrelationId.generate();

        CustomerId customerId = CustomerId.generate();
        CustomerUnregistrationRequest request = new CustomerUnregistrationRequest(customerId);
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        String errorMessage = "a error message";
        response = errorMessage;
        doThrow(new CustomerException(errorMessage)).when(customerService).unregister(customerId);

        customerApplicationService.handleCustomerUnregistrationRequested(event);
    }


    @Then("the {string} event for customer is sent with the same correlation id")
    public void theEventForCustomerIsSentWithTheSameCorrelationId(String eventName) {
        Event event = new Event(eventName, new Object[] {
            response,
            correlationId,
        });

        verify(eventBus).publish(event);
    }
}
    