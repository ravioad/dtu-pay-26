package dtu.services;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import dtu.CorrelationId;
import dtu.EventTypes;
import dtu.domain.aggregate.MerchantId;
import dtu.dtos.MerchantPayment;
import dtu.dtos.Report;
import messaging.Event;
import messaging.MessageQueue;

public class MerchantReportService {
    private MessageQueue eventBus;

    private Map<CorrelationId, CompletableFuture<MerchantReportResult>> correlations = new ConcurrentHashMap<>();

    public MerchantReportService(MessageQueue eventBus) {
        this.eventBus = eventBus;
        this.eventBus.addHandler(EventTypes.MERCHANT_REPORT_GENERATED, this::handleMerchantReportCompleted);
        // No fail scenario for report generation (assumed)
    }

    public Report<MerchantPayment> generateReport(MerchantId merchantId) {
        CorrelationId correlationId = CorrelationId.generate();
        CompletableFuture<MerchantReportResult> future = new CompletableFuture<>();
        correlations.put(correlationId, future);

        MerchantReportRequest request = new MerchantReportRequest(merchantId);
        Event event = new Event(EventTypes.MERCHANT_REPORT_REQUESTED, 
            new Object[] { request, correlationId });
        eventBus.publish(event);

        MerchantReportResult result = correlations.get(correlationId).orTimeout(3, TimeUnit.SECONDS).join();
        // if (!result.success()) {
        //     throw new MerchantException(result.errorMessage());
        // }

        return result.report();
    }

    public void handleMerchantReportCompleted(Event event) {
        MerchantReportResponse response = event.getArgument(0, MerchantReportResponse.class);
        CorrelationId correlationId = event.getArgument(1, CorrelationId.class);

        CompletableFuture<MerchantReportResult> future = correlations.get(correlationId);
        if (future != null) {
            future.complete(new MerchantReportResult(response.report() /*, true, null */));
        }
    }

    private record MerchantReportRequest(MerchantId merchantId) {}

    private record MerchantReportResponse(Report<MerchantPayment> report) {}

    private record MerchantReportResult(Report<MerchantPayment> report /*, boolean success, String errorMessage */) {}
}
