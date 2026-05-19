package dtu;

import dtu.services.MerchantRegistrationService;
import dtu.services.MerchantReportService;
import dtu.services.MerchantUnregistrationService;
import dtu.services.PaymentService;
import messaging.MessageQueue;
import messaging.implementations.RabbitMqQueue;

public class MerchantFacadeFactory {
    private static MerchantFacade instance;

    public MerchantFacade getFacade() {
        if (instance != null) {
            return instance;
        }

        MessageQueue eventBus = new RabbitMqQueue();
        MerchantRegistrationService registrationService = new MerchantRegistrationService(eventBus);
        MerchantUnregistrationService unregistrationService = new MerchantUnregistrationService(eventBus);
        PaymentService paymentService = new PaymentService(eventBus);
        MerchantReportService reportService = new MerchantReportService(eventBus);
        instance = new MerchantFacade(registrationService, unregistrationService, paymentService, reportService);

        return instance;
    }
}
