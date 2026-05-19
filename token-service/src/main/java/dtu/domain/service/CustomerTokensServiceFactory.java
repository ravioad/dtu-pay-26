package dtu.domain.service;

import dtu.domain.repositories.CustomerTokensReadRepository;
import dtu.domain.repositories.CustomerTokensRepository;
import messaging.MessageQueue;
import messaging.implementations.MessageQueueSync;

public class CustomerTokensServiceFactory {
    static CustomerTokensService service = null;

    public CustomerTokensService getService() {
        if (service != null) {
            return service;
        }

        MessageQueue eventBus = new MessageQueueSync();
        CustomerTokensRepository repository = new CustomerTokensRepository(eventBus);
        CustomerTokensReadRepository readRepository = new CustomerTokensReadRepository(eventBus);
        service = new CustomerTokensService(repository, readRepository);
        return service;
    }
}
