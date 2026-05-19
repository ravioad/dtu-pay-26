package dtu.application;

public final class EventTypes {
    public static final String CUSTOMER_REGISTRATION_REQUESTED = "CustomerRegistrationRequested";
    public static final String CUSTOMER_REGISTRATION_COMPLETED = "CustomerRegistrationCompleted";
    public static final String CUSTOMER_REGISTRATION_FAILED = "CustomerRegistrationFailed";
    
    public static final String MERCHANT_REGISTRATION_REQUESTED = "MerchantRegistrationRequested";
    public static final String MERCHANT_REGISTRATION_COMPLETED = "MerchantRegistrationCompleted";
    public static final String MERCHANT_REGISTRATION_FAILED = "MerchantRegistrationFailed";

    public static final String CUSTOMER_UNREGISTRATION_REQUESTED = "CustomerUnregistrationRequested";
    public static final String CUSTOMER_UNREGISTRATION_COMPLETED = "CustomerUnregistrationCompleted";
    public static final String CUSTOMER_UNREGISTRATION_FAILED = "CustomerUnregistrationFailed";

    public static final String MERCHANT_UNREGISTRATION_REQUESTED = "MerchantUnregistrationRequested";
    public static final String MERCHANT_UNREGISTRATION_COMPLETED = "MerchantUnregistrationCompleted";
    public static final String MERCHANT_UNREGISTRATION_FAILED = "MerchantUnregistrationFailed";

    private EventTypes() {}
}
