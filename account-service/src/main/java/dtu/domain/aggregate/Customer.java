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

import dtu.domain.events.CustomerEvent;
import dtu.domain.events.CustomerRegistered;
import dtu.domain.events.CustomerUnregistered;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@AggregateRoot
@Getter
public class Customer {
	@Identity
	private CustomerId customerId;
	private String firstName;
	private String lastName;
	private String cprNumber;
	private String bankAccountId;

	@Setter(AccessLevel.NONE)
	private List<CustomerEvent> appliedEvents = new ArrayList<CustomerEvent>();

	private Map<Class<? extends CustomerEvent>, Consumer<CustomerEvent>> handlers = new HashMap<>();

	public static Customer create(String firstName, String lastName, String cprNumber, String bankAccountId) {
		CustomerId customerId = new CustomerId(UUID.randomUUID());
		CustomerRegistered event = new CustomerRegistered(customerId, firstName, lastName, cprNumber, bankAccountId);
		Customer customer = new Customer();
		customer.customerId = event.getCustomerId();
		customer.appliedEvents.add(event);
		return customer;
	}

	public static Customer createFromEvents(Stream<CustomerEvent> events) {
		Customer customer = new Customer();
		customer.applyEvents(events);
		return customer;
	}

	public Customer() {
		registerEventHandlers();
	}

	private void registerEventHandlers() {
		handlers.put(CustomerRegistered.class, e -> apply((CustomerRegistered) e));
		handlers.put(CustomerUnregistered.class, e -> apply((CustomerUnregistered) e));
	}

	/* Business Logic */

	public void unregister() {
		CustomerUnregistered event = new CustomerUnregistered(this.customerId);
		this.appliedEvents.add(event);
	}

	/* Event Handling */

	private void applyEvents(Stream<CustomerEvent> events) throws Error {
		events.forEachOrdered(e -> {
			this.applyEvent(e);
		});

		if (this.getCustomerId() == null) {
			throw new Error("Customer does not exist");
		}
	}

	private void applyEvent(CustomerEvent e) {
		handlers.getOrDefault(e.getClass(), this::missingHandler).accept(e);
	}

	private void missingHandler(CustomerEvent e) {
		throw new Error("Handler for event " + e + " missing");
	}

	private void apply(CustomerRegistered event) {
		customerId = event.getCustomerId();
		firstName = event.getFirstName();
		lastName = event.getLastName();
		cprNumber = event.getCprNumber();
		bankAccountId = event.getBankAccountId();
	}

	private void apply(CustomerUnregistered event) {
		// Do nothing for now
	}

	public void clearAppliedEvents() {
		appliedEvents.clear();
	}
}
