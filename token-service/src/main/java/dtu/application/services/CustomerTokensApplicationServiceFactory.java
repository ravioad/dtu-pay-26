package dtu.application.services;

import dtu.domain.service.CustomerTokensService;
import dtu.domain.service.CustomerTokensServiceFactory;
import messaging.MessageQueue;
import messaging.implementations.RabbitMqQueue;

public class CustomerTokensApplicationServiceFactory {
    static CustomerTokensApplicationService service = null;

    public CustomerTokensApplicationService getService() {
        if (service != null) {
            return service;
        }

        CustomerTokensService customerTokensService = new CustomerTokensServiceFactory().getService();
        MessageQueue eventBus = new RabbitMqQueue();
        service = new CustomerTokensApplicationService(customerTokensService, eventBus);
        return service;
    }
}
