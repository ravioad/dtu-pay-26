Feature: Payment
    # Mob programming used extensively

    Scenario: Successful Payment
        Given a customer with a first name "Michael \"Don\"", last name "Corleone", and CPR-number "000000-0001"
        And the customer is registered with the bank with an initial balance of 1000 kr.
        And the customer is registered with DTU Pay
        And the customer has obtained 1 tokens from DTU Pay
        And a merchant with a first name "Antonio \"Scarface\" Raimundo", last name "Montana", and CPR-number "000000-0002"
        And the merchant is registered with the bank with an initial balance of 1000 kr.
        And the merchant is registered with DTU Pay
        When the merchant initiates a payment of 100 kr. by the customer
        Then the payment is successful
        And the balance of the customer at the bank is 900 kr.
        And the balance of the merchant at the bank is 1100 kr.

    Scenario: Insufficient funds
        Given a customer with a first name "Michael \"Don\"", last name "Corleone", and CPR-number "000000-0001"
        And the customer is registered with the bank with an initial balance of 100 kr.
        And the customer is registered with DTU Pay
        And the customer has obtained 1 tokens from DTU Pay
        And a merchant with a first name "Antonio \"Scarface\" Raimundo", last name "Montana", and CPR-number "000000-0002"
        And the merchant is registered with the bank with an initial balance of 100 kr.
        And the merchant is registered with DTU Pay
        When the merchant initiates a payment of 200 kr. by the customer
        Then the payment is not successful
        And an error message is returned saying "Debtor balance will be negative"

    Scenario: Cannot make a zero payment
        Given a customer with a first name "Michael \"Don\"", last name "Corleone", and CPR-number "000000-0001"
        And the customer is registered with the bank with an initial balance of 1000 kr.
        And the customer is registered with DTU Pay
        And the customer has obtained 1 tokens from DTU Pay
        And a merchant with a first name "Antonio \"Scarface\" Raimundo", last name "Montana", and CPR-number "000000-0002"
        And the merchant is registered with the bank with an initial balance of 1000 kr.
        And the merchant is registered with DTU Pay
        When the merchant initiates a payment of 0 kr. by the customer
        Then the payment is not successful
        And an error message is returned saying "Amount must be positive"

    Scenario: Cannot make a negative payment
        Given a customer with a first name "Michael \"Don\"", last name "Corleone", and CPR-number "000000-0001"
        And the customer is registered with the bank with an initial balance of 1000 kr.
        And the customer is registered with DTU Pay
        And the customer has obtained 1 tokens from DTU Pay
        And a merchant with a first name "Antonio \"Scarface\" Raimundo", last name "Montana", and CPR-number "000000-0002"
        And the merchant is registered with the bank with an initial balance of 1000 kr.
        And the merchant is registered with DTU Pay
        When the merchant initiates a payment of -100 kr. by the customer
        Then the payment is not successful
        And an error message is returned saying "Amount must be positive"

    Scenario: Manager can get list of payments
        Given a customer with a first name "Michael \"Don\"", last name "Corleone", and CPR-number "000000-0001"
        And the customer is registered with the bank with an initial balance of 1000 kr.
        And the customer is registered with DTU Pay
        And the customer has obtained 1 tokens from DTU Pay
        And a merchant with a first name "Antonio \"Scarface\" Raimundo", last name "Montana", and CPR-number "000000-0002"
        And the merchant is registered with the bank with an initial balance of 1000 kr.
        And the merchant is registered with DTU Pay
        And a successful payment of 100 kr. from the customer to the merchant
        When the manager asks for a report of payments
        Then the manager's report contains a payments where customer paid 100 kr. to merchant
        And the manager can see a total of money transfered in his report
        And the manager can see customer's id, merchant's id, and amount used in his report

    Scenario: Customer can get list of payments
        Given a customer with a first name "Michael \"Don\"", last name "Corleone", and CPR-number "000000-0001"
        And the customer is registered with the bank with an initial balance of 1000 kr.
        And the customer is registered with DTU Pay
        And the customer has obtained 1 tokens from DTU Pay
        And a merchant with a first name "Antonio \"Scarface\" Raimundo", last name "Montana", and CPR-number "000000-0002"
        And the merchant is registered with the bank with an initial balance of 1000 kr.
        And the merchant is registered with DTU Pay
        And a successful payment of 100 kr. from the customer to the merchant
        When the customer asks for a report of payments
        Then the customer's report contains a payments where customer paid 100 kr. to merchant
        And the customer can only see merchant's id, amount and token used in his report

    Scenario: Merchant can get list of payments
        Given a customer with a first name "Michael \"Don\"", last name "Corleone", and CPR-number "000000-0001"
        And the customer is registered with the bank with an initial balance of 1000 kr.
        And the customer is registered with DTU Pay
        And the customer has obtained 1 tokens from DTU Pay
        And a merchant with a first name "Antonio \"Scarface\" Raimundo", last name "Montana", and CPR-number "000000-0002"
        And the merchant is registered with the bank with an initial balance of 1000 kr.
        And the merchant is registered with DTU Pay
        And a successful payment of 100 kr. from the customer to the merchant
        When the merchant asks for a report of payments
        Then the merchants's report contains a payments where customer paid 100 kr. to merchant
        And the merchant can only see amount and token used in his report

    Scenario: Merchant is not known
        Given a customer with a first name "Michael \"Don\"", last name "Corleone", and CPR-number "000000-0001"
        And the customer is registered with the bank with an initial balance of 1000 kr.
        And the customer is registered with DTU Pay
        And the customer has obtained 1 tokens from DTU Pay
        When the merchant initiates a payment of 100 kr. using merchant id "00000000-0000-0000-0000-000000000000"
        Then the payment is not successful
        And an error message is returned saying "merchant with id \"00000000-0000-0000-0000-000000000000\" is unknown"

    Scenario: Customer cannot obtain too many tokens
        Given a customer with a first name "Michael \"Don\"", last name "Corleone", and CPR-number "000000-0001"
        And the customer is registered with the bank with an initial balance of 1000 kr.
        And the customer is registered with DTU Pay
        And the customer has obtained 2 tokens from DTU Pay
        When the customer obtains 1 tokens from DTU Pay
        Then token acquisition fails
        And an error message is returned saying "Cannot issue new tokens: More than one unused token exists"

    Scenario: Token cannot be reused for multiple payments
        Given a customer with a first name "Michael \"Don\"", last name "Corleone", and CPR-number "000000-0001"
        And the customer is registered with the bank with an initial balance of 1000 kr.
        And the customer is registered with DTU Pay
        And the customer has obtained 1 tokens from DTU Pay
        And a merchant with a first name "Antonio \"Scarface\" Raimundo", last name "Montana", and CPR-number "000000-0002"
        And the merchant is registered with the bank with an initial balance of 1000 kr.
        And the merchant is registered with DTU Pay
        When the merchant initiates a payment of 100 kr. by the customer
        Then the payment is successful
        When the merchant initiates a payment of 50 kr. by the customer
        Then the payment is not successful
        And an error message is returned saying "Token already used"

    Scenario: Payment with non-existent token fails
        Given a customer with a first name "Michael \"Don\"", last name "Corleone", and CPR-number "000000-0001"
        And the customer is registered with the bank with an initial balance of 1000 kr.
        And the customer is registered with DTU Pay
        And the customer has obtained 1 tokens from DTU Pay
        And a merchant with a first name "Antonio \"Scarface\" Raimundo", last name "Montana", and CPR-number "000000-0002"
        And the merchant is registered with the bank with an initial balance of 1000 kr.
        And the merchant is registered with DTU Pay
        When the merchant initiates a payment of 100 kr. using invalid token "00000000-0000-0000-0000-000000000099"
        Then the payment is not successful
        And an error message is returned saying "Customer for token not found"

    Scenario: Customer cannot register twice
        Given a customer with a first name "Michael \"Don\"", last name "Corleone", and CPR-number "000000-0003"
        And the customer is registered with the bank with an initial balance of 1000 kr.
        And the customer is registered with DTU Pay
        When the customer tries to register again with DTU Pay
        Then customer registration fails
        And an error message is returned saying "Customer with CPR number \"000000-0003\" is already registered"

    Scenario: Non-existent customer cannot unregister
        Given a customer with customer Id "00000000-0000-0000-0000-000000000000"
        When the customer tries to unregister
        Then an error message is returned saying "Customer with ID \"00000000-0000-0000-0000-000000000000\" does not exist."

    Scenario: Merchant cannot register twice
        Given a merchant with a first name "Antonio \"Scarface\" Raimundo", last name "Montana", and CPR-number "000000-0002"
        And the merchant is registered with the bank with an initial balance of 1000 kr.
        And the merchant is registered with DTU Pay
        When the merchant tries to register again with DTU Pay
        Then merchant registration fails
        And an error message is returned saying "Merchant with CPR number \"000000-0002\" is already registered"

    Scenario: Non-existent merchant cannot unregister
        Given a merchant with merchant Id "00000000-0000-0000-0000-000000000000"
        When the merchant tries to unregister
        Then an error message is returned saying "Merchant with ID \"00000000-0000-0000-0000-000000000000\" does not exist."
