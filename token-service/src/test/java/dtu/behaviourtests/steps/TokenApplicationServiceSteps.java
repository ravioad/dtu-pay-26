package dtu.behaviourtests.steps;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import dtu.CorrelationId;
import dtu.application.services.CustomerTokensApplicationService;
import dtu.application.services.CustomerTokensApplicationService.TokenIssuanceRequest;
import dtu.application.services.CustomerTokensApplicationService.TokenIssuanceResponse;
import dtu.application.services.CustomerTokensApplicationService.TokenVerificationRequest;
import dtu.application.services.CustomerTokensApplicationService.TokenVerificationResponse;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.TokenId;
import dtu.domain.service.CustomerTokensService;
import dtu.exceptions.CustomerTokensException;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import messaging.Event;
import messaging.MessageQueue;

public class TokenApplicationServiceSteps {
    private MessageQueue eventBus = mock(MessageQueue.class);
    private CustomerTokensService customerTokensService = mock(CustomerTokensService.class);
    private CustomerTokensApplicationService customerTokensApplicationService = new CustomerTokensApplicationService(customerTokensService, eventBus);
  
    private CorrelationId correlationId;
    private Object response;

    @When("a {string} event for token issuance is received")
    public void aEventForTokenIssuanceIsReceived(String eventName) throws CustomerTokensException {
        correlationId = CorrelationId.generate();

        CustomerId customerId = CustomerId.generate();
        Integer amount = 1;
        TokenIssuanceRequest request = new TokenIssuanceRequest(customerId, amount);
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        List<TokenId> tokens = new ArrayList<>();
        tokens.add(TokenId.generate());
        response = new TokenIssuanceResponse(tokens);
        when(customerTokensService.issueTokens(customerId, amount)).thenReturn(tokens);

        customerTokensApplicationService.handleTokenIssuanceRequested(event);
    }

    @When("a {string} event for token issuance is received and invalid")
    public void aEventForTokenIssuanceIsReceivedAndInvalid(String eventName) throws CustomerTokensException {
        correlationId = CorrelationId.generate();

        CustomerId customerId = CustomerId.generate();
        Integer amount = 1;
        TokenIssuanceRequest request = new TokenIssuanceRequest(customerId, amount);
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        String errorMessage = "a error message";
        response = errorMessage;
        when(customerTokensService.issueTokens(customerId, amount)).thenThrow(new CustomerTokensException(errorMessage));

        customerTokensApplicationService.handleTokenIssuanceRequested(event);
    }

    @When("a {string} event for token verification is received")
    public void aEventForTokenVerificationIsReceived(String eventName) throws CustomerTokensException {
        correlationId = CorrelationId.generate();

        TokenId tokenId = TokenId.generate();
        TokenVerificationRequest request = new TokenVerificationRequest(tokenId);
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        CustomerId customerId = CustomerId.generate();
        response = new TokenVerificationResponse(customerId);
        when(customerTokensService.useToken(tokenId)).thenReturn(customerId);

        customerTokensApplicationService.handleTokenVerificationRequested(event);
    }

    @When("a {string} event for token verification is received and invalid")
    public void aEventForTokenVerificationIsReceivedAndInvalid(String eventName) throws CustomerTokensException {
        correlationId = CorrelationId.generate();

        TokenId tokenId = TokenId.generate();
        TokenVerificationRequest request = new TokenVerificationRequest(tokenId);
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        String errorMessage = "a error message";
        response = errorMessage;
        when(customerTokensService.useToken(tokenId)).thenThrow(new CustomerTokensException(errorMessage));

        customerTokensApplicationService.handleTokenVerificationRequested(event);
    }
    
    @Then("the {string} event is sent with the same correlation id")
    public void theEventIsSentWithTheSameCorrelationId(String eventName) {
        Event event = new Event(eventName, new Object[] {
            response,
            correlationId,
        });

        verify(eventBus).publish(event);
    }
}
    