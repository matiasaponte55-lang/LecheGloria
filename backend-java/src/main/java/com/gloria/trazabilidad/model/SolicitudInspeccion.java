package com.gloria.trazabilidad.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public class SolicitudInspeccion {
    private UUID idSolicitud;
    private UUID idLote;
    private OffsetDateTime fechaSolicitud;
    private String prioridad;
    private String estadoSolicitud;
    private String motivoRetencion;

    // JOIN lote + producto
    private String codigoLote;
    private String palletNro;
    private String ubicacionRack;
    private int cantidadCajasActual;
    private LocalDate fechaVencimiento;
    private String nombreProducto;
    private String lineaLactea;

    public UUID getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(UUID idSolicitud) { this.idSolicitud = idSolicitud; }
    public UUID getIdLote() { return idLote; }
    public void setIdLote(UUID idLote) { this.idLote = idLote; }
    public OffsetDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(OffsetDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }
    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }
    public String getEstadoSolicitud() { return estadoSolicitud; }
    public void setEstadoSolicitud(String estadoSolicitud) { this.estadoSolicitud = estadoSolicitud; }
    public String getMotivoRetencion() { return motivoRetencion; }
    public void setMotivoRetencion(String motivoRetencion) { this.motivoRetencion = motivoRetencion; }
    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }
    public String getPalletNro() { return palletNro; }
    public void setPalletNro(String palletNro) { this.palletNro = palletNro; }
    public String getUbicacionRack() { return ubicacionRack; }
    public void setUbicacionRack(String ubicacionRack) { this.ubicacionRack = ubicacionRack; }
    public int getCantidadCajasActual() { return cantidadCajasActual; }
    public void setCantidadCajasActual(int cantidadCajasActual) { this.cantidadCajasActual = cantidadCajasActual; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }
    public String getLineaLactea() { return lineaLactea; }
    public void setLineaLactea(String lineaLactea) { this.lineaLactea = lineaLactea; }
}
