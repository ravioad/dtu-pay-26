package dtu.application;

public final class EventTypes {
    public static final String PAYMENT_REQUESTED = "PaymentRequested";
    public static final String PAYMENT_COMPLETED = "PaymentCompleted";
    public static final String PAYMENT_FAILED = "PaymentFailed";

    public static final String TOKEN_VERIFICATION_REQUESTED = "TokenVerificationRequested";
    public static final String TOKEN_VERIFICATION_PASSED = "TokenVerificationPassed";
    public static final String TOKEN_VERIFICATION_FAILED = "TokenVerificationFailed";
    
    public static final String CUSTOMER_REGISTRATION_COMPLETED = "CustomerRegistrationCompleted";    
    public static final String MERCHANT_REGISTRATION_COMPLETED = "MerchantRegistrationCompleted";
    public static final String CUSTOMER_UNREGISTRATION_COMPLETED = "CustomerUnregistrationCompleted";
    public static final String MERCHANT_UNREGISTRATION_COMPLETED = "MerchantUnregistrationCompleted";

    private EventTypes() {}
}
