package com.edw.route;

import com.edw.model.HelloResponse;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.builder.RouteBuilder;

@ApplicationScoped
public class HelloRoute extends RouteBuilder {

    @Override
    public void configure() throws Exception {
        from("direct:hello")
            .setBody(constant(new HelloResponse("world", "Camel rocks!")));
    }
}
