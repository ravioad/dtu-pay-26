Feature: Tokens

    Scenario: Token issuance
        When a "TokenIssuanceRequested" event for token issuance is received
        Then the "TokenIssuanceGranted" event is sent with the same correlation id

    Scenario: Denied token issuance
        When a "TokenIssuanceRequested" event for token issuance is received and invalid
        Then the "TokenIssuanceDenied" event is sent with the same correlation id

    Scenario: Token verification
        When a "TokenVerificationRequested" event for token verification is received
        Then the "TokenVerificationPassed" event is sent with the same correlation id

    Scenario: Failed verification
        When a "TokenVerificationRequested" event for token verification is received and invalid
        Then the "TokenVerificationFailed" event is sent with the same correlation id

