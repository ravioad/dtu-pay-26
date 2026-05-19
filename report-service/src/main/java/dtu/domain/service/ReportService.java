package dtu.domain.service;

import java.util.List;

import org.jmolecules.ddd.annotation.Service;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.TokenId;
import dtu.domain.dtos.CustomerPayment;
import dtu.domain.dtos.ManagerPayment;
import dtu.domain.dtos.MerchantPayment;
import dtu.domain.dtos.Report;
import dtu.domain.repositories.PaymentRepository;

@Service
public class ReportService {
    private PaymentRepository paymentRepository;

    public ReportService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    /* Command Operations */

    public void addPayment(CustomerId customerId, MerchantId merchantId, TokenId customerTokenId, Integer amount) {
        paymentRepository.addPayment(customerId, merchantId, customerTokenId, amount);
    }

    /* Query Operations */

    public Report<CustomerPayment> getCustomerReport(CustomerId customerId) {
        List<CustomerPayment> payments = paymentRepository.getPaymentsFor(customerId)
            .stream()
            .map(payment -> new CustomerPayment(
                payment.merchantId(),
                payment.customerTokenId(),
                payment.amount()
            ))
            .toList();

        Integer totalAmount = payments.stream()
            .mapToInt(CustomerPayment::amount)
            .sum();

        return new Report<>(payments, totalAmount, payments.size());
    }

    public Report<MerchantPayment> getMerchantReport(MerchantId merchantId) {
        List<MerchantPayment> payments = paymentRepository.getPaymentsFor(merchantId)
            .stream()
            .map(payment -> new MerchantPayment(
                payment.customerTokenId(),
                payment.amount()
            ))
            .toList();

        Integer totalAmount = payments.stream()
            .mapToInt(MerchantPayment::amount)
            .sum();

        return new Report<>(payments, totalAmount, payments.size());
    }
    
    public Report<ManagerPayment> getManagerReport() {
        List<ManagerPayment> payments = paymentRepository.getAllPayments()
            .stream()
            .map(payment -> new ManagerPayment(
                payment.customerId(),
                payment.merchantId(),
                payment.amount()
            ))
            .toList();

        Integer totalAmount = payments.stream()
            .mapToInt(ManagerPayment::amount)
            .sum();

        return new Report<>(payments, totalAmount, payments.size());
    }
}
