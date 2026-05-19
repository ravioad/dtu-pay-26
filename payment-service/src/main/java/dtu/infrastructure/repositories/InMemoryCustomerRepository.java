package dtu.infrastructure.repositories;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.repositories.CustomerRepository;

public class InMemoryCustomerRepository implements CustomerRepository {
    private Map<CustomerId, String> customerBankAccounts = new ConcurrentHashMap<>();

    public void registerBankAccount(CustomerId customerId, String newBankAccountId) {
        customerBankAccounts.put(customerId, newBankAccountId);
    }

    public void unregisterBankAccount(CustomerId customerId) {
        customerBankAccounts.remove(customerId);
    }

    public Optional<String> getBankAccount(CustomerId customerId) {
        return Optional.ofNullable(customerBankAccounts.get(customerId));
    }
}
