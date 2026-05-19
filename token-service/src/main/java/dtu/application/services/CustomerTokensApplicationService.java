package dtu.application.services;

import java.util.List;

import dtu.CorrelationId;
import dtu.application.EventTypes;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.TokenId;
import dtu.domain.service.CustomerTokensService;
import dtu.exceptions.CustomerTokensException;
import messaging.Event;
import messaging.MessageQueue;

public class CustomerTokensApplicationService {
    CustomerTokensService customerTokensService;
    MessageQueue eventBus;

    public CustomerTokensApplicationService(CustomerTokensService customerTokensService, MessageQueue eventBus) {
        this.customerTokensService = customerTokensService;
        this.eventBus = eventBus;
        this.eventBus.addHandler(EventTypes.TOKEN_ISSUANCE_REQUESTED, this::handleTokenIssuanceRequested);
        this.eventBus.addHandler(EventTypes.TOKEN_VERIFICATION_REQUESTED, this::handleTokenVerificationRequested);
    }

    public void handleTokenIssuanceRequested(Event event) {
        TokenIssuanceRequest request = event.getArgument(0, TokenIssuanceRequest.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        try {
            List<TokenId> tokens = customerTokensService.issueTokens(request.customerId(), request.amount());

            TokenIssuanceResponse response = new TokenIssuanceResponse(tokens);

            Event tokenIssuanceGrantedEvent = new Event(EventTypes.TOKEN_ISSUANCE_GRANTED,
                new Object[] { response, correlationId });

            eventBus.publish(tokenIssuanceGrantedEvent);
        } catch (CustomerTokensException e) {
            Event tokenIssuanceDeniedEvent = new Event(EventTypes.TOKEN_ISSUANCE_DENIED,
                new Object[] { e.getMessage(), correlationId });

            eventBus.publish(tokenIssuanceDeniedEvent);
        } catch (Exception e) {
            Event tokenIssuanceDeniedEvent = new Event(EventTypes.TOKEN_ISSUANCE_DENIED,
                new Object[] { "Internal error. Check the logs.", correlationId });

            eventBus.publish(tokenIssuanceDeniedEvent);
        }
    }

    public void handleTokenVerificationRequested(Event event) {
        TokenVerificationRequest request = event.getArgument(0, TokenVerificationRequest.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        try {
            CustomerId customerId = customerTokensService.useToken(request.tokenId());

            TokenVerificationResponse response = new TokenVerificationResponse(customerId);

            Event tokenVerificationPassedEvent = new Event(EventTypes.TOKEN_VERIFICATION_PASSED,
                new Object[] { response, correlationId });

            eventBus.publish(tokenVerificationPassedEvent);
        } catch (CustomerTokensException e) {
            Event tokenVerificationFailedEvent = new Event(EventTypes.TOKEN_VERIFICATION_FAILED,
                new Object[] { e.getMessage(), correlationId });

            eventBus.publish(tokenVerificationFailedEvent);
        } catch (Exception e) {
            Event tokenVerificationFailedEvent = new Event(EventTypes.TOKEN_VERIFICATION_FAILED,
                new Object[] { "Internal error. Check the logs.", correlationId });

            eventBus.publish(tokenVerificationFailedEvent);
        }
    }

    public record TokenIssuanceRequest(CustomerId customerId, int amount) {}
    
    public record TokenIssuanceResponse(List<TokenId> tokens) {}

    public record TokenVerificationRequest(TokenId tokenId) {}

    public record TokenVerificationResponse(CustomerId customerId) {}
}
