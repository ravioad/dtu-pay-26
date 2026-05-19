package dtu.steps;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dtu.dtos.SimpleCustomerPayment;
import dtu.dtos.SimpleManagerPayment;
import dtu.dtos.SimpleMerchantPayment;
import dtu.dtos.Report;
import dtu.customer.Customer;
import dtu.customer.CustomerService;
import dtu.exceptions.CustomerException;
import dtu.exceptions.MerchantException;
import dtu.exceptions.PaymentException;
import dtu.exceptions.TokenException;
import dtu.merchant.Merchant;
import dtu.merchant.MerchantService;
import dtu.report.ReportService;
import dtu.ws.fastmoney.BankService;
import dtu.ws.fastmoney.BankServiceException_Exception;
import dtu.ws.fastmoney.BankService_Service;
import dtu.ws.fastmoney.User;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class DTUPaySteps {

    /**
     * DTU FastMoney bank user id for E2E tests. Replace with your course-assigned
     * value locally.
     */
    private static final String FASTMONEY_USER = "YOUR_FASTMONEY_BANK_USER";

    BankService bank = new BankService_Service().getBankServicePort();
    CustomerService customerService = new CustomerService();
    MerchantService merchantService = new MerchantService();
    ReportService paymentService = new ReportService();

    private Customer customer;
    private Merchant merchant;
    private String customerId, merchantId;
    private boolean successful = false;
    private List<String> tokens = new ArrayList<>();
    private Report<SimpleManagerPayment> managerReport;
    private Report<SimpleCustomerPayment> customerReport;
    private Report<SimpleMerchantPayment> merchantReport;
    private Exception exception;

    List<String> bankAccountIds = new ArrayList<>();

    @After
    public void tearDownCustomer() throws CustomerException {
        if (customer != null) {
            customerService.unregister(customerId);
        }
    }

    @After
    public void tearDownMerchant() throws MerchantException {
        if (merchant != null) {
            merchantService.unregister(merchantId);
        }
    }

    @After
    public void tearDownBankAccounts() throws BankServiceException_Exception {
        for (String bankAccountId : bankAccountIds) {
            bank.retireAccount(FASTMONEY_USER, bankAccountId);
        }
    }

    @Given("a customer with a first name {string}, last name {string}, and CPR-number {string}")
    public void aCustomerWithNameLastNameAndCPR(String firstName, String lastName, String cprNumber) {
        customer = new Customer(firstName, lastName, cprNumber);
    }

    @Given("the customer is registered with the bank with an initial balance of {int} kr.")
    public void theCustomerIsRegisteredWithTheBankWithAnInitialBalanceOfKr(Integer initialBalance) throws BankServiceException_Exception {
        User bankUser = new User();
        bankUser.setFirstName(customer.getFirstName());
        bankUser.setLastName(customer.getLastName());
        bankUser.setCprNumber(customer.getCprNumber());

        String bankAccountId = bank.createAccountWithBalance(FASTMONEY_USER, bankUser, new BigDecimal(initialBalance));
        bankAccountIds.add(bankAccountId);
        customer.setBankAccountId(bankAccountId);
    }

    @Given("the customer is registered with DTU Pay")
    public void theCustomerIsRegisteredWithSimpleDTUPayUsingTheirBankAccount() {
        try {
            customerId = customerService.register(customer);
        } catch (Exception e) {
            exception = e;
        }
    }

    @Given("the customer has obtained {int} tokens from DTU Pay")
    public void theCustomerHasObtainedTokenFromDTUPay(Integer count) {
        obtainTokens(customerId, count);
    }

    @Given("a merchant with a first name {string}, last name {string}, and CPR-number {string}")
    public void aMerchantWithNameLastNameAndCPR(String firstName, String lastName, String cprNumber) {
        merchant = new Merchant(firstName, lastName, cprNumber);
    }

    @Given("the merchant is registered with the bank with an initial balance of {int} kr.")
    public void theMerchantIsRegisteredWithTheBankWithAnInitialBalanceOfKr(Integer initialBalance) throws BankServiceException_Exception {
        User bankUser = new User();
        bankUser.setFirstName(merchant.getFirstName());
        bankUser.setLastName(merchant.getLastName());
        bankUser.setCprNumber(merchant.getCprNumber());

        String bankAccountId = bank.createAccountWithBalance(FASTMONEY_USER, bankUser, new BigDecimal(initialBalance));
        bankAccountIds.add(bankAccountId);
        merchant.setBankAccountId(bankAccountId);
    }

    @Given("the merchant is registered with DTU Pay")
    public void theMerchantIsRegisteredWithSimpleDTUPayUsingTheirBankAccount() {
        try {
            merchantId = merchantService.register(merchant);
        } catch (Exception e) {
            exception = e;
        }
    }

    @When("the merchant tries to register again with DTU Pay")
    public void theMerchantTriesToRegisterAgainWithDTUPay() {
        try {
            merchantId = merchantService.register(merchant);
        } catch (Exception e) {
            exception = e;
        }
    }

    @Then("merchant registration fails")
    public void merchantRegistrationFails() {
        assertNotNull(exception);
        assertInstanceOf(MerchantException.class, exception);
    }

    @When("the customer tries to register again with DTU Pay")
    public void theCustomerTriesToRegisterAgainWithDTUPay() {
        try {
            customerId = customerService.register(customer);
        } catch (Exception e) {
            exception = e;
        }
    }

    @Then("customer registration fails")
    public void customerRegistrationFails() {
        assertNotNull(exception);
        assertInstanceOf(CustomerException.class, exception);
    }

    @Given("a merchant with merchant Id {string}")
    public void aMerchantWithMerchantId(String id) {
        merchantId = id;
    }

    @When("the merchant tries to unregister")
    public void theMerchantTriesToUnregister() {
        try {
            merchantService.unregister(merchantId);
        } catch (Exception e) {
            exception = e;
        }
    }

    @Given("a customer with customer Id {string}")
    public void aCustomerWithCustomerId(String id) {
        customerId = id;
    }

    @When("the customer tries to unregister")
    public void theCustomerTriesToUnregister() {
        try {
            customerService.unregister(customerId);
        }catch(Exception e){
            exception = e;
        }
    }

    @When("the merchant initiates a payment of {int} kr. by the customer")
    public void theMerchantInitiatesAPaymentForKrByTheCustomer(Integer amount) {
        String token = tokens.get(0);
        pay(merchantId, token, amount);
    }

    @Then("the payment is successful")
    public void thePaymentIsSuccessful() {
        assertTrue(successful);
    }

    @Then("the balance of the customer at the bank is {int} kr.")
    public void theBalanceOfTheCustomerAtTheBankIsKr(Integer expectedBalance) throws BankServiceException_Exception {
        BigDecimal actualBalance = bank.getAccount(customer.getBankAccountId()).getBalance();
        assertEquals(new BigDecimal(expectedBalance), actualBalance);
    }

    @Then("the balance of the merchant at the bank is {int} kr.")
    public void theBalanceOfTheMerchantAtTheBankIsKr(Integer expectedBalance) throws BankServiceException_Exception {
        BigDecimal actualBalance = bank.getAccount(merchant.getBankAccountId()).getBalance();
        assertEquals(new BigDecimal(expectedBalance), actualBalance);
    }

    @Given("a successful payment of {int} kr. from the customer to the merchant")
    public void aSuccessfulPaymentOfKrFromTheCustomerToTheMerchant(Integer amount) {
        String token = tokens.get(0);
        pay(merchantId, token, amount);
    }

    @When("the manager asks for a report of payments")
    public void theManagerAsksForAListOfPayments() throws InterruptedException {
        managerReport = paymentService.getPaymentReport();
    }

    @Then("the manager's report contains a payments where customer paid {int} kr. to merchant")
    public void theListContainsAPaymentsWhereCustomerPaidKrToMerchant(Integer amount) {
        boolean found = managerReport.payments().stream().anyMatch(payment ->
            payment.customerId().equals(customerId) &&
            payment.merchantId().equals(merchantId) &&
            payment.amount().equals(amount)
        );

        assertTrue(found);
    }

    @Then("the manager can see a total of money transfered in his report")
    public void theManagerCanSeeATotalOfMoneyTransferedInHisReport() {
        assertNotNull(managerReport.totalAmount());
    }

    @Then("the manager can see customer's id, merchant's id, and amount used in his report")
    public void theManagerCanSeeAllPaymentsInHisReport() {
        for (SimpleManagerPayment payment : managerReport.payments()) {
            assertNotNull(payment.customerId());
            assertNotNull(payment.merchantId());
            assertNotNull(payment.amount());
        }
    }

    @When("the customer asks for a report of payments")
    public void theCustomerAsksForAReportOfPayments() {
        customerReport = customerService.getPaymentReport(customerId);
    }

    @Then("the customer's report contains a payments where customer paid {int} kr. to merchant")
    public void theCustomerSReportContainsAPaymentsWhereCustomerPaidKrToMerchant(Integer amount) {
        String customerTokenId = tokens.get(0);
        boolean found = customerReport.payments().stream().anyMatch(payment ->
            payment.merchantId().equals(merchantId) &&
            payment.customerTokenId().equals(customerTokenId) &&
            payment.amount().equals(amount)
        );

        assertTrue(found);
    }

    @Then("the customer can only see merchant's id, amount and token used in his report")
    public void theCustomerCanOnlySeeMerchantSIdAmountAndTokenUsedInHisReport() {
        for (SimpleCustomerPayment payment : customerReport.payments()) {
            assertNotNull(payment.merchantId());
            assertNotNull(payment.amount());
            assertNotNull(payment.customerTokenId());
        }
    }

    @When("the merchant asks for a report of payments")
    public void theMerchantAsksForAReportOfPayments() {
        merchantReport = merchantService.getPaymentReport(merchantId);
    }

    @Then("the merchants's report contains a payments where customer paid {int} kr. to merchant")
    public void theMerchantsSReportContainsAPaymentsWhereCustomerPaidKrToMerchant(Integer amount) {
        String customerTokenId = tokens.get(0);
        boolean found = merchantReport.payments().stream().anyMatch(payment ->
            payment.customerTokenId().equals(customerTokenId) &&
            payment.amount().equals(amount)
        );

        assertTrue(found);
    }

    @Then("the merchant can only see amount and token used in his report")
    public void theMerchantCanOnlySeeAmountAndTokenUsedInHisReport() {
        for (SimpleMerchantPayment payment : merchantReport.payments()) {
            assertNotNull(payment.amount());
            assertNotNull(payment.customerTokenId());
        }
    }

    @When("the merchant initiates a payment of {int} kr. using merchant id {string}")
    public void theMerchantInitiatesAPaymentForKrUsingMerchantId(Integer amount, String specifiedMerchantId) {
        String token = tokens.get(0);
        pay(specifiedMerchantId, token, amount);
    }

    @Then("the payment is not successful")
    public void thePaymentIsNotSuccessful() {
        assertNotNull(exception);
        assertInstanceOf(PaymentException.class, exception);
    }

    @Then("an error message is returned saying {string}")
    public void anErrorMessageIsReturnedSaying(String exepctedMessage) {
        assertNotNull(exception);
        assertEquals(exepctedMessage, exception.getMessage());
    }

    @When("the customer obtains {int} tokens from DTU Pay")
    public void theCustomerObtainsTokensFromDTUPay(Integer count) {
        obtainTokens(customerId, count);
    }

    @Then("token acquisition fails")
    public void tokenAcquisitionFails() {
        assertNotNull(exception);
        assertInstanceOf(TokenException.class, exception);
    }

    @When("the merchant initiates a payment of {int} kr. using invalid token {string}")
    public void theMerchantInitiatesAPaymentUsingInvalidToken(Integer amount, String token) {
        pay(merchantId, token, amount);
    }

    private void pay(String merchantId, String token, Integer amount) {
        try {
            successful = merchantService.pay(merchantId, token, amount);
        } catch (PaymentException e) {
            exception = e;
        }
    }

    private void obtainTokens(String customerId, Integer count) {
        try {
            List<String> newTokens = customerService.getTokens(customerId, count);
            tokens.addAll(newTokens);
        } catch (TokenException e) {
            exception = e;
        }
    }
}