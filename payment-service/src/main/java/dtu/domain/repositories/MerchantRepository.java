package dtu.domain.repositories;

import java.util.Optional;

import org.jmolecules.ddd.annotation.Repository;

import dtu.domain.aggregate.MerchantId;

@Repository
public interface MerchantRepository {
    void registerBankAccount(MerchantId merchantId, String newBankAccountId);
    void unregisterBankAccount(MerchantId merchantId);
    Optional<String> getBankAccount(MerchantId merchantId);
}