package dtu.application.services;

import dtu.CorrelationId;
import dtu.application.EventTypes;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.TokenId;
import dtu.domain.dtos.CustomerPayment;
import dtu.domain.dtos.ManagerPayment;
import dtu.domain.dtos.MerchantPayment;
import dtu.domain.dtos.Report;
import dtu.domain.service.ReportService;
import messaging.Event;
import messaging.MessageQueue;

public class ReportApplicationService {
    ReportService reportService;
    MessageQueue eventBus;

    public ReportApplicationService(ReportService reportService, MessageQueue eventBus) {
        this.reportService = reportService;
        this.eventBus = eventBus;
        this.eventBus.addHandler(EventTypes.PAYMENT_COMPLETED, this::handlePaymentCompleted);
        this.eventBus.addHandler(EventTypes.CUSTOMER_REPORT_REQUESTED, this::handleCustomerReportRequested);
        this.eventBus.addHandler(EventTypes.MERCHANT_REPORT_REQUESTED, this::handleMerchantReportRequested);  
        this.eventBus.addHandler(EventTypes.MANAGER_REPORT_REQUESTED, this::handleManagerReportRequested);
    }

    public void handlePaymentCompleted(Event event) {
        PaymentResponse response = event.getArgument(0, PaymentResponse.class);

        reportService.addPayment(
            response.customerId(),
            response.merchantId(),
            response.customerTokenId(),
            response.amount()
        );
    }

    public void handleCustomerReportRequested(Event event) {
        CustomerReportRequest request = event.getArgument(0, CustomerReportRequest.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        Report<CustomerPayment> report = reportService.getCustomerReport(request.customerId());

        CustomerReportResponse response = new CustomerReportResponse(report);

        Event customerReportGeneratedEvent = new Event(EventTypes.CUSTOMER_REPORT_GENERATED,
            new Object[] { response, correlationId });

        eventBus.publish(customerReportGeneratedEvent);
    }

    public void handleMerchantReportRequested(Event event) {
        MerchantReportRequest request = event.getArgument(0, MerchantReportRequest.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        Report<MerchantPayment> report = reportService.getMerchantReport(request.merchantId());

        MerchantReportResponse response = new MerchantReportResponse(report);

        Event merchantReportGeneratedEvent = new Event(EventTypes.MERCHANT_REPORT_GENERATED,
            new Object[] { response, correlationId });

        eventBus.publish(merchantReportGeneratedEvent);
    }

    public void handleManagerReportRequested(Event event) {
        CorrelationId correlationId = event.getArgument(0, CorrelationId.class);

        Report<ManagerPayment> report = reportService.getManagerReport();

        ManagerReportResponse response = new ManagerReportResponse(report);

        Event managerReportGeneratedEvent = new Event(EventTypes.MANAGER_REPORT_GENERATED,
            new Object[] { response, correlationId });

        eventBus.publish(managerReportGeneratedEvent);
    }

    public record PaymentResponse(CustomerId customerId, MerchantId merchantId, TokenId customerTokenId, Integer amount) {}

    public record CustomerReportRequest(CustomerId customerId) {}

    public record CustomerReportResponse(Report<CustomerPayment> report) {}

    public record MerchantReportRequest(MerchantId merchantId) {}

    public record MerchantReportResponse(Report<MerchantPayment> report) {}

    public record ManagerReportResponse(Report<ManagerPayment> report) {}
}
