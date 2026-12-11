package com.edw.route;

import com.edw.service.CustomerService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.apache.camel.builder.RouteBuilder;

@ApplicationScoped
public class CustomerRoute extends RouteBuilder {

    @Inject
    CustomerService customerService;

    @Override
    public void configure() throws Exception {

        // Find All
        from("direct:get-customers")
            .routeId("get-customers")
                .log("Getting customers")
                .log("page = ${header.page}")
            .bean(customerService, "listAll(${header.page})");

        // Find by ID
        from("direct:get-customer-by-id")
            .routeId("get-customer-by-id")
                .log("Getting customer by ID")
                .log("id = ${header.id}")
            .bean(customerService, "findById(${header.id})");

        // Create
        from("direct:create-customer")
            .routeId("create-customer")
                .log("Creating customer")
                .log("customerName = ${header.customerName}")
            .bean(customerService, "create(${header.customerName})");

        // Update
        from("direct:update-customer")
            .routeId("update-customer")
                .log("Updating customer")
                .log("id = ${header.id}")
            .bean(customerService, "update(${header.id}, ${header.customerName})");

        // Delete
        from("direct:delete-customer")
            .routeId("delete-customer")
                .log("Deleting customer")
                .log("id = ${header.id}")
            .bean(customerService, "deleteById(${header.id})");
    }
}
