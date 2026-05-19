package dtu.application.services;

import messaging.MessageQueue;
import messaging.implementations.RabbitMqQueue;
import dtu.domain.service.ReportService;
import dtu.domain.service.ReportServiceFactory;

public class ReportApplicationServiceFactory {
    static ReportApplicationService service = null;

    public ReportApplicationService getService() {
        if (service != null) {
            return service;
        }

        ReportService reportService = new ReportServiceFactory().getService();
        MessageQueue eventBus = new RabbitMqQueue();
        service = new ReportApplicationService(reportService, eventBus);
        return service;
    }
}
