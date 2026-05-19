Feature: Customer accounts

    Scenario: Customer registration
        When a "CustomerRegistrationRequested" event for customer registration is received
        Then the "CustomerRegistrationCompleted" event for customer is sent with the same correlation id

    Scenario: Failed customer registration
        When a "CustomerRegistrationRequested" event for customer registration is received and customer already exists
        Then the "CustomerRegistrationFailed" event for customer is sent with the same correlation id

    Scenario: Customer unregistration
        When a "CustomerUnregistrationRequested" event for customer unregistration is received
        Then the "CustomerUnregistrationCompleted" event for customer is sent with the same correlation id

    Scenario: Failed customer unregistration
        When a "CustomerUnregistrationRequested" event for customer unregistration is received and customer does not exist
        Then the "CustomerUnregistrationFailed" event for customer is sent with the same correlation id