package com.gloria.trazabilidad.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public class AsignacionDonacion {
    private UUID idAsignacion;
    private UUID idLote;
    private UUID idEntidad;
    private UUID usuarioRscId;
    private OffsetDateTime fechaAsignacion;
    private int cantidadCajasAsignadas;
    private LocalDate fechaTentativaRecojo;
    private String estadoAsignacion;

    // JOINs
    private String codigoLote;
    private String palletNro;
    private String nombreProducto;
    private double costoUnitarioProduccion;
    private String razonSocialEntidad;
    private String rucEntidad;
    private String resolucionMidis;

    public UUID getIdAsignacion() { return idAsignacion; }
    public void setIdAsignacion(UUID idAsignacion) { this.idAsignacion = idAsignacion; }
    public UUID getIdLote() { return idLote; }
    public void setIdLote(UUID idLote) { this.idLote = idLote; }
    public UUID getIdEntidad() { return idEntidad; }
    public void setIdEntidad(UUID idEntidad) { this.idEntidad = idEntidad; }
    public UUID getUsuarioRscId() { return usuarioRscId; }
    public void setUsuarioRscId(UUID usuarioRscId) { this.usuarioRscId = usuarioRscId; }
    public OffsetDateTime getFechaAsignacion() { return fechaAsignacion; }
    public void setFechaAsignacion(OffsetDateTime fechaAsignacion) { this.fechaAsignacion = fechaAsignacion; }
    public int getCantidadCajasAsignadas() { return cantidadCajasAsignadas; }
    public void setCantidadCajasAsignadas(int cantidadCajasAsignadas) { this.cantidadCajasAsignadas = cantidadCajasAsignadas; }
    public LocalDate getFechaTentativaRecojo() { return fechaTentativaRecojo; }
    public void setFechaTentativaRecojo(LocalDate fechaTentativaRecojo) { this.fechaTentativaRecojo = fechaTentativaRecojo; }
    public String getEstadoAsignacion() { return estadoAsignacion; }
    public void setEstadoAsignacion(String estadoAsignacion) { this.estadoAsignacion = estadoAsignacion; }
    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }
    public String getPalletNro() { return palletNro; }
    public void setPalletNro(String palletNro) { this.palletNro = palletNro; }
    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }
    public double getCostoUnitarioProduccion() { return costoUnitarioProduccion; }
    public void setCostoUnitarioProduccion(double costoUnitarioProduccion) { this.costoUnitarioProduccion = costoUnitarioProduccion; }
    public String getRazonSocialEntidad() { return razonSocialEntidad; }
    public void setRazonSocialEntidad(String razonSocialEntidad) { this.razonSocialEntidad = razonSocialEntidad; }
    public String getRucEntidad() { return rucEntidad; }
    public void setRucEntidad(String rucEntidad) { this.rucEntidad = rucEntidad; }
    public String getResolucionMidis() { return resolucionMidis; }
    public void setResolucionMidis(String resolucionMidis) { this.resolucionMidis = resolucionMidis; }
}
