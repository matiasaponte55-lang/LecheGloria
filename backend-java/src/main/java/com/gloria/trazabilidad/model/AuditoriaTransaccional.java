package com.gloria.trazabilidad.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public class AuditoriaTransaccional {
    private long idAuditoria;
    private String tablaAfectada;
    private String accionEjecutada;
    private UUID registroId;
    private UUID usuarioId;
    private String ipOrigen;
    private String datosAnteriores;
    private String datosNuevos;
    private OffsetDateTime timestampEvento;

    public long getIdAuditoria() { return idAuditoria; }
    public void setIdAuditoria(long idAuditoria) { this.idAuditoria = idAuditoria; }
    public String getTablaAfectada() { return tablaAfectada; }
    public void setTablaAfectada(String tablaAfectada) { this.tablaAfectada = tablaAfectada; }
    public String getAccionEjecutada() { return accionEjecutada; }
    public void setAccionEjecutada(String accionEjecutada) { this.accionEjecutada = accionEjecutada; }
    public UUID getRegistroId() { return registroId; }
    public void setRegistroId(UUID registroId) { this.registroId = registroId; }
    public UUID getUsuarioId() { return usuarioId; }
    public void setUsuarioId(UUID usuarioId) { this.usuarioId = usuarioId; }
    public String getIpOrigen() { return ipOrigen; }
    public void setIpOrigen(String ipOrigen) { this.ipOrigen = ipOrigen; }
    public String getDatosAnteriores() { return datosAnteriores; }
    public void setDatosAnteriores(String datosAnteriores) { this.datosAnteriores = datosAnteriores; }
    public String getDatosNuevos() { return datosNuevos; }
    public void setDatosNuevos(String datosNuevos) { this.datosNuevos = datosNuevos; }
    public OffsetDateTime getTimestampEvento() { return timestampEvento; }
    public void setTimestampEvento(OffsetDateTime timestampEvento) { this.timestampEvento = timestampEvento; }
}
