package dtu.ws.fastmoney;

/**
 * FastMoney SOAP client settings for E2E tests.
 * Replace {@link #WSDL_URL} locally with your bank WSDL endpoint; do not commit a real DTU URL to a public repo.
 */
public final class FastMoneyConfig {

    public static final String WSDL_URL = "http://example.invalid/services/BankService?wsdl";

    private FastMoneyConfig() {
    }
}
