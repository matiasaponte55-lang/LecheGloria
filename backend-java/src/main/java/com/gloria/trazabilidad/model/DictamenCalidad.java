package com.gloria.trazabilidad.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public class DictamenCalidad {
    private UUID idDictamen;
    private UUID idSolicitud;
    private UUID analistaId;
    private OffsetDateTime fechaDictamen;
    private double acidezDornic;
    private double valorPh;
    private int recuentoPetrifilm;
    private boolean hermeticidadConforme;
    private boolean aspectoOrganolepticoConforme;
    private String resultadoAptitud;
    private String tokenFirmaDigital;
    private String observaciones;

    // Datos extra para vista
    private String codigoLote;
    private String nombreProducto;

    public UUID getIdDictamen() { return idDictamen; }
    public void setIdDictamen(UUID idDictamen) { this.idDictamen = idDictamen; }
    public UUID getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(UUID idSolicitud) { this.idSolicitud = idSolicitud; }
    public UUID getAnalistaId() { return analistaId; }
    public void setAnalistaId(UUID analistaId) { this.analistaId = analistaId; }
    public OffsetDateTime getFechaDictamen() { return fechaDictamen; }
    public void setFechaDictamen(OffsetDateTime fechaDictamen) { this.fechaDictamen = fechaDictamen; }
    public double getAcidezDornic() { return acidezDornic; }
    public void setAcidezDornic(double acidezDornic) { this.acidezDornic = acidezDornic; }
    public double getValorPh() { return valorPh; }
    public void setValorPh(double valorPh) { this.valorPh = valorPh; }
    public int getRecuentoPetrifilm() { return recuentoPetrifilm; }
    public void setRecuentoPetrifilm(int recuentoPetrifilm) { this.recuentoPetrifilm = recuentoPetrifilm; }
    public boolean isHermeticidadConforme() { return hermeticidadConforme; }
    public void setHermeticidadConforme(boolean hermeticidadConforme) { this.hermeticidadConforme = hermeticidadConforme; }
    public boolean isAspectoOrganolepticoConforme() { return aspectoOrganolepticoConforme; }
    public void setAspectoOrganolepticoConforme(boolean aspectoOrganolepticoConforme) { this.aspectoOrganolepticoConforme = aspectoOrganolepticoConforme; }
    public String getResultadoAptitud() { return resultadoAptitud; }
    public void setResultadoAptitud(String resultadoAptitud) { this.resultadoAptitud = resultadoAptitud; }
    public String getTokenFirmaDigital() { return tokenFirmaDigital; }
    public void setTokenFirmaDigital(String tokenFirmaDigital) { this.tokenFirmaDigital = tokenFirmaDigital; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }
    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }
}
