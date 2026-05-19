package dtu.domain.repositories;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.jmolecules.ddd.annotation.Repository;

import messaging.MessageQueue;
import dtu.domain.EventTypes;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.TokenId;
import dtu.domain.events.CustomerTokenIssued;
import dtu.domain.events.CustomerTokenUsed;

@Repository
public class CustomerTokensReadRepository {
    private Map<CustomerId, List<TokenId>> unusedTokens = new HashMap<>();
    private Map<TokenId, CustomerId> tokenToCustomer = new HashMap<>();

    public CustomerTokensReadRepository(MessageQueue eventQueue) {
        eventQueue.addHandler(EventTypes.TOKEN_CREATED,
            e -> apply(e.getArgument(0, CustomerTokenIssued.class)));
        eventQueue.addHandler(EventTypes.TOKEN_USED,
            e -> apply(e.getArgument(0, CustomerTokenUsed.class)));
    }

    public List<TokenId> getUnusedTokensByCustomerId(CustomerId customerId) {
        return unusedTokens.getOrDefault(customerId, new ArrayList<>());
    }

    public Optional<CustomerId> getCustomerIdByTokenId(TokenId tokenId) {
        return Optional.ofNullable(tokenToCustomer.get(tokenId));
    }

    private void apply(CustomerTokenIssued event) {
        unusedTokens.computeIfAbsent(event.getCustomerId(), k -> new ArrayList<>()).add(event.getTokenId());

        tokenToCustomer.put(event.getTokenId(), event.getCustomerId());
    }

    private void apply(CustomerTokenUsed event) {
        List<TokenId> tokens = unusedTokens.get(event.getCustomerId());
        if (tokens != null) {
            tokens.remove(event.getTokenId());
        }

        // Do not remove, we want to know which customer had the token,
        // so we can track used tokens and provide useful errors.
        // tokenToCustomer.remove(event.getTokenId());
    }
}
