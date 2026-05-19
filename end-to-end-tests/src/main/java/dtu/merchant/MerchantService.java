package dtu.merchant;

import dtu.dtos.SimpleMerchantPayment;
import dtu.dtos.Report;
import dtu.exceptions.MerchantException;
import dtu.exceptions.PaymentException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

public class MerchantService {
    static final String MERCHANTS = "merchants";

    Client c = ClientBuilder.newClient();
    WebTarget r = c.target("http://localhost:8081/").path(MERCHANTS);

    public String register(Merchant merchant) throws MerchantException {
        Response response = r.request()
                .post(Entity.entity(merchant, MediaType.APPLICATION_JSON));

        if (response.getStatus() == Response.Status.CREATED.getStatusCode()) {
            return response.readEntity(String.class);
        } else {
            String errorMessage = response.readEntity(String.class);
            throw new MerchantException(errorMessage);
        }
    }

    public void unregister(String merchantId) throws MerchantException {
        Response response = r.path(merchantId).request().delete();
        if (response.getStatus() != Response.Status.NO_CONTENT.getStatusCode()) {
            String errorMessage = response.readEntity(String.class);
            throw new MerchantException(errorMessage);
        }
    }

    public boolean pay(String merchantId, String token, Integer amount) throws PaymentException {
        PaymentRequest request = new PaymentRequest(token, amount);

        Response response = r.path(merchantId).path("payments")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(request, MediaType.APPLICATION_JSON));

        if (response.getStatus() == Response.Status.CREATED.getStatusCode()) {
            return true;
        } else {
            String errorMessage = response.readEntity(String.class);
            throw new PaymentException(errorMessage);
        }
    }

    public Report<SimpleMerchantPayment> getPaymentReport(String merchantId) {
        return r.path(merchantId).path("reports")
            .request(MediaType.APPLICATION_JSON)
            .get(new GenericType<Report<SimpleMerchantPayment>>() {});
    }

    public record PaymentRequest(String token, Integer amount) {
    }
}
