package dtu.domain.aggregate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import dtu.domain.events.CustomerTokenEvent;
import dtu.domain.events.CustomerTokensCreated;
import dtu.domain.events.CustomerTokenIssued;
import dtu.domain.events.CustomerTokenUsed;
import dtu.exceptions.CustomerTokensException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@AggregateRoot
@Getter
public class CustomerTokens {
    @Identity
    private CustomerId customerId;
    private Map<TokenId, Token> tokens = new HashMap<>();

    @Setter(AccessLevel.NONE)
    private List<CustomerTokenEvent> appliedEvents = new ArrayList<CustomerTokenEvent>();

    private Map<Class<? extends CustomerTokenEvent>, Consumer<CustomerTokenEvent>> handlers = new HashMap<>();

    public static CustomerTokens create(CustomerId customerId) {
        CustomerTokensCreated event = new CustomerTokensCreated(customerId);
        CustomerTokens customerTokens = new CustomerTokens();
        customerTokens.customerId = customerId;
        customerTokens.appliedEvents.add(event);
        return customerTokens;
    }

    public static CustomerTokens createFromEvents(Stream<CustomerTokenEvent> events) {
        CustomerTokens customerTokens = new CustomerTokens();
        customerTokens.applyEvents(events);
        return customerTokens;
    }

    public CustomerTokens() {
        registerEventHandlers();
    }

    private void registerEventHandlers() {
        handlers.put(CustomerTokensCreated.class, e -> apply((CustomerTokensCreated) e));
        handlers.put(CustomerTokenIssued.class, e -> apply((CustomerTokenIssued) e));
        handlers.put(CustomerTokenUsed.class, e -> apply((CustomerTokenUsed) e));
    }

    /* Business Logic */

    /**
     * Updated validation logic
     */
    public List<TokenId> issueTokens(int count) throws CustomerTokensException {
        if (count <= 0) {
            throw new CustomerTokensException("Cannot issue less than 1 token");
        }

        if (count > 5) {
            throw new CustomerTokensException("Cannot issue more than 5 tokens at once");
        }

        int unusedTokenCount = (int) this.tokens.values().stream().filter(t -> !t.isUsed()).count();
        if (unusedTokenCount > 1) {
            throw new CustomerTokensException("Cannot issue new tokens: More than one unused token exists");
        }

        List<TokenId> issuedTokenIds = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            TokenId tokenId = new TokenId(UUID.randomUUID());
            CustomerTokenIssued event = new CustomerTokenIssued(customerId, tokenId);
            this.appliedEvents.add(event);
            issuedTokenIds.add(tokenId);
        }

        return issuedTokenIds;
    }

    /**
     * Updated validation logic
     */
    public CustomerId useToken(TokenId tokenId) throws CustomerTokensException {
        Token token = this.tokens.get(tokenId);

        if (token == null) {
            throw new CustomerTokensException("Token not found");
        }

        if (token.isUsed()) {
            throw new CustomerTokensException("Token already used");
        }

        CustomerTokenUsed event = new CustomerTokenUsed(customerId, tokenId);
        this.appliedEvents.add(event);

        return this.customerId;
    }

    /* Event Handling */

    private void applyEvents(Stream<CustomerTokenEvent> events) throws Error {
        events.forEachOrdered(e -> {
            this.applyEvent(e);
        });

        if (this.getCustomerId() == null) {
            throw new Error("Customer does not exist");
        }
    }

    private void applyEvent(CustomerTokenEvent e) {
        handlers.getOrDefault(e.getClass(), this::missingHandler).accept(e);
    }

    private void missingHandler(CustomerTokenEvent e) {
        throw new Error("Handler for event " + e + " missing");
    }

    private void apply(CustomerTokensCreated event) {
        this.customerId = event.getCustomerId();
    }

    private void apply(CustomerTokenIssued event) {
        Token token = new Token(event.getTokenId(), false);
        this.tokens.put(event.getTokenId(), token);
    }

    private void apply(CustomerTokenUsed event) {
        Token token = this.tokens.get(event.getTokenId());
        if (token != null) {
            token.markAsUsed();
        }
    }

    public void clearAppliedEvents() {
        appliedEvents.clear();
    }
}
