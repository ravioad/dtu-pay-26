package dtu.domain.service;

import java.util.List;
import java.util.Optional;

import org.jmolecules.ddd.annotation.Service;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.Payment;
import dtu.domain.aggregate.PaymentId;
import dtu.domain.repositories.PaymentReadRepository;
import dtu.domain.repositories.CustomerRepository;
import dtu.domain.repositories.MerchantRepository;
import dtu.domain.repositories.PaymentReadModel;
import dtu.domain.repositories.PaymentRepository;

@Service
public class PaymentService {
    private PaymentRepository repository;
    private PaymentReadRepository readRepository;
    private CustomerRepository customerRepository;
    private MerchantRepository merchantRepository;

    public PaymentService(PaymentRepository repository, PaymentReadRepository readRepository, CustomerRepository customerRepository, MerchantRepository merchantRepository) {
        this.readRepository = readRepository;
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.merchantRepository = merchantRepository;
    }

    /* Command Operations */

    public void registerBankAccount(CustomerId customerId, String newBankAccountId) {
        customerRepository.registerBankAccount(customerId, newBankAccountId);
    }

    public void registerBankAccount(MerchantId merchantId, String newBankAccountId) {
        merchantRepository.registerBankAccount(merchantId, newBankAccountId);
    }

    public void unregisterBankAccount(CustomerId customerId) {
        customerRepository.unregisterBankAccount(customerId);
    }

    public void unregisterBankAccount(MerchantId merchantId) {
        merchantRepository.unregisterBankAccount(merchantId);
    }

    public PaymentId recordPayment(CustomerId customerId, MerchantId merchantId, Integer amount, String customerBankAccountId, String merchantBankAccountId) {
        Payment payment = Payment.create(customerId, merchantId, amount, customerBankAccountId, merchantBankAccountId);
        repository.save(payment);
        return payment.getPaymentId();
    }

    /* Query Operations */

    public List<PaymentReadModel> getAllPayments() {
        return readRepository.getAllPayments();
    }

    public Optional<String> getBankAccountId(CustomerId customerId) {
        return customerRepository.getBankAccount(customerId);
    }

    public Optional<String> getBankAccountId(MerchantId merchantId) {
        return merchantRepository.getBankAccount(merchantId);
    }
}
