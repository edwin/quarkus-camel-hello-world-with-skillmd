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
            .bean(customerService, "listAll");

        // Find by ID
        from("direct:get-customer-by-id")
            .routeId("get-customer-by-id")
            .bean(customerService, "findById(${header.id})");

        // Create
        from("direct:create-customer")
            .routeId("create-customer")
            .bean(customerService, "create(${header.customerName})");

        // Update
        from("direct:update-customer")
            .routeId("update-customer")
            .bean(customerService, "update(${header.id}, ${header.customerName})");

        // Delete
        from("direct:delete-customer")
            .routeId("delete-customer")
            .bean(customerService, "deleteById(${header.id})");
    }
}
