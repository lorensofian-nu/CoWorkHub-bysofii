package com.coworkhub.presentation.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * La Swagger UI del proyecto vive en /doc/swagger-ui.html (tabla 6 del enunciado);
 * este controlador redirige el acceso clasico /swagger-ui.html hacia ella.
 */
@RestController
public class SwaggerRedirectController {

    @GetMapping("/swagger-ui.html")
    public ResponseEntity<Void> redirigirSwaggerUi() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, "/doc/swagger-ui.html")
                .build();
    }
}
