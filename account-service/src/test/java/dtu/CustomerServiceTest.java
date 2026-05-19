package dtu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.repositories.CustomerReadModel;
import dtu.domain.service.CustomerService;
import dtu.domain.service.CustomerServiceFactory;
import dtu.exceptions.CustomerException;

// Enable this if we go back to using RabbitMQ for internal messaging
// @Disabled("Only works when using RabbitMq") 
public class CustomerServiceTest {
    private CustomerService customerService;

    @BeforeEach
    public void setup() {
        customerService = new CustomerServiceFactory().getService();
    }

    @Test
    public void testSuccesfulRegistrationAndUnregistration() throws InterruptedException, CustomerException {
        String firstName = "John";
        String lastName = "Doe";
        String cprNumber = "000000-0001";
        String bankAccountId = "DK123456789";

        // Register the customer
        CustomerId customerId = customerService.register(firstName, lastName, cprNumber, bankAccountId);

        // Wait for eventual consistency
        Thread.sleep(200);

        Optional<CustomerReadModel> retrievedCustomer;

        retrievedCustomer = customerService.getCustomerById(customerId);
        assertTrue(retrievedCustomer.isPresent());
        assertEquals(firstName, retrievedCustomer.get().getFirstName());
        assertEquals(lastName, retrievedCustomer.get().getLastName());
        assertEquals(cprNumber, retrievedCustomer.get().getCprNumber());
        assertEquals(bankAccountId, retrievedCustomer.get().getBankAccountId());

        // Unregister the customer
        customerService.unregister(customerId);

        // Wait for eventual consistency
        Thread.sleep(200);

        retrievedCustomer = customerService.getCustomerById(customerId);
        assertTrue(retrievedCustomer.isEmpty());
    }

    @Test
    public void testCustomerCannotRegisterTwice() throws InterruptedException, CustomerException {
        String firstName = "Jane";
        String lastName = "Smith";
        String cprNumber = "000000-0002";
        String bankAccountId = "DK987654321";

        // Register the customer
        CustomerId customerId = customerService.register(firstName, lastName, cprNumber, bankAccountId);

        // Wait for eventual consistency
        Thread.sleep(200);
        CustomerException exception = assertThrows(CustomerException.class, () -> {
            customerService.register(firstName, lastName, cprNumber, bankAccountId);
        });

        // Verify the exception message
        assertEquals("Customer with CPR number \"" + cprNumber + "\" is already registered", exception.getMessage());

        // Cleanup
        customerService.unregister(customerId);
    }

    @Test
    public void testNonExistentCustomerCannotUnregister() throws InterruptedException {
        // Try to unregister a non-existent customer
        CustomerId nonExistentId = new CustomerId(java.util.UUID.randomUUID());

        CustomerException exception = assertThrows(CustomerException.class, () -> {
            customerService.unregister(nonExistentId);
        });

        // Verify the exception message
        assertEquals("Customer with ID \"" + nonExistentId.toString() + "\" does not exist.", exception.getMessage());
    }
}
