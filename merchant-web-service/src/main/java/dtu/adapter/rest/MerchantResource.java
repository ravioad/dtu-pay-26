package dtu.adapter.rest;

import java.net.URI;

import dtu.MerchantFacade;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.TokenId;
import dtu.dtos.Report;
import dtu.dtos.SimpleMerchantPayment;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/merchants")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class MerchantResource {
    MerchantFacade merchantService = new dtu.MerchantFacadeFactory().getFacade();

    @Context
    UriInfo uriInfo;

    @POST
    public Response register(RegisterMerchantRequest request) {
        try {
            MerchantId id = merchantService.register(request.firstName(), request.lastName(), request.cprNumber(),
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
            MerchantId merchantId = MerchantId.fromString(id);
            merchantService.unregister(merchantId);
            return Response.noContent().build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @POST
    @Path("/{merchantId}/payments")
    public Response initiatePayment(@PathParam("merchantId") String merchantIdSting, PayMerchantRequest request) {
        MerchantId merchantId = MerchantId.fromString(merchantIdSting);
        TokenId tokenId = TokenId.fromString(request.token());
        try {
            merchantService.pay(merchantId, tokenId, request.amount());
            return Response.status(Response.Status.CREATED).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }

    @GET
    @Path("/{id}/reports")
    public Response getPaymentsReport(@PathParam("id") String id) {
        MerchantId merchantId = MerchantId.fromString(id);
        Report<SimpleMerchantPayment> report = merchantService.getMerchantPaymentsReport(merchantId);
        return Response.ok(report).build();
    }

    public static record RegisterMerchantRequest(String firstName, String lastName, String cprNumber,
            String bankAccountId) {
    }

    public static record PayMerchantRequest(String token, Integer amount) {
    }
}
