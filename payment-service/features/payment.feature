Feature: Payment processing

    
    Scenario: Customer registration completed - bank account registration
        When a CustomerRegistrationCompleted event is received
        Then the customer bank account is registered in payment service

    Scenario: Merchant registration completed - bank account registration
        When a MerchantRegistrationCompleted event is received
        Then the merchant bank account is registered in payment service

    Scenario: Customer unregistration completed - bank account unregistration
        When a CustomerUnregistrationCompleted event is received
        Then the customer bank account is unregistered from payment service

    Scenario: Merchant unregistration completed - bank account unregistration
        When a MerchantUnregistrationCompleted event is received
        Then the merchant bank account is unregistered from payment service


    Scenario: Successful payment flow
        Given a customer with bank account is registered
        And a merchant with bank account is registered
        When a PaymentRequested event is received with amount 100
        Then a TokenVerificationRequested event is published with the customer token
        When the TokenVerificationPassed event is received with the customer id
        Then the bank transfer is executed
        And the payment is recorded
        And the PaymentCompleted event is published


    Scenario: Payment flow fails when token verification fails
        Given a customer with bank account is registered
        And a merchant with bank account is registered
        When a PaymentRequested event is received with amount 100
        Then a TokenVerificationRequested event is published with the customer token
        When the TokenVerificationFailed event is received with error "Token is invalid or expired"
        Then the PaymentFailed event is published with error "Token is invalid or expired"

    Scenario: Payment flow fails immediately with invalid amount
        When a PaymentRequested event is received with amount 0
        Then the PaymentFailed event is published with error "Amount must be positive"
        And no TokenVerificationRequested event is published

    Scenario: Payment flow fails immediately with negative amount
        When a PaymentRequested event is received with amount -50
        Then the PaymentFailed event is published with error "Amount must be positive"
        And no TokenVerificationRequested event is published

    Scenario: Payment flow fails when customer bank account not found
        Given a merchant with bank account is registered
        When a PaymentRequested event is received with amount 100
        Then a TokenVerificationRequested event is published with the customer token
        When the TokenVerificationPassed event is received with unknown customer id "5b3ce59a-4347-4d01-b3e4-f1a2e6440e87"
        Then the PaymentFailed event is published with error "customer with id \"5b3ce59a-4347-4d01-b3e4-f1a2e6440e87\" is unknown"

    Scenario: Payment flow fails when merchant bank account not found
        Given a merchant with unknown id "5b3ce59a-4347-4d01-b3e4-f1a2e6440e87"
        And a customer with bank account is registered
        When a PaymentRequested event is received with amount 100
        Then a TokenVerificationRequested event is published with the customer token
        When the TokenVerificationPassed event is received with the customer id
        Then the PaymentFailed event is published with error "merchant with id \"5b3ce59a-4347-4d01-b3e4-f1a2e6440e87\" is unknown"

    Scenario: Payment flow fails when bank transfer fails
        Given a customer with bank account is registered
        And a merchant with bank account is registered
        And bank transfer will fail with error "Insufficient funds"
        When a PaymentRequested event is received with amount 100
        Then a TokenVerificationRequested event is published with the customer token
        When the TokenVerificationPassed event is received with the customer id
        Then the PaymentFailed event is published with error "Insufficient funds"


    Scenario: Token verification received without prior payment request
        When the TokenVerificationPassed event is received without payment process
        Then the PaymentFailed event is published with error "No payment process found for correlation ID"
