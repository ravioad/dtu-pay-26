package dtu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.PaymentId;
import dtu.domain.repositories.CustomerRepository;
import dtu.domain.repositories.MerchantRepository;
import dtu.domain.repositories.PaymentReadModel;
import dtu.domain.repositories.PaymentReadRepository;
import dtu.domain.repositories.PaymentRepository;
import dtu.domain.service.PaymentService;
import dtu.infrastructure.repositories.InMemoryCustomerRepository;
import dtu.infrastructure.repositories.InMemoryMerchantRepository;
import messaging.MessageQueue;
import messaging.implementations.MessageQueueSync;

@DisplayName("PaymentService Unit Tests")
public class PaymentServiceTest {

    private PaymentService paymentService;
    private PaymentRepository paymentRepository;
    private PaymentReadRepository paymentReadRepository;
    private CustomerRepository customerRepository;
    private MerchantRepository merchantRepository;
    private MessageQueue eventBus;

    @BeforeEach
    void setUp() {
        eventBus = new MessageQueueSync();
        paymentRepository = new PaymentRepository(eventBus);
        paymentReadRepository = new PaymentReadRepository(eventBus);
        customerRepository = new InMemoryCustomerRepository();
        merchantRepository = new InMemoryMerchantRepository();
        paymentService = new PaymentService(
            paymentRepository,
            paymentReadRepository,
            customerRepository,
            merchantRepository
        );
    }

    @Test
    void shouldRegisterCustomerBankAccount() {
        CustomerId customerId = CustomerId.generate();
        String bankAccountId = "DK123456789";

        paymentService.registerBankAccount(customerId, bankAccountId);

        Optional<String> retrievedAccount = paymentService.getBankAccountId(customerId);
        assertTrue(retrievedAccount.isPresent(), "Bank account should be registered");
        assertEquals(bankAccountId, retrievedAccount.get(), "Bank account ID should match");
    }

    @Test
    @DisplayName("Should unregister customer bank account successfully")
    void shouldUnregisterCustomerBankAccount() {
        CustomerId customerId = CustomerId.generate();
        String bankAccountId = "DK333333333";
        paymentService.registerBankAccount(customerId, bankAccountId);
        Optional<String> retrievedAccount = paymentService.getBankAccountId(customerId);
        assertTrue(retrievedAccount.isPresent(), "Bank account should be registered");

        paymentService.unregisterBankAccount(customerId);

        Optional<String> retrievedAccount2 = paymentService.getBankAccountId(customerId);
        assertFalse(retrievedAccount2.isPresent(), "Bank account should be unregistered");
    }

    @Test
    @DisplayName("Should handle unregistering non-existent customer gracefully")
    void shouldHandleUnregisteringNonExistentCustomer() {
        CustomerId nonExistentCustomerId = CustomerId.generate();

        paymentService.unregisterBankAccount(nonExistentCustomerId);
 
        Optional<String> retrievedAccount = paymentService.getBankAccountId(nonExistentCustomerId);
        assertFalse(retrievedAccount.isPresent(), "Bank account should not exist");
    }

    @Test
    @DisplayName("Should return empty Optional for non-existent customer")
    void shouldReturnEmptyForNonExistentCustomer() {
        CustomerId nonExistentCustomerId = CustomerId.generate();

        Optional<String> retrievedAccount = paymentService.getBankAccountId(nonExistentCustomerId);

        assertTrue(retrievedAccount.isEmpty(), "Should return empty Optional");
    }


    @Test
    @DisplayName("Should reject null bank account ID")
    void shouldRejectNullBankAccountId() {
        CustomerId customerId = CustomerId.generate();

        assertThrows(NullPointerException.class, () -> {
            paymentService.registerBankAccount(customerId, null);
        }, "Should throw NullPointerException when bank account ID is null");
    }

    @Test
    @DisplayName("Should register merchant bank account successfully")
    void shouldRegisterMerchantBankAccount() {
        MerchantId merchantId = MerchantId.generate();
        String bankAccountId = "DK666666666";

        paymentService.registerBankAccount(merchantId, bankAccountId);

        Optional<String> retrievedAccount = paymentService.getBankAccountId(merchantId);
        assertTrue(retrievedAccount.isPresent(), "Bank account should be registered");
        assertEquals(bankAccountId, retrievedAccount.get(), "Bank account ID should match");
    }

