package dtu.application.services;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import dtu.CorrelationId;
import dtu.application.EventTypes;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.TokenId;
import dtu.domain.service.PaymentService;
import dtu.ws.fastmoney.BankService;
import dtu.ws.fastmoney.BankService_Service;
import messaging.Event;
import messaging.MessageQueue;

public class PaymentApplicationService {
    PaymentService paymentService;
    BankService bank;
    MessageQueue eventBus;

    private record PaymentProcess(MerchantId merchantId, TokenId custoemTokenId, Integer amount) {}
    private Map<CorrelationId, PaymentProcess> payments = new ConcurrentHashMap<>();

    public PaymentApplicationService(PaymentService paymentService, MessageQueue eventBus) {
        this(paymentService, eventBus, new BankService_Service().getBankServicePort());
    }

    /**
     * Constructor for testing - allows injecting mocked BankService
     */
    public PaymentApplicationService(PaymentService paymentService, MessageQueue eventBus, BankService bankService) {
        this.paymentService = paymentService;
        this.eventBus = eventBus;
        this.bank = bankService;
        
        this.eventBus.addHandler(EventTypes.CUSTOMER_REGISTRATION_COMPLETED, this::handleCustomerRegistrationCompleted);
        this.eventBus.addHandler(EventTypes.MERCHANT_REGISTRATION_COMPLETED, this::handleMerchantRegistrationCompleted);
        this.eventBus.addHandler(EventTypes.CUSTOMER_UNREGISTRATION_COMPLETED, this::handleCustomerUnregistrationCompleted);
        this.eventBus.addHandler(EventTypes.MERCHANT_UNREGISTRATION_COMPLETED, this::handleMerchantUnregistrationCompleted);

        this.eventBus.addHandler(EventTypes.PAYMENT_REQUESTED, this::handlePaymentRequested);
        
        this.eventBus.addHandler(EventTypes.TOKEN_VERIFICATION_PASSED, this::handleTokenVerificationPassed);
        this.eventBus.addHandler(EventTypes.TOKEN_VERIFICATION_FAILED, this::handleTokenVerificationFailed);
    }

    public void handleCustomerRegistrationCompleted(Event event) {
        CustomerRegistrationResponse response = event.getArgument(0, CustomerRegistrationResponse.class);
        paymentService.registerBankAccount(
            response.customerId(),
            response.bankAccountId()
        );
    }

    public void handleMerchantRegistrationCompleted(Event event) {
        MerchantRegistrationResponse response = event.getArgument(0, MerchantRegistrationResponse.class);
        paymentService.registerBankAccount(
            response.merchantId(),
            response.bankAccountId()
        );
    }

    public void handleCustomerUnregistrationCompleted(Event event) {
        CustomerUnregistrationResponse response = event.getArgument(0, CustomerUnregistrationResponse.class);
        paymentService.unregisterBankAccount(response.customerId());
    }

    public void handleMerchantUnregistrationCompleted(Event event) {
        MerchantUnregistrationResponse response = event.getArgument(0, MerchantUnregistrationResponse.class);
        paymentService.unregisterBankAccount(response.merchantId());
    }

    public void handlePaymentRequested(Event event) {
        PaymentRequest request = event.getArgument(0, PaymentRequest.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        if (request.amount() <= 0) {
            Event failedEvent = new Event(EventTypes.PAYMENT_FAILED,
                    new Object[] { "Amount must be positive", correlationId });
            eventBus.publish(failedEvent);
            return;
        }

        try {
            payments.put(correlationId, new PaymentProcess(
                request.merchantId(),
                request.customerTokenId(),
                request.amount()
            ));

            TokenVerificationRequest tokenRequest = new TokenVerificationRequest(request.customerTokenId());

            Event tokenVerificationRequestedEvent = new Event(EventTypes.TOKEN_VERIFICATION_REQUESTED,
                    new Object[] { tokenRequest, correlationId });

            eventBus.publish(tokenVerificationRequestedEvent);
        } catch (Exception e) {
            Event paymentFailedEvent = new Event(EventTypes.PAYMENT_FAILED,
                    new Object[] { e.getMessage(), correlationId });

            eventBus.publish(paymentFailedEvent);
        }
    }

    public void handleTokenVerificationPassed(Event event) {
        TokenVerificationResponse response = event.getArgument(0, TokenVerificationResponse.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);
        PaymentProcess paymentProcess = payments.remove(correlationId);

        if (paymentProcess == null) {
            Event paymentFailedEvent = new Event(EventTypes.PAYMENT_FAILED,
                new Object[] { "No payment process found for correlation ID", correlationId });
            eventBus.publish(paymentFailedEvent);
            return;
        }

        try {
            Optional<String> customerBankAccountId = paymentService.getBankAccountId(response.customerId());
            Optional<String> merchantBankAccountId = paymentService.getBankAccountId(paymentProcess.merchantId());

            if (customerBankAccountId.isEmpty()) {
                // TODO: Fix this error message, it leaks information to merchant
                Event failedEvent = new Event(EventTypes.PAYMENT_FAILED,
                    new Object[] { "customer with id \"" + response.customerId() + "\" is unknown", correlationId });
                eventBus.publish(failedEvent);
                return;
            }

            if (merchantBankAccountId.isEmpty()) {
                Event failedEvent = new Event(EventTypes.PAYMENT_FAILED,
                    new Object[] { "merchant with id \"" + paymentProcess.merchantId() + "\" is unknown", correlationId });
                eventBus.publish(failedEvent);
                return;
            }

            // Transfer money via the bank
            bank.transferMoneyFromTo(
                customerBankAccountId.get(),
                merchantBankAccountId.get(),
                new BigDecimal(paymentProcess.amount),
                "DTU Pay transfer");

            // Record the payment
            paymentService.recordPayment(
                response.customerId(),
                paymentProcess.merchantId,
                paymentProcess.amount,
                customerBankAccountId.get(),
                merchantBankAccountId.get());

            PaymentResponse paymentResponse = new PaymentResponse(
                response.customerId(),
                paymentProcess.merchantId(),
                paymentProcess.custoemTokenId(),
                paymentProcess.amount());

            Event completedEvent = new Event(EventTypes.PAYMENT_COMPLETED,
                new Object[] { paymentResponse, correlationId });
            eventBus.publish(completedEvent);
        } catch (Exception e) {
            Event failedEvent = new Event(EventTypes.PAYMENT_FAILED, 
                new Object[] { e.getMessage(), correlationId });
            eventBus.publish(failedEvent);
        }
    }

    public void handleTokenVerificationFailed(Event event) {
        String errorMessage = event.getArgument(0, String.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);
        Event paymentFailedEvent = new Event(EventTypes.PAYMENT_FAILED, 
            new Object[] { errorMessage, correlationId });
        eventBus.publish(paymentFailedEvent);

        // clean up
        payments.remove(correlationId);
    }
      
    public record CustomerRegistrationResponse(CustomerId customerId, String bankAccountId) {}

    public record CustomerUnregistrationResponse(CustomerId customerId) {}

    public record MerchantRegistrationResponse(MerchantId merchantId, String bankAccountId) {}

    public record MerchantUnregistrationResponse(MerchantId merchantId) {}

    public record PaymentRequest(MerchantId merchantId, TokenId customerTokenId, int amount) {}
    
    public record PaymentResponse(CustomerId customerId, MerchantId merchantId, TokenId customerTokenId, Integer amount) {}

    public record TokenVerificationRequest(TokenId tokenId) {}

    public record TokenVerificationResponse(CustomerId customerId) {}
}
