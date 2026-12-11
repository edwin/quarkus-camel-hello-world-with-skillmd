package com.edw.resource;

import com.edw.model.HelloResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.apache.camel.ProducerTemplate;

@Path("/")
public class HelloResource {

    @Inject
    ProducerTemplate producerTemplate;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public HelloResponse hello() {
        return producerTemplate.requestBody("direct:hello", null, HelloResponse.class);
    }
}
