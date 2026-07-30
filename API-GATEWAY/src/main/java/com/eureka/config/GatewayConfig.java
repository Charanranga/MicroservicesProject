package com.eureka.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions.lb;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;

@Configuration
public class GatewayConfig {

    @Bean
    public RouterFunction<ServerResponse> citizenServiceRoute() {
        return route("CITIZEN-SERVICE")
                .route(path("/citizen/**"), http())
                .filter(lb("CITIZEN-SERVICE"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> vaccinationServiceRoute() {
        return route("VACCINATION-SERVICE")
                .route(path("/vaccinationcenter/**"), http())
                .filter(lb("VACCINATION-SERVICE"))
                .build();
    }
}
