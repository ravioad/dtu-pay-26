package dtu;

import dtu.services.ManagerReportService;
import messaging.MessageQueue;
import messaging.implementations.RabbitMqQueue;

public class ManagerFacadeFactory {
    private static ManagerFacade instance;

    public ManagerFacade getFacade() {
        if (instance != null) {
            return instance;
        }

        MessageQueue eventBus = new RabbitMqQueue();
        ManagerReportService reportService = new ManagerReportService(eventBus);
        instance = new ManagerFacade( reportService);

        return instance;
    }
}
