package dtu.domain.repositories;

import java.util.Optional;

import org.jmolecules.ddd.annotation.Repository;

import messaging.MessageQueue;
import dtu.domain.aggregate.Customer;
import dtu.domain.aggregate.CustomerId;

@Repository
public class CustomerRepository {
	private CustomerEventStore eventStore;

	public CustomerRepository(MessageQueue bus) {
		eventStore = new CustomerEventStore(bus);
	}

	public Optional<Customer> getById(CustomerId customerId) {
		if (!eventStore.hasEventsFor(customerId)) {
			return Optional.empty();
		}
		return Optional.of(Customer.createFromEvents(eventStore.getEventsFor(customerId)));
	}

	public void save(Customer customer) {
		eventStore.addEvents(customer.getCustomerId(), customer.getAppliedEvents());
		customer.clearAppliedEvents();
	}
}
