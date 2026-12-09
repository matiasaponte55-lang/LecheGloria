package com.gloria.trazabilidad.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public class ActaDespacho {
    private UUID idActa;
    private UUID idExpediente;
    private UUID operadorAlmacenId;
    private OffsetDateTime fechaHoraSalida;
    private String firmaOperadorBase64;
    private String firmaTransportistaBase64;
    private String firmaReceptorBase64;
    private String hashIntegridadActa;
    private String estadoDespacho;

    public UUID getIdActa() { return idActa; }
    public void setIdActa(UUID idActa) { this.idActa = idActa; }
    public UUID getIdExpediente() { return idExpediente; }
    public void setIdExpediente(UUID idExpediente) { this.idExpediente = idExpediente; }
    public UUID getOperadorAlmacenId() { return operadorAlmacenId; }
    public void setOperadorAlmacenId(UUID operadorAlmacenId) { this.operadorAlmacenId = operadorAlmacenId; }
    public OffsetDateTime getFechaHoraSalida() { return fechaHoraSalida; }
    public void setFechaHoraSalida(OffsetDateTime fechaHoraSalida) { this.fechaHoraSalida = fechaHoraSalida; }
    public String getFirmaOperadorBase64() { return firmaOperadorBase64; }
    public void setFirmaOperadorBase64(String firmaOperadorBase64) { this.firmaOperadorBase64 = firmaOperadorBase64; }
    public String getFirmaTransportistaBase64() { return firmaTransportistaBase64; }
    public void setFirmaTransportistaBase64(String firmaTransportistaBase64) { this.firmaTransportistaBase64 = firmaTransportistaBase64; }
    public String getFirmaReceptorBase64() { return firmaReceptorBase64; }
    public void setFirmaReceptorBase64(String firmaReceptorBase64) { this.firmaReceptorBase64 = firmaReceptorBase64; }
    public String getHashIntegridadActa() { return hashIntegridadActa; }
    public void setHashIntegridadActa(String hashIntegridadActa) { this.hashIntegridadActa = hashIntegridadActa; }
    public String getEstadoDespacho() { return estadoDespacho; }
    public void setEstadoDespacho(String estadoDespacho) { this.estadoDespacho = estadoDespacho; }
}
