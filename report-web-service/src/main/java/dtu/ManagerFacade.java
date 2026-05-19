package dtu;

import dtu.dtos.ManagerPayment;
import dtu.dtos.Report;
import dtu.dtos.SimpleManagerPayment;
import dtu.services.ManagerReportService;

public class ManagerFacade {
    private ManagerReportService reportService;

    public ManagerFacade(ManagerReportService reportService) {
        this.reportService = reportService;
    }

    public Report<SimpleManagerPayment> getManagerPaymentsReport() {
        Report<ManagerPayment> report = reportService.generateReport();
        return new Report<SimpleManagerPayment>(
            report.payments().stream().map(ManagerPayment::toSimple).toList(),
            report.totalAmount(),
            report.numberOfPayments()
        );
    }
}
