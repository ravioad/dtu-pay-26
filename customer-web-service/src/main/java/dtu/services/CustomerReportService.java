package dtu.services;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import dtu.CorrelationId;
import dtu.EventTypes;
import dtu.domain.aggregate.CustomerId;
import dtu.dtos.CustomerPayment;
import dtu.dtos.Report;
import messaging.Event;
import messaging.MessageQueue;

public class CustomerReportService {
    private MessageQueue eventBus;

    private Map<CorrelationId, CompletableFuture<CustomerReportResult>> correlations = new ConcurrentHashMap<>();

    public CustomerReportService(MessageQueue eventBus) {
        this.eventBus = eventBus;
        this.eventBus.addHandler(EventTypes.CUSTOMER_REPORT_GENERATED, this::handleCustomerReportCompleted);
        // No fail scenario for report generation (assumed)
    }

    public Report<CustomerPayment> generateReport(CustomerId customerId) {
        CorrelationId correlationId = CorrelationId.generate();
        CompletableFuture<CustomerReportResult> future = new CompletableFuture<>();
        correlations.put(correlationId, future);

        CustomerReportRequest request = new CustomerReportRequest(customerId);
        Event event = new Event(EventTypes.CUSTOMER_REPORT_REQUESTED, 
            new Object[] { request, correlationId });
        eventBus.publish(event);

        CustomerReportResult result = correlations.get(correlationId).orTimeout(3, TimeUnit.SECONDS).join();
        // if (!result.success()) {
        //     throw new CustomerException(result.errorMessage());
        // }

        return result.report();
    }

    public void handleCustomerReportCompleted(Event event) {
        CustomerReportResponse response = event.getArgument(0, CustomerReportResponse.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<CustomerReportResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new CustomerReportResult(response.report() /*, true, null */));
        }
    }

    private record CustomerReportRequest(CustomerId customerId) {}

    private record CustomerReportResponse(Report<CustomerPayment> report) {}

    private record CustomerReportResult(Report<CustomerPayment> report /*, boolean success, String errorMessage */) {}
}
