package com.gloria.trazabilidad.config;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Directorio corporativo de roles RBAC para Planta Industrial Arequipa.
 * Provee los 5 perfiles operativos exigidos por el sistema sin alterar las 12 tablas base en Supabase.
 */
public class UserDirectory {

    public record GloriaUser(
        UUID id,
        String email,
        String password,
        String nombreCompleto,
        String rol,
        String area
    ) {}

    private static final List<GloriaUser> USERS = List.of(
        new GloriaUser(
            UUID.fromString("10000000-0000-0000-0000-000000000001"),
            "jefe.almacen@gloria.com.pe",
            "Gloria2026!",
            "Matias Aponte Contreras",
            "JEFE_ALMACEN",
            "Almacen Central - Planta Arequipa"
        ),
        new GloriaUser(
            UUID.fromString("10000000-0000-0000-0000-000000000002"),
            "operador.rampa@gloria.com.pe",
            "Gloria2026!",
            "Carlos Quispe Mamani",
            "OPERADOR_ALMACEN",
            "Rampa de Despacho"
        ),
        new GloriaUser(
            UUID.fromString("10000000-0000-0000-0000-000000000003"),
            "analista.calidad@gloria.com.pe",
            "Gloria2026!",
            "Alex Leon Condori",
            "ANALISTA_CALIDAD",
            "Laboratorio de Aseguramiento de Calidad"
        ),
        new GloriaUser(
            UUID.fromString("10000000-0000-0000-0000-000000000004"),
            "coordinador.rsc@gloria.com.pe",
            "Gloria2026!",
            "Andy Manchego Montes",
            "COORDINADOR_RSC",
            "Responsabilidad Social Corporativa"
        ),
        new GloriaUser(
            UUID.fromString("10000000-0000-0000-0000-000000000005"),
            "auditor.ti@gloria.com.pe",
            "Gloria2026!",
            "Ivan Mamani Villanueva",
            "AUDITOR_TI",
            "Auditoria Interna y Cumplimiento"
        )
    );

    public static Optional<GloriaUser> authenticate(String email, String password) {
        if (email == null || password == null) return Optional.empty();
        return USERS.stream()
            .filter(u -> u.email().equalsIgnoreCase(email.trim()) && u.password().equals(password))
            .findFirst();
    }

    public static Optional<GloriaUser> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return USERS.stream()
            .filter(u -> u.email().equalsIgnoreCase(email.trim()))
            .findFirst();
    }

    public static List<Map<String, String>> listPublicProfiles() {
        return USERS.stream()
            .map(u -> Map.of(
                "email", u.email(),
                "nombreCompleto", u.nombreCompleto(),
                "rol", u.rol(),
                "area", u.area()
            ))
            .toList();
    }
}
