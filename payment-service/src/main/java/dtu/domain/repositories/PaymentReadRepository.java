package dtu.domain.repositories;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.jmolecules.ddd.annotation.Repository;

import messaging.MessageQueue;
import dtu.domain.EventTypes;
import dtu.domain.aggregate.PaymentId;
import dtu.domain.events.PaymentCompleted;

@Repository
public class PaymentReadRepository {
    private Map<PaymentId, PaymentReadModel> payments = new HashMap<>();

    public PaymentReadRepository(MessageQueue eventQueue) {
        eventQueue.addHandler(EventTypes.PAYMENT_COMPLETED,
            e -> apply(e.getArgument(0, PaymentCompleted.class)));
    }

    public List<PaymentReadModel> getAllPayments() {
        return new ArrayList<>(payments.values());
    }

    public Optional<PaymentReadModel> getPaymentById(PaymentId paymentId) {
        PaymentReadModel payment = payments.get(paymentId);
        return Optional.ofNullable(payment);
    }

    public void apply(PaymentCompleted event) {
        PaymentReadModel model = new PaymentReadModel();
        model.setPaymentId(event.getPaymentId());
        model.setCustomerId(event.getCustomerId());
        model.setMerchantId(event.getMerchantId());
        model.setAmount(event.getAmount());
        payments.put(event.getPaymentId(), model);
    }
}
