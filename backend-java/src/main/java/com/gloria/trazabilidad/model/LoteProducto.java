package com.gloria.trazabilidad.model;

import java.time.LocalDate;
import java.util.UUID;

public class LoteProducto {
    private UUID idLote;
    private UUID idProducto;
    private String codigoLote;
    private LocalDate fechaFabricacion;
    private LocalDate fechaVencimiento;
    private int cantidadCajasInicial;
    private int cantidadCajasActual;
    private String palletNro;
    private String ubicacionRack;
    private double costoUnitarioProduccion;
    private String estadoLote;

    // Campos calculados / JOIN con producto
    private String nombreProducto;
    private String codigoSku;
    private String lineaLactea;
    private long diasRestantes;
    private String colorSemaforo;

    public UUID getIdLote() { return idLote; }
    public void setIdLote(UUID idLote) { this.idLote = idLote; }
    public UUID getIdProducto() { return idProducto; }
    public void setIdProducto(UUID idProducto) { this.idProducto = idProducto; }
    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }
    public LocalDate getFechaFabricacion() { return fechaFabricacion; }
    public void setFechaFabricacion(LocalDate fechaFabricacion) { this.fechaFabricacion = fechaFabricacion; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public int getCantidadCajasInicial() { return cantidadCajasInicial; }
    public void setCantidadCajasInicial(int cantidadCajasInicial) { this.cantidadCajasInicial = cantidadCajasInicial; }
    public int getCantidadCajasActual() { return cantidadCajasActual; }
    public void setCantidadCajasActual(int cantidadCajasActual) { this.cantidadCajasActual = cantidadCajasActual; }
    public String getPalletNro() { return palletNro; }
    public void setPalletNro(String palletNro) { this.palletNro = palletNro; }
    public String getUbicacionRack() { return ubicacionRack; }
    public void setUbicacionRack(String ubicacionRack) { this.ubicacionRack = ubicacionRack; }
    public double getCostoUnitarioProduccion() { return costoUnitarioProduccion; }
    public void setCostoUnitarioProduccion(double costoUnitarioProduccion) { this.costoUnitarioProduccion = costoUnitarioProduccion; }
    public String getEstadoLote() { return estadoLote; }
    public void setEstadoLote(String estadoLote) { this.estadoLote = estadoLote; }
    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }
    public String getCodigoSku() { return codigoSku; }
    public void setCodigoSku(String codigoSku) { this.codigoSku = codigoSku; }
    public String getLineaLactea() { return lineaLactea; }
    public void setLineaLactea(String lineaLactea) { this.lineaLactea = lineaLactea; }
    public long getDiasRestantes() { return diasRestantes; }
    public void setDiasRestantes(long diasRestantes) { this.diasRestantes = diasRestantes; }
    public String getColorSemaforo() { return colorSemaforo; }
    public void setColorSemaforo(String colorSemaforo) { this.colorSemaforo = colorSemaforo; }
}
