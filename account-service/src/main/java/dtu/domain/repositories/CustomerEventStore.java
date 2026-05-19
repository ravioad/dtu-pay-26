package dtu.domain.repositories;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import lombok.NonNull;
import messaging.Event;
import messaging.MessageQueue;
import dtu.domain.EventTypes;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.events.CustomerEvent;
import dtu.domain.events.CustomerRegistered;
import dtu.domain.events.CustomerUnregistered;

public class CustomerEventStore {
	private Map<CustomerId, List<CustomerEvent>> store = new ConcurrentHashMap<>();

	private MessageQueue eventBus;

	public CustomerEventStore(MessageQueue bus) {
		this.eventBus = bus;
	}

	public void addEvent(CustomerId id, CustomerEvent event) {
		if (!store.containsKey(event.getCustomerId())) {
			store.put(event.getCustomerId(), new ArrayList<CustomerEvent>());
		}
		store.get(event.getCustomerId()).add(event);

		String eventType = switch (event) {
			case CustomerRegistered e -> EventTypes.CUSTOMER_REGISTERED;
			case CustomerUnregistered e -> EventTypes.CUSTOMER_UNREGISTERED;
			default -> throw new IllegalArgumentException("Unknown event type");
		};
		eventBus.publish(new Event(eventType, new Object[] { event }));
	}

	public Stream<CustomerEvent> getEventsFor(CustomerId id) {
		if (!store.containsKey(id)) {
			return Stream.empty();
		}
		return store.get(id).stream();
	}

	public boolean hasEventsFor(CustomerId id) {
		return store.containsKey(id) && !store.get(id).isEmpty();
	}

	public void addEvents(@NonNull CustomerId customerId, List<CustomerEvent> appliedEvents) {
		appliedEvents.stream().forEach(e -> addEvent(customerId, e));
	}
}
