package com.gloria.trazabilidad.model;

import java.util.UUID;

public class GuiaRemision {
    private UUID idGuia;
    private UUID idExpediente;
    private String nroGuiaRemitente;
    private String motivoTraslado;
    private String rucTransportista;
    private String transportistaRazonSocial;
    private String choferNombreCompleto;
    private String choferLicencia;
    private String placaVehiculo;
    private String ticketSunatCdr;
    private String estadoSunat;

    public UUID getIdGuia() { return idGuia; }
    public void setIdGuia(UUID idGuia) { this.idGuia = idGuia; }
    public UUID getIdExpediente() { return idExpediente; }
    public void setIdExpediente(UUID idExpediente) { this.idExpediente = idExpediente; }
    public String getNroGuiaRemitente() { return nroGuiaRemitente; }
    public void setNroGuiaRemitente(String nroGuiaRemitente) { this.nroGuiaRemitente = nroGuiaRemitente; }
    public String getMotivoTraslado() { return motivoTraslado; }
    public void setMotivoTraslado(String motivoTraslado) { this.motivoTraslado = motivoTraslado; }
    public String getRucTransportista() { return rucTransportista; }
    public void setRucTransportista(String rucTransportista) { this.rucTransportista = rucTransportista; }
    public String getTransportistaRazonSocial() { return transportistaRazonSocial; }
    public void setTransportistaRazonSocial(String transportistaRazonSocial) { this.transportistaRazonSocial = transportistaRazonSocial; }
    public String getChoferNombreCompleto() { return choferNombreCompleto; }
    public void setChoferNombreCompleto(String choferNombreCompleto) { this.choferNombreCompleto = choferNombreCompleto; }
    public String getChoferLicencia() { return choferLicencia; }
    public void setChoferLicencia(String choferLicencia) { this.choferLicencia = choferLicencia; }
    public String getPlacaVehiculo() { return placaVehiculo; }
    public void setPlacaVehiculo(String placaVehiculo) { this.placaVehiculo = placaVehiculo; }
    public String getTicketSunatCdr() { return ticketSunatCdr; }
    public void setTicketSunatCdr(String ticketSunatCdr) { this.ticketSunatCdr = ticketSunatCdr; }
    public String getEstadoSunat() { return estadoSunat; }
    public void setEstadoSunat(String estadoSunat) { this.estadoSunat = estadoSunat; }
}
