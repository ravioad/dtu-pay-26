package dtu.domain.repositories;

import java.util.Optional;

import org.jmolecules.ddd.annotation.Repository;

import dtu.domain.aggregate.CustomerId;

@Repository
public interface CustomerRepository {
    void registerBankAccount(CustomerId customerId, String newBankAccountId);
    void unregisterBankAccount(CustomerId customerId);
    Optional<String> getBankAccount(CustomerId customerId);
}