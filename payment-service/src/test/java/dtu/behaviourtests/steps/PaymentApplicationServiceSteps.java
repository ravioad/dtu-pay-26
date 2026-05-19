package dtu.behaviourtests.steps;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import dtu.CorrelationId;
import dtu.application.services.PaymentApplicationService;
import dtu.application.services.PaymentApplicationService.CustomerRegistrationResponse;
import dtu.application.services.PaymentApplicationService.CustomerUnregistrationResponse;
import dtu.application.services.PaymentApplicationService.MerchantRegistrationResponse;
import dtu.application.services.PaymentApplicationService.MerchantUnregistrationResponse;
import dtu.application.services.PaymentApplicationService.PaymentRequest;
import dtu.application.services.PaymentApplicationService.PaymentResponse;
import dtu.application.services.PaymentApplicationService.TokenVerificationRequest;
import dtu.application.services.PaymentApplicationService.TokenVerificationResponse;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.TokenId;
import dtu.domain.service.PaymentService;
import dtu.ws.fastmoney.BankService;
import dtu.ws.fastmoney.BankServiceException_Exception;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import messaging.Event;
import messaging.MessageQueue;

public class PaymentApplicationServiceSteps {
    private MessageQueue eventBus = mock(MessageQueue.class);
    private PaymentService paymentService = mock(PaymentService.class);
    private BankService bankService = mock(BankService.class);
    private PaymentApplicationService paymentApplicationService = new PaymentApplicationService(paymentService, eventBus, bankService);
    
    private CorrelationId correlationId;
    
    private CustomerId customerId;
    private MerchantId merchantId;
    private TokenId tokenId;
    private String customerBankAccountId;
    private String merchantBankAccountId;
    private int paymentAmount = 100;


    @When("a CustomerRegistrationCompleted event is received")
    public void aCustomerRegistrationCompletedEventIsReceived() {
        customerId = CustomerId.generate();
        customerBankAccountId = "DK123456789";

        CustomerRegistrationResponse response = new CustomerRegistrationResponse(customerId, customerBankAccountId);
        Event event = new Event("CustomerRegistrationCompleted", new Object[] { response });

        paymentApplicationService.handleCustomerRegistrationCompleted(event);
    }

    @Then("the customer bank account is registered in payment service")
    public void theCustomerBankAccountIsRegisteredInPaymentService() {
        verify(paymentService).registerBankAccount(customerId, customerBankAccountId);
    }

    @When("a MerchantRegistrationCompleted event is received")
    public void aMerchantRegistrationCompletedEventIsReceived() {
        merchantId = MerchantId.generate();
        merchantBankAccountId = "DK987654321";

        MerchantRegistrationResponse response = new MerchantRegistrationResponse(merchantId, merchantBankAccountId);
        Event event = new Event("MerchantRegistrationCompleted", new Object[] { response });

        paymentApplicationService.handleMerchantRegistrationCompleted(event);
    }

    @Then("the merchant bank account is registered in payment service")
    public void theMerchantBankAccountIsRegisteredInPaymentService() {
        verify(paymentService).registerBankAccount(merchantId, merchantBankAccountId);
    }

    @When("a CustomerUnregistrationCompleted event is received")
    public void aCustomerUnregistrationCompletedEventIsReceived() {
        customerId = CustomerId.generate();

        CustomerUnregistrationResponse response = new CustomerUnregistrationResponse(customerId);
        Event event = new Event("CustomerUnregistrationCompleted", new Object[] { response });

        paymentApplicationService.handleCustomerUnregistrationCompleted(event);
    }

    @Then("the customer bank account is unregistered from payment service")
    public void theCustomerBankAccountIsUnregisteredFromPaymentService() {
        verify(paymentService).unregisterBankAccount(customerId);
    }

    @When("a MerchantUnregistrationCompleted event is received")
    public void aMerchantUnregistrationCompletedEventIsReceived() {
        merchantId = MerchantId.generate();

        MerchantUnregistrationResponse response = new MerchantUnregistrationResponse(merchantId);
        Event event = new Event("MerchantUnregistrationCompleted", new Object[] { response });

        paymentApplicationService.handleMerchantUnregistrationCompleted(event);
    }

    @Then("the merchant bank account is unregistered from payment service")
    public void theMerchantBankAccountIsUnregisteredFromPaymentService() {
        verify(paymentService).unregisterBankAccount(merchantId);
    }

    @Given("a customer with bank account is registered")
    public void aCustomerWithBankAccountIsRegistered() {
        customerId = CustomerId.generate();
        customerBankAccountId = "DK111111111";
        
        when(paymentService.getBankAccountId(customerId)).thenReturn(Optional.of(customerBankAccountId));
    }

    @Given("a merchant with bank account is registered")
    public void aMerchantWithBankAccountIsRegistered() {
        merchantId = MerchantId.generate();
        merchantBankAccountId = "DK222222222";
        
        when(paymentService.getBankAccountId(merchantId)).thenReturn(Optional.of(merchantBankAccountId));
    }

