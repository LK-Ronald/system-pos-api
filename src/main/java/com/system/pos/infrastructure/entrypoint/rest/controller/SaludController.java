package com.system.pos.infrastructure.entrypoint.rest.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Disponibilidad")
public class SaludController {
    @GetMapping("/health")
    @Operation(summary = "Comprobar que la API responde")
    public Map<String, String> salud() {
        return Map.of("estado", "UP");
    }
}
