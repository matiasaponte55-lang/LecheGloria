package com.gloria.trazabilidad.model;

import java.util.UUID;

public class Producto {
    private UUID idProducto;
    private String codigoSku;
    private String nombreComercial;
    private String lineaLactea;
    private String descripcion;
    private int vidaUtilTotalDias;
    private double temperaturaAlmacenamientoMin;
    private double temperaturaAlmacenamientoMax;

    public UUID getIdProducto() { return idProducto; }
    public void setIdProducto(UUID idProducto) { this.idProducto = idProducto; }
    public String getCodigoSku() { return codigoSku; }
    public void setCodigoSku(String codigoSku) { this.codigoSku = codigoSku; }
    public String getNombreComercial() { return nombreComercial; }
    public void setNombreComercial(String nombreComercial) { this.nombreComercial = nombreComercial; }
    public String getLineaLactea() { return lineaLactea; }
    public void setLineaLactea(String lineaLactea) { this.lineaLactea = lineaLactea; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getVidaUtilTotalDias() { return vidaUtilTotalDias; }
    public void setVidaUtilTotalDias(int vidaUtilTotalDias) { this.vidaUtilTotalDias = vidaUtilTotalDias; }
    public double getTemperaturaAlmacenamientoMin() { return temperaturaAlmacenamientoMin; }
    public void setTemperaturaAlmacenamientoMin(double temperaturaAlmacenamientoMin) { this.temperaturaAlmacenamientoMin = temperaturaAlmacenamientoMin; }
    public double getTemperaturaAlmacenamientoMax() { return temperaturaAlmacenamientoMax; }
    public void setTemperaturaAlmacenamientoMax(double temperaturaAlmacenamientoMax) { this.temperaturaAlmacenamientoMax = temperaturaAlmacenamientoMax; }
}
