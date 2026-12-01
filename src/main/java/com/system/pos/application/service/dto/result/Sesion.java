package com.system.pos.application.service.dto.result;

public record Sesion(String token) {
    @Override
    public String toString() {
        return "Sesion";
    }
}
