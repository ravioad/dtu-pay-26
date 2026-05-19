package dtu;

import java.util.List;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.TokenId;
import dtu.dtos.CustomerPayment;
import dtu.dtos.Report;
import dtu.dtos.SimpleCustomerPayment;
import dtu.services.CustomerRegistrationService;
import dtu.services.CustomerReportService;
import dtu.services.CustomerUnregistrationService;
import dtu.services.TokenIssuanceService;

public class CustomerFacade {
    private CustomerRegistrationService registrationService;
    private CustomerUnregistrationService unregistrationService;
    private TokenIssuanceService tokenIssuanceService;
    private CustomerReportService reportService;

    public CustomerFacade(CustomerRegistrationService registrationService,
                          CustomerUnregistrationService unregistrationService,
                          TokenIssuanceService tokenIssuanceService,
                          CustomerReportService reportService) {
        this.registrationService = registrationService;
        this.unregistrationService = unregistrationService;
        this.tokenIssuanceService = tokenIssuanceService;
        this.reportService = reportService;
    }

    public CustomerId register(String firstName, String lastName, String cprNumber, String bankAccountId) throws Exception {
        return registrationService.registerCustomer(firstName, lastName, cprNumber, bankAccountId);
    }

    public void unregister(CustomerId customerId) throws Exception {
        unregistrationService.unregisterCustomer(customerId);
    }

    public List<String> getTokens(CustomerId customerId, int amount) throws Exception {
        return tokenIssuanceService.requestTokens(customerId, amount).stream().map(TokenId::toString).toList();
    }

    public Report<SimpleCustomerPayment> getCustomerPaymentsReport(CustomerId customerId) {
        Report<CustomerPayment> report = reportService.generateReport(customerId);
        return new Report<SimpleCustomerPayment>(
            report.payments().stream().map(CustomerPayment::toSimple).toList(),
            report.totalAmount(),
            report.numberOfPayments()
        );
    }
}