    @When("a PaymentRequested event is received with amount {int}")
    public void aPaymentRequestedEventIsReceivedWithAmount(Integer amount) {
        correlationId = CorrelationId.generate();
        tokenId = TokenId.generate();
        paymentAmount = amount;

        PaymentRequest request = new PaymentRequest(merchantId, tokenId, paymentAmount);
        Event event = new Event("PaymentRequested", new Object[] { request, correlationId });

        paymentApplicationService.handlePaymentRequested(event);
    }

    @Then("a TokenVerificationRequested event is published with the customer token")
    public void aTokenVerificationRequestedEventIsPublishedWithTheCustomerToken() {
        TokenVerificationRequest expectedRequest = new TokenVerificationRequest(tokenId);
        Event expectedEvent = new Event("TokenVerificationRequested", new Object[] { expectedRequest, correlationId });
        
        verify(eventBus).publish(expectedEvent);
    }

    @When("the TokenVerificationPassed event is received with the customer id")
    public void theTokenVerificationPassedEventIsReceivedWithTheCustomerId() {
        TokenVerificationResponse response = new TokenVerificationResponse(customerId);
        Event event = new Event("TokenVerificationPassed", new Object[] { response, correlationId });

        paymentApplicationService.handleTokenVerificationPassed(event);
    }

    @Then("the bank transfer is executed")
    public void theBankTransferIsExecuted() throws BankServiceException_Exception {
        verify(bankService).transferMoneyFromTo(
            eq(customerBankAccountId),
            eq(merchantBankAccountId),
            eq(new BigDecimal(paymentAmount)),
            eq("DTU Pay transfer")
        );
    }

    @Then("the payment is recorded")
    public void thePaymentIsRecorded() {
        verify(paymentService).recordPayment(
            eq(customerId),
            eq(merchantId),
            eq(paymentAmount),
            eq(customerBankAccountId),
            eq(merchantBankAccountId)
        );
    }


    @Then("the PaymentCompleted event is published")
    public void thePaymentCompletedEventIsPublished() {
        PaymentResponse expectedResponse = new PaymentResponse(customerId, merchantId, tokenId, paymentAmount);
        Event expectedEvent = new Event("PaymentCompleted", new Object[] { expectedResponse, correlationId });
        
        verify(eventBus).publish(expectedEvent);
    }

    @When("the TokenVerificationFailed event is received with error {string}")
    public void theTokenVerificationFailedEventIsReceivedWithError(String errorMessage) {
        Event event = new Event("TokenVerificationFailed", new Object[] { errorMessage, correlationId });

        paymentApplicationService.handleTokenVerificationFailed(event);
    }

    @Then("the PaymentFailed event is published with error {string}")
    public void thePaymentFailedEventIsPublishedWithError(String error) {
        Event expectedEvent = new Event("PaymentFailed", new Object[] { error, correlationId });
        verify(eventBus).publish(expectedEvent);
    }

    @Then("no TokenVerificationRequested event is published")
    public void noTokenVerificationRequestedEventIsPublished() {
        verify(eventBus, never()).publish(argThatHasType("TokenVerificationRequested"));
    }


    @When("the TokenVerificationPassed event is received with unknown customer id {string}")
    public void theTokenVerificationPassedEventIsReceivedWithUnknownCustomerId(String id) {
        // Create a customer ID that is NOT registered (no mock setup for it)
        CustomerId unknownCustomerId = CustomerId.fromString(id);
        when(paymentService.getBankAccountId(unknownCustomerId)).thenReturn(Optional.empty());
        
        TokenVerificationResponse response = new TokenVerificationResponse(unknownCustomerId);
        Event event = new Event("TokenVerificationPassed", new Object[] { response, correlationId });

        customerId = unknownCustomerId; // Store for verification
        paymentApplicationService.handleTokenVerificationPassed(event);
    }

    @Given("a merchant with unknown id {string}")
    public void aMerchantWithUnknownId(String id) {
        merchantId = MerchantId.fromString(id);
    }

    @Given("bank transfer will fail with error {string}")
    public void bankTransferWillFailWithError(String error) throws BankServiceException_Exception {
        doThrow(new BankServiceException_Exception(error, null))
            .when(bankService).transferMoneyFromTo(anyString(), anyString(), any(BigDecimal.class), anyString());
    }


    @When("the TokenVerificationPassed event is received without payment process")
    public void theTokenVerificationPassedEventIsReceivedWithoutPaymentProcess() {
        // Generate new correlation ID that has no associated payment process
        correlationId = CorrelationId.generate();
        customerId = CustomerId.generate();
        
        TokenVerificationResponse response = new TokenVerificationResponse(customerId);
        Event event = new Event("TokenVerificationPassed", new Object[] { response, correlationId });

        paymentApplicationService.handleTokenVerificationPassed(event);
    }


    private Event argThatHasType(String eventType) {
        return org.mockito.ArgumentMatchers.argThat(event -> 
            event != null && event.getType().equals(eventType)
        );
    }
}
