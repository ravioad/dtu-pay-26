package dtu.domain.service;

import dtu.domain.repositories.CustomerRepository;
import dtu.domain.repositories.MerchantRepository;
import dtu.domain.repositories.PaymentReadRepository;
import dtu.domain.repositories.PaymentRepository;
import dtu.infrastructure.repositories.InMemoryCustomerRepository;
import dtu.infrastructure.repositories.InMemoryMerchantRepository;
import messaging.MessageQueue;
import messaging.implementations.MessageQueueSync;

public class PaymentServiceFactory {
    static PaymentService service = null;

    public PaymentService getService() {
        if (service != null) {
            return service;
        }

        MessageQueue eventBus = new MessageQueueSync();
        PaymentRepository repository = new PaymentRepository(eventBus);
        PaymentReadRepository readRepository = new PaymentReadRepository(eventBus);
        CustomerRepository customerRepository = new InMemoryCustomerRepository();
        MerchantRepository merchantRepository = new InMemoryMerchantRepository();
        service = new PaymentService(repository, readRepository, customerRepository, merchantRepository);
        return service;
    }
}
