package dtu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dtu.domain.aggregate.MerchantId;
import dtu.domain.repositories.MerchantReadModel;
import dtu.domain.service.MerchantService;
import dtu.domain.service.MerchantServiceFactory;
import dtu.exceptions.MerchantException;

// Enable this if we go back to using RabbitMQ for internal messaging
// @Disabled("Only works when using RabbitMq")
public class MerchantServiceTest {
    private MerchantService merchantService;

    @BeforeEach
    public void setup() {
        merchantService = new MerchantServiceFactory().getService();
    }

    @Test
    public void testSuccesfulRegistrationAndUnregistration() throws InterruptedException, MerchantException {
        String firstName = "John";
        String lastName = "Doe";
        String cprNumber = "000000-0001";
        String bankAccountId = "DK123456789";

        // Register the merchant
        MerchantId merchantId = merchantService.register(firstName, lastName, cprNumber, bankAccountId);

        // Wait for eventual consistency
        Thread.sleep(200);

        Optional<MerchantReadModel> retrievedMerchant;

        retrievedMerchant = merchantService.getMerchantById(merchantId);
        assertTrue(retrievedMerchant.isPresent());
        assertEquals(firstName, retrievedMerchant.get().getFirstName());
        assertEquals(lastName, retrievedMerchant.get().getLastName());
        assertEquals(cprNumber, retrievedMerchant.get().getCprNumber());
        assertEquals(bankAccountId, retrievedMerchant.get().getBankAccountId());

        // Unregister the merchant
        merchantService.unregister(merchantId);

        // Wait for eventual consistency
        Thread.sleep(200);

        retrievedMerchant = merchantService.getMerchantById(merchantId);
        assertTrue(retrievedMerchant.isEmpty());
    }

    @Test
    public void testMerchantCannotRegisterTwice() throws InterruptedException, MerchantException {
        String firstName = "Jane";
        String lastName = "Smith";
        String cprNumber = "000000-0002";
        String bankAccountId = "DK987654321";

        // Register the merchant
        MerchantId merchantId = merchantService.register(firstName, lastName, cprNumber, bankAccountId);

        // Wait for eventual consistency
        Thread.sleep(200);
        MerchantException exception = assertThrows(MerchantException.class, () -> {
            merchantService.register(firstName, lastName, cprNumber, bankAccountId);
        });

        // Verify the exception message
        assertEquals("Merchant with CPR number \"" + cprNumber + "\" is already registered", exception.getMessage());

        // Cleanup
        merchantService.unregister(merchantId);
    }

    @Test
    public void testNonExistentMerchantCannotUnregister() throws InterruptedException {
        // Try to unregister a non-existent merchant
        MerchantId nonExistentId = new MerchantId(java.util.UUID.randomUUID());

        MerchantException exception = assertThrows(MerchantException.class, () -> {
            merchantService.unregister(nonExistentId);
        });

        // Verify the exception message
        assertEquals("Merchant with ID \"" + nonExistentId.toString() + "\" does not exist.", exception.getMessage());
    }
}
