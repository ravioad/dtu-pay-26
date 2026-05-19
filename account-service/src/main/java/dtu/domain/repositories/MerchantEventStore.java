package dtu.domain.repositories;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import dtu.domain.EventTypes;
import dtu.domain.events.MerchantRegistered;
import dtu.domain.events.MerchantUnregistered;
import lombok.NonNull;
import messaging.Event;
import messaging.MessageQueue;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.events.MerchantEvent;

public class MerchantEventStore {
	private Map<MerchantId, List<MerchantEvent>> store = new ConcurrentHashMap<>();

	private MessageQueue eventBus;

	public MerchantEventStore(MessageQueue bus) {
		this.eventBus = bus;
	}

	public void addEvent(MerchantId id, MerchantEvent event) {
		if (!store.containsKey(event.getMerchantId())) {
			store.put(event.getMerchantId(), new ArrayList<MerchantEvent>());
		}
		store.get(event.getMerchantId()).add(event);

		String eventType = switch (event) {
			case MerchantRegistered e -> EventTypes.MERCHANT_REGISTERED;
			case MerchantUnregistered e -> EventTypes.MERCHANT_UNREGISTERED;
			default -> throw new IllegalArgumentException("Unknown event type");
		};
		eventBus.publish(new Event(eventType, new Object[] { event }));
	}

	public Stream<MerchantEvent> getEventsFor(MerchantId id) {
		if (!store.containsKey(id)) {
			return Stream.empty();
		}
		return store.get(id).stream();
	}

	public boolean hasEventsFor(MerchantId id) {
		return store.containsKey(id) && !store.get(id).isEmpty();
	}

	public void addEvents(@NonNull MerchantId merchantId, List<MerchantEvent> appliedEvents) {
		appliedEvents.stream().forEach(e -> addEvent(merchantId, e));
	}
}
