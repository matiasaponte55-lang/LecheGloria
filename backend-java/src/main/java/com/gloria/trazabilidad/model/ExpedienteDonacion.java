package com.gloria.trazabilidad.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public class ExpedienteDonacion {
    private UUID idExpediente;
    private UUID idAsignacion;
    private String nroActaDonacion;
    private double valorTotalCosto;
    private OffsetDateTime fechaGeneracion;
    private String hashCertificadoSunat;
    private String codigoQrFiscal;
    private String estadoExpediente;

    // JOINs para vista fiscal y rampa
    private UUID idLote;
    private String codigoLote;
    private String palletNro;
    private String nombreProducto;
    private int cantidadCajasAsignadas;
    private String razonSocialEntidad;
    private String rucEntidad;
    private String resolucionMidis;
    private String direccionEntidad;
    private String nroGuiaRemitente;
    private String placaVehiculo;
    private String choferNombreCompleto;
    private String choferLicencia;
    private String rucTransportista;
    private String transportistaRazonSocial;
    private String ticketSunatCdr;
    private String estadoSunat;

    public UUID getIdExpediente() { return idExpediente; }
    public void setIdExpediente(UUID idExpediente) { this.idExpediente = idExpediente; }
    public UUID getIdAsignacion() { return idAsignacion; }
    public void setIdAsignacion(UUID idAsignacion) { this.idAsignacion = idAsignacion; }
    public String getNroActaDonacion() { return nroActaDonacion; }
    public void setNroActaDonacion(String nroActaDonacion) { this.nroActaDonacion = nroActaDonacion; }
    public double getValorTotalCosto() { return valorTotalCosto; }
    public void setValorTotalCosto(double valorTotalCosto) { this.valorTotalCosto = valorTotalCosto; }
    public OffsetDateTime getFechaGeneracion() { return fechaGeneracion; }
    public void setFechaGeneracion(OffsetDateTime fechaGeneracion) { this.fechaGeneracion = fechaGeneracion; }
    public String getHashCertificadoSunat() { return hashCertificadoSunat; }
    public void setHashCertificadoSunat(String hashCertificadoSunat) { this.hashCertificadoSunat = hashCertificadoSunat; }
    public String getCodigoQrFiscal() { return codigoQrFiscal; }
    public void setCodigoQrFiscal(String codigoQrFiscal) { this.codigoQrFiscal = codigoQrFiscal; }
    public String getEstadoExpediente() { return estadoExpediente; }
    public void setEstadoExpediente(String estadoExpediente) { this.estadoExpediente = estadoExpediente; }
    public UUID getIdLote() { return idLote; }
    public void setIdLote(UUID idLote) { this.idLote = idLote; }
    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }
    public String getPalletNro() { return palletNro; }
    public void setPalletNro(String palletNro) { this.palletNro = palletNro; }
    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }
    public int getCantidadCajasAsignadas() { return cantidadCajasAsignadas; }
    public void setCantidadCajasAsignadas(int cantidadCajasAsignadas) { this.cantidadCajasAsignadas = cantidadCajasAsignadas; }
    public String getRazonSocialEntidad() { return razonSocialEntidad; }
    public void setRazonSocialEntidad(String razonSocialEntidad) { this.razonSocialEntidad = razonSocialEntidad; }
    public String getRucEntidad() { return rucEntidad; }
    public void setRucEntidad(String rucEntidad) { this.rucEntidad = rucEntidad; }
    public String getResolucionMidis() { return resolucionMidis; }
    public void setResolucionMidis(String resolucionMidis) { this.resolucionMidis = resolucionMidis; }
    public String getDireccionEntidad() { return direccionEntidad; }
    public void setDireccionEntidad(String direccionEntidad) { this.direccionEntidad = direccionEntidad; }
    public String getNroGuiaRemitente() { return nroGuiaRemitente; }
    public void setNroGuiaRemitente(String nroGuiaRemitente) { this.nroGuiaRemitente = nroGuiaRemitente; }
    public String getPlacaVehiculo() { return placaVehiculo; }
    public void setPlacaVehiculo(String placaVehiculo) { this.placaVehiculo = placaVehiculo; }
    public String getChoferNombreCompleto() { return choferNombreCompleto; }
    public void setChoferNombreCompleto(String choferNombreCompleto) { this.choferNombreCompleto = choferNombreCompleto; }
    public String getChoferLicencia() { return choferLicencia; }
    public void setChoferLicencia(String choferLicencia) { this.choferLicencia = choferLicencia; }
    public String getRucTransportista() { return rucTransportista; }
    public void setRucTransportista(String rucTransportista) { this.rucTransportista = rucTransportista; }
    public String getTransportistaRazonSocial() { return transportistaRazonSocial; }
    public void setTransportistaRazonSocial(String transportistaRazonSocial) { this.transportistaRazonSocial = transportistaRazonSocial; }
    public String getTicketSunatCdr() { return ticketSunatCdr; }
    public void setTicketSunatCdr(String ticketSunatCdr) { this.ticketSunatCdr = ticketSunatCdr; }
    public String getEstadoSunat() { return estadoSunat; }
    public void setEstadoSunat(String estadoSunat) { this.estadoSunat = estadoSunat; }
}