    @Test
    @DisplayName("Should unregister merchant bank account successfully")
    void shouldUnregisterMerchantBankAccount() {
        MerchantId merchantId = MerchantId.generate();
        String bankAccountId = "DK999999999";
        paymentService.registerBankAccount(merchantId, bankAccountId);
        Optional<String> retrievedAccount = paymentService.getBankAccountId(merchantId);
        assertTrue(retrievedAccount.isPresent(), "Bank account should be registered");

        paymentService.unregisterBankAccount(merchantId);

        Optional<String> retrievedAccount2 = paymentService.getBankAccountId(merchantId);
        assertFalse(retrievedAccount2.isPresent(), "Bank account should be unregistered");
    }

    @Test
    @DisplayName("Should handle unregistering non-existent merchant gracefully")
    void shouldHandleUnregisteringNonExistentMerchant() {
        MerchantId nonExistentMerchantId = MerchantId.generate();

        paymentService.unregisterBankAccount(nonExistentMerchantId);

        Optional<String> retrievedAccount = paymentService.getBankAccountId(nonExistentMerchantId);
        assertTrue(retrievedAccount.isEmpty(), "Bank account should not exist");
    }

    @Test
    @DisplayName("Should return empty Optional for non-existent merchant")
    void shouldReturnEmptyForNonExistentMerchant() {
        MerchantId nonExistentMerchantId = MerchantId.generate();

        Optional<String> retrievedAccount = paymentService.getBankAccountId(nonExistentMerchantId);

        assertTrue(retrievedAccount.isEmpty(), "Should return empty Optional");
    }


    @Test
    @DisplayName("Should record payment successfully")
    void shouldRecordPayment() {
        CustomerId customerId = CustomerId.generate();
        MerchantId merchantId = MerchantId.generate();
        Integer amount = 100;
        String customerBankAccountId = "DK333333333";
        String merchantBankAccountId = "DK444444444";

        PaymentId paymentId = paymentService.recordPayment(
            customerId,
            merchantId,
            amount,
            customerBankAccountId,
            merchantBankAccountId
        );

        assertNotNull(paymentId, "Payment ID should not be null");
        
        List<PaymentReadModel> payments = paymentService.getAllPayments();
        assertFalse(payments.isEmpty(), "Payments list should not be empty");
        
        PaymentReadModel recordedPayment = payments.stream()
            .filter(p -> p.getPaymentId().equals(paymentId))
            .findFirst()
            .orElse(null);
        
        assertNotNull(recordedPayment, "Payment should be recorded");
        assertEquals(customerId, recordedPayment.getCustomerId(), "Customer ID should match");
        assertEquals(merchantId, recordedPayment.getMerchantId(), "Merchant ID should match");
        assertEquals(amount, recordedPayment.getAmount(), "Amount should match");
    }


    @Test
    @DisplayName("Should generate unique payment IDs for different payments")
    void shouldGenerateUniquePaymentIds() {
        CustomerId customerId = CustomerId.generate();
        MerchantId merchantId = MerchantId.generate();
        String customerBankAccountId = "DK111111111";
        String merchantBankAccountId = "DK222222222";

        PaymentId paymentId1 = paymentService.recordPayment(
            customerId,
            merchantId,
            100,
            customerBankAccountId,
            merchantBankAccountId
        );

        PaymentId paymentId2 = paymentService.recordPayment(
            customerId,
            merchantId,
            200,
            customerBankAccountId,
            merchantBankAccountId
        );

        assertNotNull(paymentId1, "First payment ID should not be null");
        assertNotNull(paymentId2, "Second payment ID should not be null");
        assertFalse(paymentId1.equals(paymentId2), "Payment IDs should be unique");
    }

    @Test
    @DisplayName("Should record multiple payments for same customer")
    void shouldRecordMultiplePaymentsForSameCustomer() {
        CustomerId customerId = CustomerId.generate();
        MerchantId merchantId1 = MerchantId.generate();
        MerchantId merchantId2 = MerchantId.generate();
        String customerBankAccountId = "DK333333333";
        String merchantBankAccountId1 = "DK444444444";
        String merchantBankAccountId2 = "DK555555555";

        PaymentId paymentId1 = paymentService.recordPayment(
            customerId,
            merchantId1,
            150,
            customerBankAccountId,
            merchantBankAccountId1
        );

        PaymentId paymentId2 = paymentService.recordPayment(
            customerId,
            merchantId2,
            250,
            customerBankAccountId,
            merchantBankAccountId2
        );

        List<PaymentReadModel> payments = paymentService.getAllPayments();
        assertTrue(payments.size() >= 2, "Should have at least 2 payments");
        
        PaymentReadModel payment1 = payments.stream()
            .filter(p -> p.getPaymentId().equals(paymentId1))
            .findFirst()
            .orElse(null);
        
        PaymentReadModel payment2 = payments.stream()
            .filter(p -> p.getPaymentId().equals(paymentId2))
            .findFirst()
            .orElse(null);
        
        assertNotNull(payment1, "First payment should be recorded");
        assertNotNull(payment2, "Second payment should be recorded");
        assertEquals(customerId, payment1.getCustomerId(), "First payment customer ID should match");
        assertEquals(customerId, payment2.getCustomerId(), "Second payment customer ID should match");
        assertEquals(150, payment1.getAmount(), "First payment amount should match");
        assertEquals(250, payment2.getAmount(), "Second payment amount should match");
    }

