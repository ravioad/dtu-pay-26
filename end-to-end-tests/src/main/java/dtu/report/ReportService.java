package dtu.report;

import dtu.dtos.SimpleManagerPayment;
import dtu.dtos.Report;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;

public class ReportService {
    static final String REPORTS = "reports";

    Client c = ClientBuilder.newClient();
    WebTarget r = c.target("http://localhost:8082/").path(REPORTS);

    public Report<SimpleManagerPayment> getPaymentReport() {
        return r.request(MediaType.APPLICATION_JSON)
            .get(new GenericType<Report<SimpleManagerPayment>>() {});
    }
}
