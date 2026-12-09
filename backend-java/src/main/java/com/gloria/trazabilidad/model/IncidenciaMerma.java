package com.gloria.trazabilidad.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public class IncidenciaMerma {
    private UUID idIncidencia;
    private UUID idActa;
    private int cantidadCajasDanadas;
    private String tipoDano;
    private String justificacionTecnica;
    private OffsetDateTime fechaReporte;

    public UUID getIdIncidencia() { return idIncidencia; }
    public void setIdIncidencia(UUID idIncidencia) { this.idIncidencia = idIncidencia; }
    public UUID getIdActa() { return idActa; }
    public void setIdActa(UUID idActa) { this.idActa = idActa; }
    public int getCantidadCajasDanadas() { return cantidadCajasDanadas; }
    public void setCantidadCajasDanadas(int cantidadCajasDanadas) { this.cantidadCajasDanadas = cantidadCajasDanadas; }
    public String getTipoDano() { return tipoDano; }
    public void setTipoDano(String tipoDano) { this.tipoDano = tipoDano; }
    public String getJustificacionTecnica() { return justificacionTecnica; }
    public void setJustificacionTecnica(String justificacionTecnica) { this.justificacionTecnica = justificacionTecnica; }
    public OffsetDateTime getFechaReporte() { return fechaReporte; }
    public void setFechaReporte(OffsetDateTime fechaReporte) { this.fechaReporte = fechaReporte; }
}
