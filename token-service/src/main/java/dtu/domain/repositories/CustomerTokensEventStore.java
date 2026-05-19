package dtu.domain.repositories;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import dtu.domain.events.CustomerTokensCreated;
import dtu.domain.events.CustomerTokenIssued;
import dtu.domain.events.CustomerTokenUsed;
import lombok.NonNull;
import messaging.Event;
import messaging.MessageQueue;
import dtu.domain.EventTypes;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.events.CustomerTokenEvent;

public class CustomerTokensEventStore {
    private Map<CustomerId, List<CustomerTokenEvent>> store = new ConcurrentHashMap<>();

    private MessageQueue eventBus;

    public CustomerTokensEventStore(MessageQueue bus) {
        this.eventBus = bus;
    }

    public void addEvent(CustomerId id, CustomerTokenEvent event) {
        if (!store.containsKey(event.getCustomerId())) {
            store.put(event.getCustomerId(), new ArrayList<CustomerTokenEvent>());
        }
        store.get(event.getCustomerId()).add(event);

        String eventType = switch (event) {
            case CustomerTokensCreated e -> EventTypes.CUSTOMER_TOKENS_CREATED;
            case CustomerTokenIssued e -> EventTypes.TOKEN_CREATED;
            case CustomerTokenUsed e -> EventTypes.TOKEN_USED;
            default -> throw new IllegalArgumentException("Unknown event type");
        };
        eventBus.publish(new Event(eventType, new Object[] { event }));
    }

    public Stream<CustomerTokenEvent> getEventsFor(CustomerId id) {
        if (!store.containsKey(id)) {
            return Stream.empty();
        }
        return store.get(id).stream();
    }

    public boolean hasEventsFor(CustomerId id) {
        return store.containsKey(id) && !store.get(id).isEmpty();
    }

    public void addEvents(@NonNull CustomerId custoemrId, List<CustomerTokenEvent> appliedEvents) {
        appliedEvents.stream().forEach(e -> addEvent(custoemrId, e));
    }
}
