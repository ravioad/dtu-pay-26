package dtu.application;

public final class EventTypes {    
    public static final String TOKEN_ISSUANCE_REQUESTED = "TokenIssuanceRequested";
    public static final String TOKEN_ISSUANCE_GRANTED = "TokenIssuanceGranted";
    public static final String TOKEN_ISSUANCE_DENIED = "TokenIssuanceDenied";

    public static final String TOKEN_VERIFICATION_REQUESTED = "TokenVerificationRequested";
    public static final String TOKEN_VERIFICATION_PASSED = "TokenVerificationPassed";
    public static final String TOKEN_VERIFICATION_FAILED = "TokenVerificationFailed";

    private EventTypes() {}
}
