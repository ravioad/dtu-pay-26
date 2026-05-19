package dtu.infrastructure.repositories;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import dtu.domain.aggregate.MerchantId;
import dtu.domain.repositories.MerchantRepository;

public class InMemoryMerchantRepository implements MerchantRepository {
    private Map<MerchantId, String> merchantBankAccounts = new ConcurrentHashMap<>();

    public void registerBankAccount(MerchantId merchantId, String newBankAccountId) {
        merchantBankAccounts.put(merchantId, newBankAccountId);
    }

    public void unregisterBankAccount(MerchantId merchantId) {
        merchantBankAccounts.remove(merchantId);
    }

    public Optional<String> getBankAccount(MerchantId merchantId) {
        return Optional.ofNullable(merchantBankAccounts.get(merchantId));
    }
}
