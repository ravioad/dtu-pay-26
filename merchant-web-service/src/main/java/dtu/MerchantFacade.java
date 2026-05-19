package dtu;

import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.TokenId;
import dtu.dtos.MerchantPayment;
import dtu.dtos.Report;
import dtu.dtos.SimpleMerchantPayment;
import dtu.services.MerchantRegistrationService;
import dtu.services.MerchantReportService;
import dtu.services.MerchantUnregistrationService;
import dtu.services.PaymentService;

public class MerchantFacade {
    private MerchantRegistrationService registrationService;
    private MerchantUnregistrationService unregistrationService;
    private PaymentService paymentService;
    private MerchantReportService reportService;

    public MerchantFacade(MerchantRegistrationService registrationService,
                          MerchantUnregistrationService unregistrationService,
                          PaymentService paymentService,
                          MerchantReportService reportService) {
        this.registrationService = registrationService;
        this.unregistrationService = unregistrationService;
        this.paymentService = paymentService;
        this.reportService = reportService;
    }

    public MerchantId register(String firstName, String lastName, String cprNumber, String bankAccountId) throws Exception {
        return registrationService.registerMerchant(firstName, lastName, cprNumber, bankAccountId);
    }

    public void unregister(MerchantId customerId) throws Exception {
        unregistrationService.unregisterMerchant(customerId);
    }

    public void pay(MerchantId merchantId, TokenId customerTokenId, Integer amount) throws Exception {
        paymentService.pay(merchantId, customerTokenId, amount);
    }

    public Report<SimpleMerchantPayment> getMerchantPaymentsReport(MerchantId merchantId) {
        Report<MerchantPayment> report = reportService.generateReport(merchantId);
        return new Report<SimpleMerchantPayment>(
            report.payments().stream().map(MerchantPayment::toSimple).toList(),
            report.totalAmount(),
            report.numberOfPayments()
        );
    }
}
