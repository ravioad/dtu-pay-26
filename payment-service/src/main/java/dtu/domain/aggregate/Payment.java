package dtu.domain.aggregate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import dtu.domain.events.PaymentEvent;
import dtu.domain.events.PaymentCompleted;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@AggregateRoot
@Getter
public class Payment {
    @Identity
    private PaymentId paymentId;
    private CustomerId customerId;
    private MerchantId merchantId;
    private Integer amount;
    private String customerBankAccountId;
    private String merchantBankAccountId;

    @Setter(AccessLevel.NONE)
    private List<PaymentEvent> appliedEvents = new ArrayList<PaymentEvent>();

    private Map<Class<? extends PaymentEvent>, Consumer<PaymentEvent>> handlers = new HashMap<>();

    public static Payment create(CustomerId customerId, MerchantId merchantId, Integer amount, String customerBankAccountId, String merchantBankAccountId) {
        PaymentId paymentId = new PaymentId(UUID.randomUUID());
        PaymentCompleted event = new PaymentCompleted(paymentId, customerId, merchantId, amount, customerBankAccountId, merchantBankAccountId);
        Payment payment = new Payment();
        payment.paymentId = paymentId;
        payment.appliedEvents.add(event);
        return payment;
    }

    public static Payment createFromEvents(Stream<PaymentEvent> events) {
        Payment payment = new Payment();
        payment.applyEvents(events);
        return payment;
    }

    public Payment() {
        registerEventHandlers();
    }

    private void registerEventHandlers() {
        handlers.put(PaymentCompleted.class, e -> apply((PaymentCompleted) e));
    }

    /* Event Handling */

    private void applyEvents(Stream<PaymentEvent> events) throws Error {
        events.forEachOrdered(e -> {
            this.applyEvent(e);
        });

        if (this.getPaymentId() == null) {
            throw new Error("Payment does not exist");
        }
    }

    private void applyEvent(PaymentEvent e) {
        handlers.getOrDefault(e.getClass(), this::missingHandler).accept(e);
    }

    private void missingHandler(PaymentEvent e) {
        throw new Error("Handler for event " + e + " missing");
    }

    private void apply(PaymentCompleted event) {
        paymentId = event.getPaymentId();
        customerId = event.getCustomerId();
        merchantId = event.getMerchantId();
        amount = event.getAmount();
        customerBankAccountId = event.getCustomerBankAccountId();
        merchantBankAccountId = event.getMerchantBankAccountId();
    }

    public void clearAppliedEvents() {
        appliedEvents.clear();
    }
}
