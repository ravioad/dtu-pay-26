package dtu.domain.repositories;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.jmolecules.ddd.annotation.Repository;

import dtu.domain.EventTypes;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.events.CustomerRegistered;
import dtu.domain.events.CustomerUnregistered;
import messaging.MessageQueue;

@Repository
public class CustomerReadRepository {
	private Map<CustomerId, CustomerReadModel> customers = new HashMap<>();

	public CustomerReadRepository(MessageQueue eventQueue) {
		eventQueue.addHandler(EventTypes.CUSTOMER_REGISTERED, 
			e -> apply(e.getArgument(0, CustomerRegistered.class)));
		eventQueue.addHandler(EventTypes.CUSTOMER_UNREGISTERED,
			e -> apply(e.getArgument(0, CustomerUnregistered.class)));
	}

	public List<CustomerReadModel> getAllCustomers() {
		return new ArrayList<>(customers.values());
	}

	public Optional<CustomerReadModel> getCustomerById(CustomerId customerId) {
		CustomerReadModel customer = customers.get(customerId);
		return Optional.ofNullable(customer);
	}

	public Optional<CustomerReadModel> getCustomerByCprNumber(String cprNumber) {
		return customers.values().stream()
			.filter(customer -> cprNumber.equals(customer.getCprNumber()))
			.findFirst();
	}

	public void apply(CustomerRegistered event) {
		CustomerReadModel model = new CustomerReadModel();
		model.setCustomerId(event.getCustomerId());
		model.setFirstName(event.getFirstName());
		model.setLastName(event.getLastName());
		model.setCprNumber(event.getCprNumber());
		model.setBankAccountId(event.getBankAccountId());
		customers.put(event.getCustomerId(), model);
	}

	public void apply(CustomerUnregistered event) {
		customers.remove(event.getCustomerId());
	}
}
