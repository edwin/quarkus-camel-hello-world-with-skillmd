package com.edw.resource;

import com.edw.model.Customer;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.apache.camel.ProducerTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerResource {

    @Inject
    ProducerTemplate producerTemplate;

    @GET
    public List<Customer> getAll(@QueryParam("page") Integer page) {
        Map<String, Object> headers = new HashMap<>();
        headers.put("page", page);
        return producerTemplate.requestBodyAndHeaders("direct:get-customers", null, headers, List.class);
    }

    @GET
    @Path("/{id}")
    public Customer getById(@PathParam("id") Integer id) {
        Map<String, Object> headers = new HashMap<>();
        headers.put("id", id);
        return producerTemplate.requestBodyAndHeaders("direct:get-customer-by-id", null, headers, Customer.class);
    }

    @POST
    public Response create(Customer customer) {
        Map<String, Object> headers = new HashMap<>();
        headers.put("customerName", customer.getCustomerName());
        Object id = producerTemplate.requestBodyAndHeaders("direct:create-customer", null, headers);
        return Response.status(Response.Status.CREATED).entity(id).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Integer id, Customer customer) {
        Map<String, Object> headers = new HashMap<>();
        headers.put("id", id);
        headers.put("customerName", customer.getCustomerName());
        producerTemplate.requestBodyAndHeaders("direct:update-customer", null, headers);
        return Response.ok().build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Integer id) {
        Map<String, Object> headers = new HashMap<>();
        headers.put("id", id);
        producerTemplate.requestBodyAndHeaders("direct:delete-customer", null, headers);
        return Response.noContent().build();
    }
}
