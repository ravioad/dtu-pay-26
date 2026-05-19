package dtu.infrastructure.repositories;

import java.util.ArrayList;
import java.util.List;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.TokenId;
import dtu.domain.repositories.PaymentReadModel;
import dtu.domain.repositories.PaymentRepository;

public class InMemoryPaymentRepository implements PaymentRepository {
    private final List<PaymentReadModel> payments = new ArrayList<>();

    public void addPayment(CustomerId customerId, MerchantId merchantId, TokenId customerTokenId, Integer amount) {
        PaymentReadModel payment = new PaymentReadModel(
            customerId,
            merchantId,
            customerTokenId,
            amount
        );

        payments.add(payment);
    }

    public List<PaymentReadModel> getAllPayments() {
        return new ArrayList<>(payments);
    }

    public List<PaymentReadModel> getPaymentsFor(CustomerId customerId) {
        return payments.stream()
            .filter(payment -> payment.customerId().equals(customerId))
            .toList();
    }

    public List<PaymentReadModel> getPaymentsFor(MerchantId merchantId) {
        return payments.stream()
            .filter(payment -> payment.merchantId().equals(merchantId))
            .toList();
    }
}
