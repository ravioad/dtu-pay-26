Feature: Merchant accounts

    Scenario: Merchant registration
        When a "MerchantRegistrationRequested" event for merchant registration is received
        Then the "MerchantRegistrationCompleted" event for merchant is sent with the same correlation id

    Scenario: Failed merchant registration
        When a "MerchantRegistrationRequested" event for merchant registration is received and merchant already exists
        Then the "MerchantRegistrationFailed" event for merchant is sent with the same correlation id
    
    Scenario: Merchant unregistration
        When a "MerchantUnregistrationRequested" event for merchant unregistration is received
        Then the "MerchantUnregistrationCompleted" event for merchant is sent with the same correlation id

    Scenario: Failed merchant unregistration
        When a "MerchantUnregistrationRequested" event for merchant unregistration is received and merchant does not exist
        Then the "MerchantUnregistrationFailed" event for merchant is sent with the same correlation id