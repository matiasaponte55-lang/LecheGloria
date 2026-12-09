package com.gloria.trazabilidad.model;

import java.util.UUID;

public class EntidadBenefica {
    private UUID idEntidad;
    private String ruc;
    private String razonSocial;
    private String resolucionMidis;
    private String representanteLegal;
    private String dniRepresentante;
    private String telefonoContacto;
    private String direccionFiscal;
    private int capacidadAlmacenFrioCajas;
    private int capacidadAlmacenSecoCajas;
    private boolean estadoAcreditacion;

    public UUID getIdEntidad() { return idEntidad; }
    public void setIdEntidad(UUID idEntidad) { this.idEntidad = idEntidad; }
    public String getRuc() { return ruc; }
    public void setRuc(String ruc) { this.ruc = ruc; }
    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }
    public String getResolucionMidis() { return resolucionMidis; }
    public void setResolucionMidis(String resolucionMidis) { this.resolucionMidis = resolucionMidis; }
    public String getRepresentanteLegal() { return representanteLegal; }
    public void setRepresentanteLegal(String representanteLegal) { this.representanteLegal = representanteLegal; }
    public String getDniRepresentante() { return dniRepresentante; }
    public void setDniRepresentante(String dniRepresentante) { this.dniRepresentante = dniRepresentante; }
    public String getTelefonoContacto() { return telefonoContacto; }
    public void setTelefonoContacto(String telefonoContacto) { this.telefonoContacto = telefonoContacto; }
    public String getDireccionFiscal() { return direccionFiscal; }
    public void setDireccionFiscal(String direccionFiscal) { this.direccionFiscal = direccionFiscal; }
    public int getCapacidadAlmacenFrioCajas() { return capacidadAlmacenFrioCajas; }
    public void setCapacidadAlmacenFrioCajas(int capacidadAlmacenFrioCajas) { this.capacidadAlmacenFrioCajas = capacidadAlmacenFrioCajas; }
    public int getCapacidadAlmacenSecoCajas() { return capacidadAlmacenSecoCajas; }
    public void setCapacidadAlmacenSecoCajas(int capacidadAlmacenSecoCajas) { this.capacidadAlmacenSecoCajas = capacidadAlmacenSecoCajas; }
    public boolean isEstadoAcreditacion() { return estadoAcreditacion; }
    public void setEstadoAcreditacion(boolean estadoAcreditacion) { this.estadoAcreditacion = estadoAcreditacion; }
}