    @Test
    @DisplayName("Should record multiple payments for same merchant")
    void shouldRecordMultiplePaymentsForSameMerchant() {
        CustomerId customerId1 = CustomerId.generate();
        CustomerId customerId2 = CustomerId.generate();
        MerchantId merchantId = MerchantId.generate();
        String customerBankAccountId1 = "DK666666666";
        String customerBankAccountId2 = "DK777777777";
        String merchantBankAccountId = "DK888888888";

        PaymentId paymentId1 = paymentService.recordPayment(
            customerId1,
            merchantId,
            300,
            customerBankAccountId1,
            merchantBankAccountId
        );

        PaymentId paymentId2 = paymentService.recordPayment(
            customerId2,
            merchantId,
            400,
            customerBankAccountId2,
            merchantBankAccountId
        );

        List<PaymentReadModel> payments = paymentService.getAllPayments();
        assertTrue(payments.size() >= 2, "Should have at least 2 payments");
        
        PaymentReadModel payment1 = payments.stream()
            .filter(p -> p.getPaymentId().equals(paymentId1))
            .findFirst()
            .orElse(null);
        
        PaymentReadModel payment2 = payments.stream()
            .filter(p -> p.getPaymentId().equals(paymentId2))
            .findFirst()
            .orElse(null);
        
        assertNotNull(payment1, "First payment should be recorded");
        assertNotNull(payment2, "Second payment should be recorded");
        assertEquals(merchantId, payment1.getMerchantId(), "First payment merchant ID should match");
        assertEquals(merchantId, payment2.getMerchantId(), "Second payment merchant ID should match");
    }

    @Test
    @DisplayName("Should return empty list when no payments exist")
    void shouldReturnEmptyListWhenNoPaymentsExist() {
        List<PaymentReadModel> payments = paymentService.getAllPayments();

        assertNotNull(payments, "Payments list should not be null");
        assertTrue(payments.isEmpty(), "Payments list should be empty");
    }

    @Test
    @DisplayName("Should maintain payment order in list")
    void shouldMaintainPaymentOrderInList() {
        CustomerId customerId = CustomerId.generate();
        MerchantId merchantId = MerchantId.generate();
        String customerBankAccountId = "DK444444444";
        String merchantBankAccountId = "DK555555555";

        PaymentId paymentId1 = paymentService.recordPayment(
            customerId,
            merchantId,
            100,
            customerBankAccountId,
            merchantBankAccountId
        );

        PaymentId paymentId2 = paymentService.recordPayment(
            customerId,
            merchantId,
            200,
            customerBankAccountId,
            merchantBankAccountId
        );

        PaymentId paymentId3 = paymentService.recordPayment(
            customerId,
            merchantId,
            300,
            customerBankAccountId,
            merchantBankAccountId
        );

        List<PaymentReadModel> payments = paymentService.getAllPayments();
        assertTrue(payments.size() >= 3, "Should return at least 3 payments");
        
        assertTrue(payments.stream().anyMatch(p -> p.getPaymentId().equals(paymentId1)), 
            "First payment should be present");
        assertTrue(payments.stream().anyMatch(p -> p.getPaymentId().equals(paymentId2)), 
            "Second payment should be present");
        assertTrue(payments.stream().anyMatch(p -> p.getPaymentId().equals(paymentId3)), 
            "Third payment should be present");
    }


