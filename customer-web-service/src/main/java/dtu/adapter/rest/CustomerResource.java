package dtu.adapter.rest;

import java.net.URI;
import java.util.List;

import dtu.CustomerFacade;
import dtu.CustomerFacadeFactory;
import dtu.dtos.Report;
import dtu.dtos.SimpleCustomerPayment;
import dtu.domain.aggregate.CustomerId;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/customers")
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerResource {
    CustomerFacade customerFacade = new CustomerFacadeFactory().getFacade();

    @Context
    UriInfo uriInfo;

    @POST
    public Response register(RegisterCustomerRequest request) {
        try {
            CustomerId id = customerFacade.register(
                request.firstName(), 
                request.lastName(), 
                request.cprNumber(),
                request.bankAccountId());
            URI location = uriInfo.getAbsolutePathBuilder().path(id.toString()).build();
            return Response.created(location).entity(id.toString()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response unregister(@PathParam("id") String id) {
        try {
            CustomerId customerId = CustomerId.fromString(id);
            customerFacade.unregister(customerId);
            return Response.noContent().build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @POST
    @Path("/{id}/tokens")
    public Response getTokens(@PathParam("id") String id, Integer count) {
        CustomerId customerId = CustomerId.fromString(id);
        try {
            List<String> tokens = customerFacade.getTokens(customerId, count);
            return Response.status(Response.Status.CREATED).entity(tokens).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @GET
    @Path("/{id}/reports")
    public Response getPaymentsReport(@PathParam("id") String id) {
        CustomerId customerId = CustomerId.fromString(id);
        Report<SimpleCustomerPayment> report = customerFacade.getCustomerPaymentsReport(customerId);
        return Response.ok(report).build();
    }

    public static record RegisterCustomerRequest(String firstName, String lastName, String cprNumber, String bankAccountId) {}
}
