Feature: Reports

    Scenario: Customer report generation
        When a "CustomerReportRequested" event for a customer report is received
        Then the "CustomerReportGenerated" event is sent with the same correlation id

    Scenario: Merchant report generation
        When a "MerchantReportRequested" event for a merchant report is received
        Then the "MerchantReportGenerated" event is sent with the same correlation id

    Scenario: Manager report generation
        When a "ManagerReportRequested" event for a manager report is received
        Then the "ManagerReportGenerated" event is sent with the same correlation id
