package dtu.services;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import dtu.CorrelationId;
import dtu.EventTypes;
import dtu.dtos.ManagerPayment;
import dtu.dtos.Report;
import messaging.Event;
import messaging.MessageQueue;

public class ManagerReportService {
    private MessageQueue eventBus;

    private Map<CorrelationId, CompletableFuture<ManagerReportResult>> correlations = new ConcurrentHashMap<>();

    public ManagerReportService(MessageQueue eventBus) {
        this.eventBus = eventBus;
        this.eventBus.addHandler(EventTypes.MANAGER_REPORT_GENERATED, this::handleManagerReportCompleted);
        // No fail scenario for report generation (assumed)
    }

    public Report<ManagerPayment> generateReport() {
        CorrelationId correlationId = CorrelationId.generate();
        CompletableFuture<ManagerReportResult> future = new CompletableFuture<>();
        correlations.put(correlationId, future);

        Event event = new Event(EventTypes.MANAGER_REPORT_REQUESTED, 
            new Object[] { correlationId });
        eventBus.publish(event);

        ManagerReportResult result = correlations.get(correlationId).orTimeout(3, TimeUnit.SECONDS).join();
        // if (!result.success()) {
        //     throw new ManagerException(result.errorMessage());
        // }

        return result.report();
    }

    public void handleManagerReportCompleted(Event event) {
        ManagerReportResponse response = event.getArgument(0, ManagerReportResponse.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<ManagerReportResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new ManagerReportResult(response.report() /*, true, null */));
        }
    }

    private record ManagerReportResponse(Report<ManagerPayment> report) {}

    private record ManagerReportResult(Report<ManagerPayment> report /*, boolean success, String errorMessage */) {}
}