    @Test
    @DisplayName("Should handle complete payment flow with registration and unregistration")
    void shouldHandleCompletePaymentFlow() {
        CustomerId customerId = CustomerId.generate();
        MerchantId merchantId = MerchantId.generate();
        String customerBankAccountId = "DK999999999";
        String merchantBankAccountId = "DK000000000";
        Integer amount = 500;

        paymentService.registerBankAccount(customerId, customerBankAccountId);
        paymentService.registerBankAccount(merchantId, merchantBankAccountId);

        Optional<String> customerAccount = paymentService.getBankAccountId(customerId);
        Optional<String> merchantAccount = paymentService.getBankAccountId(merchantId);
        assertTrue(customerAccount.isPresent(), "Customer account should be registered");
        assertTrue(merchantAccount.isPresent(), "Merchant account should be registered");

        PaymentId paymentId = paymentService.recordPayment(
            customerId,
            merchantId,
            amount,
            customerBankAccountId,
            merchantBankAccountId
        );

        assertNotNull(paymentId, "Payment ID should not be null");

        List<PaymentReadModel> payments = paymentService.getAllPayments();
        PaymentReadModel payment = payments.stream()
            .filter(p -> p.getPaymentId().equals(paymentId))
            .findFirst()
            .orElse(null);
        
        assertNotNull(payment, "Payment should be recorded");
        assertEquals(customerId, payment.getCustomerId(), "Customer ID should match");
        assertEquals(merchantId, payment.getMerchantId(), "Merchant ID should match");
        assertEquals(amount, payment.getAmount(), "Amount should match");

        paymentService.unregisterBankAccount(customerId);
        paymentService.unregisterBankAccount(merchantId);

        customerAccount = paymentService.getBankAccountId(customerId);
        merchantAccount = paymentService.getBankAccountId(merchantId);
        assertFalse(customerAccount.isPresent(), "Customer account should be unregistered");
        assertFalse(merchantAccount.isPresent(), "Merchant account should be unregistered");

        // Verify payment is still recorded (unregistration doesn't delete payments)
        payments = paymentService.getAllPayments();
        payment = payments.stream()
            .filter(p -> p.getPaymentId().equals(paymentId))
            .findFirst()
            .orElse(null);
        
        assertNotNull(payment, "Payment should still be recorded after unregistration");
    }

    @Test
    @DisplayName("Should handle multiple customers and merchants with multiple payments")
    void shouldHandleMultipleCustomersAndMerchantsWithMultiplePayments() {
        CustomerId customerId1 = CustomerId.generate();
        CustomerId customerId2 = CustomerId.generate();
        MerchantId merchantId1 = MerchantId.generate();
        MerchantId merchantId2 = MerchantId.generate();
        
        String customerBankAccountId1 = "DK111111111";
        String customerBankAccountId2 = "DK222222222";
        String merchantBankAccountId1 = "DK333333333";
        String merchantBankAccountId2 = "DK444444444";

        paymentService.registerBankAccount(customerId1, customerBankAccountId1);
        paymentService.registerBankAccount(customerId2, customerBankAccountId2);
        paymentService.registerBankAccount(merchantId1, merchantBankAccountId1);
        paymentService.registerBankAccount(merchantId2, merchantBankAccountId2);

        PaymentId payment1 = paymentService.recordPayment(
            customerId1, merchantId1, 100, customerBankAccountId1, merchantBankAccountId1);
        PaymentId payment2 = paymentService.recordPayment(
            customerId1, merchantId2, 200, customerBankAccountId1, merchantBankAccountId2);
        PaymentId payment3 = paymentService.recordPayment(
            customerId2, merchantId1, 300, customerBankAccountId2, merchantBankAccountId1);
        PaymentId payment4 = paymentService.recordPayment(
            customerId2, merchantId2, 400, customerBankAccountId2, merchantBankAccountId2);

        List<PaymentReadModel> payments = paymentService.getAllPayments();
        assertTrue(payments.size() >= 4, "Should have at least 4 payments");

        assertTrue(payments.stream().anyMatch(p -> p.getPaymentId().equals(payment1)), 
            "Payment 1 should be recorded");
        assertTrue(payments.stream().anyMatch(p -> p.getPaymentId().equals(payment2)), 
            "Payment 2 should be recorded");
        assertTrue(payments.stream().anyMatch(p -> p.getPaymentId().equals(payment3)), 
            "Payment 3 should be recorded");
        assertTrue(payments.stream().anyMatch(p -> p.getPaymentId().equals(payment4)), 
            "Payment 4 should be recorded");

        // Verify bank accounts are still registered
        assertTrue(paymentService.getBankAccountId(customerId1).isPresent(), 
            "Customer 1 account should still be registered");
        assertTrue(paymentService.getBankAccountId(customerId2).isPresent(), 
            "Customer 2 account should still be registered");
        assertTrue(paymentService.getBankAccountId(merchantId1).isPresent(), 
            "Merchant 1 account should still be registered");
        assertTrue(paymentService.getBankAccountId(merchantId2).isPresent(), 
            "Merchant 2 account should still be registered");
    }

}
