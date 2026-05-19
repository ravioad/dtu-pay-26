package dtu;

import dtu.services.CustomerRegistrationService;
import dtu.services.CustomerReportService;
import dtu.services.CustomerUnregistrationService;
import dtu.services.TokenIssuanceService;
import messaging.MessageQueue;
import messaging.implementations.RabbitMqQueue;

public class CustomerFacadeFactory {
    private static CustomerFacade instance;

    public CustomerFacade getFacade() {
        if (instance != null) {
            return instance;
        }

        MessageQueue eventBus = new RabbitMqQueue();
        CustomerRegistrationService registrationService = new CustomerRegistrationService(eventBus);
        CustomerUnregistrationService unregistrationService = new CustomerUnregistrationService(eventBus);
        TokenIssuanceService tokenIssuanceService = new TokenIssuanceService(eventBus);
        CustomerReportService reportService = new CustomerReportService(eventBus);
        instance = new CustomerFacade(registrationService, unregistrationService, tokenIssuanceService, reportService);

        return instance;
    }
}
