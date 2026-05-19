package dtu.domain.service;

import dtu.infrastructure.repositories.InMemoryPaymentRepository;
import dtu.domain.repositories.PaymentRepository;

public class ReportServiceFactory {
    static ReportService service = null;

    public ReportService getService() {
        if (service != null) {
            return service;
        }

        PaymentRepository paymentRepository = new InMemoryPaymentRepository();
        service = new ReportService(paymentRepository);
        return service;
    }
}
