package dtu.application;

public final class EventTypes {
    public static final String PAYMENT_COMPLETED = "PaymentCompleted";
    
    public static final String CUSTOMER_REPORT_REQUESTED = "CustomerReportRequested";
    public static final String CUSTOMER_REPORT_GENERATED = "CustomerReportGenerated";
    // public static final String CUSTOMER_REPORT_FAILED = "CustomerReportFailed";
    
    public static final String MERCHANT_REPORT_REQUESTED = "MerchantReportRequested";
    public static final String MERCHANT_REPORT_GENERATED = "MerchantReportGenerated";
    // public static final String MERCHANT_REPORT_FAILED = "MerchantReportFailed";
    
    public static final String MANAGER_REPORT_REQUESTED = "ManagerReportRequested";
    public static final String MANAGER_REPORT_GENERATED = "ManagerReportGenerated";
    // public static final String MANAGER_REPORT_FAILED = "ManagerReportFailed";

    private EventTypes() {
    }
}
