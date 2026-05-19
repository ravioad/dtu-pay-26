package dtu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.TokenId;
import dtu.domain.repositories.PaymentRepository;
import dtu.domain.service.ReportService;
import dtu.infrastructure.repositories.InMemoryPaymentRepository;

public class ReportServiceTest {
    private ReportService reportService;

    private CustomerId bobCustomerId = CustomerId.fromString("9ce699e1-3cce-4b3c-bc62-12ec8fdd49fd");
    private TokenId bobCustomerTokenId = TokenId.fromString("fbe100c9-a5e2-4419-bb9d-358c3794ae31");
    private MerchantId aliceMerchantId = MerchantId.fromString("5c5426ba-8339-47f0-bc0e-3a506b4c926f");
    private CustomerId charlieCustomerId = CustomerId.fromString("92d5b6e1-cf83-4578-9c3f-aa1cf75df8f3");
    private TokenId charlieCustomerTokenId = TokenId.fromString("855a0c44-6ef4-41ce-97a4-cf863fde25a9");
    private MerchantId daveMerchantId = MerchantId.fromString("7e325cdd-f621-491e-b49f-25e963b54c62");
    private Integer bobToAlice = 100;
    private Integer charlieToDave = 200;

    @BeforeEach
    public void setup() {
        PaymentRepository paymentRepository = new InMemoryPaymentRepository();
        paymentRepository.addPayment(
            bobCustomerId,
            aliceMerchantId,
            bobCustomerTokenId,
            bobToAlice
        );
        paymentRepository.addPayment(
            charlieCustomerId,
            daveMerchantId,
            charlieCustomerTokenId,
            charlieToDave
        );
        this.reportService = new ReportService(paymentRepository);
    }

    @Test
    public void testCustomerReport() {
        var report = reportService.getCustomerReport(bobCustomerId);
        assertEquals(1, report.numberOfPayments());
        assertEquals(bobToAlice, report.totalAmount());

        var payment = report.payments().get(0);
        assertEquals(aliceMerchantId, payment.merchantId());
        assertEquals(bobCustomerTokenId, payment.customerTokenId());
        assertEquals(bobToAlice, payment.amount());
    }

    @Test
    public void testMerchantReport() {
        var report = reportService.getMerchantReport(daveMerchantId);
        assertEquals(1, report.numberOfPayments());
        assertEquals(charlieToDave, report.totalAmount());

        var payment = report.payments().get(0);
        assertEquals(charlieCustomerTokenId, payment.customerTokenId());
        assertEquals(charlieToDave, payment.amount());
    }

    @Test
    public void testManagerReport() {
        var report = reportService.getManagerReport();
        assertEquals(2, report.numberOfPayments());
        assertEquals(bobToAlice + charlieToDave, report.totalAmount());

        var bobToAlicePayment = report.payments().stream()
            .filter(p -> p.customerId().equals(bobCustomerId))
            .findFirst();

        assertTrue(bobToAlicePayment.isPresent());
        assertEquals(aliceMerchantId, bobToAlicePayment.get().merchantId());
        assertEquals(bobToAlice, bobToAlicePayment.get().amount());

        var charlieToDavePayment = report.payments().stream()
            .filter(p -> p.customerId().equals(charlieCustomerId))
            .findFirst();

        assertTrue(charlieToDavePayment.isPresent());
        assertEquals(daveMerchantId, charlieToDavePayment.get().merchantId());
        assertEquals(charlieToDave, charlieToDavePayment.get().amount());    
    }
}
