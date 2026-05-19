package dtu.behaviourtests.steps;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;

import dtu.CorrelationId;
import dtu.application.services.ReportApplicationService;
import dtu.application.services.ReportApplicationService.CustomerReportRequest;
import dtu.application.services.ReportApplicationService.CustomerReportResponse;
import dtu.application.services.ReportApplicationService.ManagerReportResponse;
import dtu.application.services.ReportApplicationService.MerchantReportRequest;
import dtu.application.services.ReportApplicationService.MerchantReportResponse;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.dtos.CustomerPayment;
import dtu.domain.dtos.ManagerPayment;
import dtu.domain.dtos.MerchantPayment;
import dtu.domain.dtos.Report;
import dtu.domain.service.ReportService;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import messaging.Event;
import messaging.MessageQueue;

public class ReportApplicationServiceSteps {
    private MessageQueue eventBus = mock(MessageQueue.class);
    private ReportService reportService = mock(ReportService.class);
    private ReportApplicationService reportApplicationService = new ReportApplicationService(reportService, eventBus);
  
    private CorrelationId correlationId;
    private Object response;

    @When("a {string} event for a customer report is received")
    public void aEventForACustomerReportIsReceived(String eventName) {
        correlationId = CorrelationId.generate();

        CustomerId customerId = CustomerId.generate();
        CustomerReportRequest request = new CustomerReportRequest(customerId);
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        Report<CustomerPayment> report = new Report<>(new ArrayList<>(), 0, 0);
        response = new CustomerReportResponse(report);
        when(reportService.getCustomerReport(customerId)).thenReturn(report);

        reportApplicationService.handleCustomerReportRequested(event);
    }

    @When("a {string} event for a merchant report is received")
    public void aEventForAMerchantReportIsReceived(String eventName) {
        correlationId = CorrelationId.generate();

        MerchantId merchantId = MerchantId.generate();
        MerchantReportRequest request = new MerchantReportRequest(merchantId);
        
        Event event = new Event(eventName, new Object[] {
            request,
            correlationId,
        });

        Report<MerchantPayment> report = new Report<>(new ArrayList<>(), 0, 0);
        response = new MerchantReportResponse(report);
        when(reportService.getMerchantReport(merchantId)).thenReturn(report);

        reportApplicationService.handleMerchantReportRequested(event);
    }

    @When("a {string} event for a manager report is received")
    public void aEventForAManagerReportIsReceived(String eventName) {
        correlationId = CorrelationId.generate();
        
        Event event = new Event(eventName, new Object[] {
            correlationId
        });

        Report<ManagerPayment> report = new Report<>(new ArrayList<>(), 0, 0);
        response = new ManagerReportResponse(report);
        when(reportService.getManagerReport()).thenReturn(report);
        
        reportApplicationService.handleManagerReportRequested(event);
    }

    @Then("the {string} event is sent with the same correlation id")
    public void theEventIsSentWithTheSameCorrelationId(String eventName) {
        
        Event event = new Event(eventName, new Object[] {
            response,
            correlationId,
        });

        verify(eventBus).publish(event);
    }
}
    