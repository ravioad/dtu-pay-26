package dtu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.TokenId;
import dtu.domain.service.CustomerTokensService;
import dtu.domain.service.CustomerTokensServiceFactory;
import dtu.exceptions.CustomerTokensException;

// Enable this if we go back to using RabbitMQ for internal messaging
// @Disabled("Only works when using RabbitMq")
public class TokenServiceTest {
    @Test
    public void testIssuanceAndVerification() throws InterruptedException, CustomerTokensException {
        CustomerTokensService customerTokensService = new CustomerTokensServiceFactory().getService();

        CustomerId customerId = CustomerId.fromString("44cf7bf5-f99c-43cb-bb60-5ab54f818d12");

        List<TokenId> tokensIds = customerTokensService.issueTokens(customerId, 1);

        // Wait for eventual consistency
        Thread.sleep(200);

        List<TokenId> unusuedTokenIds;
        
        unusuedTokenIds = customerTokensService.getUnusedTokensByCustomerId(customerId);
        assertEquals(1, unusuedTokenIds.size());

        TokenId tokenId = tokensIds.get(0);
        customerTokensService.useToken(tokenId);

        // Wait for eventual consistency
        Thread.sleep(200);

        unusuedTokenIds = customerTokensService.getUnusedTokensByCustomerId(customerId);
        assertTrue(unusuedTokenIds.isEmpty());
    }

    @Test
    public void testCannotUseTokenTwice() throws InterruptedException, CustomerTokensException {
        CustomerTokensService customerTokensService = new CustomerTokensServiceFactory().getService();

        Exception exception = null;
        CustomerId customerId = CustomerId.fromString("44cf7bf5-f99c-43cb-bb60-5ab54f818d12");

        try {
            List<TokenId> tokensIds = customerTokensService.issueTokens(customerId, 1);
            TokenId tokenId = tokensIds.get(0);

            // Wait for eventual consistency
            Thread.sleep(200);
            
            customerTokensService.useToken(tokenId);

            // Wait for eventual consistency
            Thread.sleep(200);

            customerTokensService.useToken(tokenId);
        } catch (Exception e) {
            exception = e;
        }

        assertNotNull(exception);
        assertInstanceOf(CustomerTokensException.class, exception);
        assertEquals("Token already used", exception.getMessage());
    }

    @Test
    public void testCannotUseInvalidToken() throws InterruptedException, CustomerTokensException {
        CustomerTokensService customerTokensService = new CustomerTokensServiceFactory().getService();

        Exception exception = null;

        try {
            TokenId tokenId = TokenId.fromString("44cf7bf5-f99c-43cb-bb60-5ab54f818d12");
            customerTokensService.useToken(tokenId);
        } catch (Exception e) {
            exception = e;
        }

        assertNotNull(exception);
        assertInstanceOf(CustomerTokensException.class, exception);
        assertEquals("Customer for token not found", exception.getMessage());
    }
}
