package com.gloria.trazabilidad;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Punto de entrada principal del Backend Spring Boot 3.
 * Proyecto: Sistema de Trazabilidad, Control de Mermas y Redistribucion Solidaria
 * Empresa: Leche Gloria S.A. - Planta Industrial Arequipa
 */
@SpringBootApplication
@EnableScheduling
public class TrazabilidadApplication {
    public static void main(String[] args) {
        SpringApplication.run(TrazabilidadApplication.class, args);
    }
}
