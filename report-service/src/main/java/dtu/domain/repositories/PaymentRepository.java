package dtu.domain.repositories;

import java.util.List;

import org.jmolecules.ddd.annotation.Repository;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.TokenId;

@Repository
public interface PaymentRepository {
    void addPayment(CustomerId customerId, MerchantId merchantId, TokenId customerTokenId, Integer amount);
    List<PaymentReadModel> getAllPayments();
    List<PaymentReadModel> getPaymentsFor(CustomerId customerId);
    List<PaymentReadModel> getPaymentsFor(MerchantId merchantId);
}