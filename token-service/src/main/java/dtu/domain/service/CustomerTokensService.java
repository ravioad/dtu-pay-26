package dtu.domain.service;

import java.util.List;

import org.jmolecules.ddd.annotation.Service;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.CustomerTokens;
import dtu.domain.aggregate.TokenId;
import dtu.domain.repositories.CustomerTokensReadRepository;
import dtu.domain.repositories.CustomerTokensRepository;
import dtu.exceptions.CustomerTokensException;

@Service
public class CustomerTokensService {
    private CustomerTokensRepository repository;
    private CustomerTokensReadRepository readRepository;

    public CustomerTokensService(CustomerTokensRepository repository, CustomerTokensReadRepository readRepository) {
        this.readRepository = readRepository;
        this.repository = repository;
    }

    /* Command Operations */

    public List<TokenId> issueTokens(CustomerId customerId, Integer count) throws CustomerTokensException {
        CustomerTokens customerTokens = repository.getOrCreateById(customerId);

        // Caling customerTokens.getTokens() will not yet
        // yield the newly issued tokens (due to eventual consistency),
        // so we return the list of issued tokens early
        // (this is true for async message queue only)
        List<TokenId> issuedTokens = customerTokens.issueTokens(count);
        repository.save(customerTokens);
        return issuedTokens;
    }

    public CustomerId useToken(TokenId tokenId) throws CustomerTokensException {
        CustomerId customerId = readRepository.getCustomerIdByTokenId(tokenId)
                .orElseThrow(() -> new CustomerTokensException("Customer for token not found"));

        CustomerTokens customerTokens = repository.getOrCreateById(customerId);
        customerTokens.useToken(tokenId);
        repository.save(customerTokens);

        return customerId;
    }

    /* Query Operations */

    public List<TokenId> getUnusedTokensByCustomerId(CustomerId customerId) {
        return readRepository.getUnusedTokensByCustomerId(customerId);
    }
}
