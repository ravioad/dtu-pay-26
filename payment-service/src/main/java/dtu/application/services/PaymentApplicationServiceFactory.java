package dtu.application.services;

import dtu.domain.service.PaymentService;
import dtu.domain.service.PaymentServiceFactory;
import messaging.MessageQueue;
import messaging.implementations.RabbitMqQueue;

public class PaymentApplicationServiceFactory {
    static PaymentApplicationService service = null;

    public PaymentApplicationService getService() {
        if (service != null) {
            return service;
        }

        PaymentService paymentService = new PaymentServiceFactory().getService();
        MessageQueue eventBus = new RabbitMqQueue();
        service = new PaymentApplicationService(paymentService, eventBus);
        return service;
    }
}
