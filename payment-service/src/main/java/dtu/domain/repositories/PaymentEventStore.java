package dtu.domain.repositories;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import dtu.domain.events.PaymentCompleted;
import lombok.NonNull;
import messaging.Event;
import messaging.MessageQueue;
import dtu.domain.EventTypes;
import dtu.domain.aggregate.PaymentId;
import dtu.domain.events.PaymentEvent;

public class PaymentEventStore {
    private Map<PaymentId, List<PaymentEvent>> store = new ConcurrentHashMap<>();

    private MessageQueue eventBus;

    public PaymentEventStore(MessageQueue bus) {
        this.eventBus = bus;
    }

    public void addEvent(PaymentId id, PaymentEvent event) {
        if (!store.containsKey(event.getPaymentId())) {
            store.put(event.getPaymentId(), new ArrayList<PaymentEvent>());
        }
        store.get(event.getPaymentId()).add(event);

        String eventType = switch (event) {
            case PaymentCompleted e -> EventTypes.PAYMENT_COMPLETED;
            default -> throw new IllegalArgumentException("Unknown event type");
        };
        eventBus.publish(new Event(eventType, new Object[] { event }));
    }

    public Stream<PaymentEvent> getEventsFor(PaymentId id) {
        if (!store.containsKey(id)) {
            return Stream.empty();
        }
        return store.get(id).stream();
    }

    public boolean hasEventsFor(PaymentId id) {
        return store.containsKey(id) && !store.get(id).isEmpty();
    }

    public void addEvents(@NonNull PaymentId paymentId, List<PaymentEvent> appliedEvents) {
        appliedEvents.stream().forEach(e -> addEvent(paymentId, e));
    }
}
