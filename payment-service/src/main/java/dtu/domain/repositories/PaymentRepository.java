package dtu.domain.repositories;

import java.util.Optional;

import org.jmolecules.ddd.annotation.Repository;

import messaging.MessageQueue;
import dtu.domain.aggregate.Payment;
import dtu.domain.aggregate.PaymentId;

@Repository
public class PaymentRepository {
    private PaymentEventStore eventStore;

    public PaymentRepository(MessageQueue bus) {
        eventStore = new PaymentEventStore(bus);
    }

    public Optional<Payment> getById(PaymentId paymentId) {
        if (!eventStore.hasEventsFor(paymentId)) {
            return Optional.empty();
        }
        return Optional.of(Payment.createFromEvents(eventStore.getEventsFor(paymentId)));
    }

    public void save(Payment payment) {
        eventStore.addEvents(payment.getPaymentId(), payment.getAppliedEvents());
        payment.clearAppliedEvents();
    }
}
