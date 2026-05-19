package dtu;

public final class EventTypes {
    public static final String CUSTOMER_REGISTRATION_REQUESTED = "CustomerRegistrationRequested";
    public static final String CUSTOMER_REGISTRATION_COMPLETED = "CustomerRegistrationCompleted";
    public static final String CUSTOMER_REGISTRATION_FAILED = "CustomerRegistrationFailed";

    public static final String CUSTOMER_UNREGISTRATION_REQUESTED = "CustomerUnregistrationRequested";
    public static final String CUSTOMER_UNREGISTRATION_COMPLETED = "CustomerUnregistrationCompleted";
    public static final String CUSTOMER_UNREGISTRATION_FAILED = "CustomerUnregistrationFailed";

    public static final String TOKEN_ISSUANCE_REQUESTED = "TokenIssuanceRequested";
    public static final String TOKEN_ISSUANCE_GRANTED = "TokenIssuanceGranted";
    public static final String TOKEN_ISSUANCE_DENIED = "TokenIssuanceDenied";

    public static final String CUSTOMER_REPORT_REQUESTED = "CustomerReportRequested";
    public static final String CUSTOMER_REPORT_GENERATED = "CustomerReportGenerated";

    private EventTypes() {}
}
