package dtu.customer;

import java.util.List;

import dtu.dtos.Report;
import dtu.dtos.SimpleCustomerPayment;
import dtu.exceptions.CustomerException;
import dtu.exceptions.TokenException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

public class CustomerService {
    static final String CUSTOMERS = "customers";

    Client c = ClientBuilder.newClient();
    WebTarget r = c.target("http://localhost:8080/").path(CUSTOMERS);

    public String register(Customer customer) throws CustomerException {
        Response response = r.request()
            .post(Entity.entity(customer, MediaType.APPLICATION_JSON));

        if (response.getStatus() == Response.Status.CREATED.getStatusCode()) {
            return response.readEntity(String.class);
        } else {
            String errorMessage = response.readEntity(String.class);
            throw new CustomerException(errorMessage);
        }
    }

    public void unregister(String customerId) throws CustomerException {
        Response response = r.path(customerId).request().delete();
        if (response.getStatus() != Response.Status.NO_CONTENT.getStatusCode()) {
            String errorMessage = response.readEntity(String.class);
            throw new CustomerException(errorMessage);
        }
    }

    public List<String> getTokens(String customerId, Integer count) throws TokenException {
        Response response = r.path(customerId).path("tokens")
            .request()
            .post(Entity.entity(count, MediaType.APPLICATION_JSON));

        if (response.getStatus() == Response.Status.CREATED.getStatusCode()) {
            return response.readEntity(new GenericType<List<String>>() {});
        } else {
            String errorMessage = response.readEntity(String.class);
            throw new TokenException(errorMessage);
        }
    }

    public Report<SimpleCustomerPayment> getPaymentReport(String customerId) {
        return r.path(customerId).path("reports")
            .request(MediaType.APPLICATION_JSON)
            .get(new GenericType<Report<SimpleCustomerPayment>>() {});
    }
}
