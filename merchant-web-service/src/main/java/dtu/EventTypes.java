package dtu;

public final class EventTypes {
    public static final String MERCHANT_REGISTRATION_REQUESTED = "MerchantRegistrationRequested";
    public static final String MERCHANT_REGISTRATION_COMPLETED = "MerchantRegistrationCompleted";
    public static final String MERCHANT_REGISTRATION_FAILED = "MerchantRegistrationFailed";

    public static final String MERCHANT_UNREGISTRATION_REQUESTED = "MerchantUnregistrationRequested";
    public static final String MERCHANT_UNREGISTRATION_COMPLETED = "MerchantUnregistrationCompleted";
    public static final String MERCHANT_UNREGISTRATION_FAILED = "MerchantUnregistrationFailed";

    public static final String PAYMENT_REQUESTED = "PaymentRequested";
    public static final String PAYMENT_COMPLETED = "PaymentCompleted";
    public static final String PAYMENT_FAILED = "PaymentFailed";

    public static final String MERCHANT_REPORT_REQUESTED = "MerchantReportRequested";
    public static final String MERCHANT_REPORT_GENERATED = "MerchantReportGenerated";

    private EventTypes() {}
}
