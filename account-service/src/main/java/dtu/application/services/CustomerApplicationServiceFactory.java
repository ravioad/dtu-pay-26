package dtu.application.services;

import dtu.domain.service.CustomerService;
import dtu.domain.service.CustomerServiceFactory;
import messaging.MessageQueue;
import messaging.implementations.RabbitMqQueue;

public class CustomerApplicationServiceFactory {
    static CustomerApplicationService service = null;

	public CustomerApplicationService getService() {
		if (service != null) {
			return service;
		}

        MessageQueue eventBus = new RabbitMqQueue();
        CustomerService customerService = new CustomerServiceFactory().getService();
		service = new CustomerApplicationService(customerService, eventBus);

		return service;
	}
}
