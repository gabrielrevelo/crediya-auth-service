package com.crediya.auth.api;

import org.springdoc.core.annotations.RouterOperation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;

@Configuration
public class RouterRest {

    private static final String API_V1_USUARIOS = "/api/v1/usuarios";

    @Bean
    public RouterFunction<ServerResponse> userRoutes(Handler handler) {
        return RouterFunctions
                .route(POST(API_V1_USUARIOS)
                        .and(accept(MediaType.APPLICATION_JSON)), handler::registerUser);
    }
}
