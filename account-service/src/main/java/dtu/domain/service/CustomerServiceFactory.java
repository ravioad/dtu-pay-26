package dtu.domain.service;

import dtu.domain.repositories.CustomerReadRepository;
import dtu.domain.repositories.CustomerRepository;
import messaging.MessageQueue;
import messaging.implementations.MessageQueueSync;

public class CustomerServiceFactory {
	static CustomerService service = null;

	public CustomerService getService() {
		if (service != null) {
			return service;
		}

		MessageQueue eventBus = new MessageQueueSync();
		CustomerRepository customerRepository = new CustomerRepository(eventBus);
		CustomerReadRepository customerReadRepository = new CustomerReadRepository(eventBus);
		service = new CustomerService(customerRepository, customerReadRepository);

		return service;
	}
}
