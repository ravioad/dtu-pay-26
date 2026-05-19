package dtu.adapter.rest;

import dtu.ManagerFacade;
import dtu.ManagerFacadeFactory;
import dtu.dtos.Report;
import dtu.dtos.SimpleManagerPayment;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/reports")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ManagerResource {
    ManagerFacade managerFacade = new ManagerFacadeFactory().getFacade();

    @GET
    @Path("/")
    public Response getPaymentsReport() {
        Report<SimpleManagerPayment> report = managerFacade.getManagerPaymentsReport();
        return Response.ok(report).build();
    }
}
