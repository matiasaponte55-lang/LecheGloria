export type UserRole =
  | 'JEFE_ALMACEN'
  | 'OPERADOR_ALMACEN'
  | 'ANALISTA_CALIDAD'
  | 'COORDINADOR_RSC'
  | 'AUDITOR_TI';

export interface GloriaUser {
  id: string;
  email: string;
  nombreCompleto: string;
  rol: UserRole;
  area: string;
}

export interface DemoProfile {
  email: string;
  nombreCompleto: string;
  rol: UserRole;
  area: string;
}

export interface Producto {
  idProducto: string;
  codigoSku: string;
  nombreComercial: string;
  lineaLactea: string;
  descripcion: string;
  vidaUtilTotalDias: number;
}

export interface LoteProducto {
  idLote: string;
  idProducto: string;
  codigoLote: string;
  fechaFabricacion: string;
  fechaVencimiento: string;
  cantidadCajasInicial: number;
  cantidadCajasActual: number;
  palletNro: string;
  ubicacionRack: string;
  costoUnitarioProduccion: number;
  estadoLote: string;
  nombreProducto: string;
  codigoSku: string;
  lineaLactea: string;
  diasRestantes: number;
  colorSemaforo: 'VERDE' | 'AMARILLO' | 'ROJO';
}

export interface SolicitudInspeccion {
  idSolicitud: string;
  idLote: string;
  fechaSolicitud: string;
  prioridad: string;
  estadoSolicitud: string;
  motivoRetencion: string;
  codigoLote: string;
  palletNro: string;
  ubicacionRack: string;
  cantidadCajasActual: number;
  fechaVencimiento: string;
  nombreProducto: string;
  lineaLactea: string;
}

export interface DictamenCalidad {
  idDictamen?: string;
  idSolicitud: string;
  analistaId?: string;
  fechaDictamen?: string;
  acidezDornic: number;
  valorPh: number;
  recuentoPetrifilm: number;
  hermeticidadConforme: boolean;
  aspectoOrganolepticoConforme: boolean;
  resultadoAptitud: 'APTO_PARA_DONACION' | 'NO_APTO_MERMA';
  tokenFirmaDigital?: string;
  observaciones: string;
  codigoLote?: string;
  nombreProducto?: string;
}

export interface EntidadBenefica {
  idEntidad: string;
  ruc: string;
  razonSocial: string;
  resolucionMidis: string;
  representanteLegal: string;
  dniRepresentante: string;
  telefonoContacto: string;
  direccionFiscal: string;
  capacidadAlmacenFrioCajas: number;
  capacidadAlmacenSecoCajas: number;
  estadoAcreditacion: boolean;
}

export interface MatchSugerencia {
  entidad: EntidadBenefica;
  puntajeCompatibilidad: number;
  tipoAlmacenamientoRequerido: string;
  capacidadDisponible: number;
  motivoSugerencia: string;
}

export interface AsignacionDonacion {
  idAsignacion: string;
  idLote: string;
  idEntidad: string;
  cantidadCajasAsignadas: number;
  fechaTentativaRecojo: string;
  estadoAsignacion: string;
  codigoLote: string;
  palletNro: string;
  nombreProducto: string;
  costoUnitarioProduccion: number;
  razonSocialEntidad: string;
  rucEntidad: string;
  resolucionMidis: string;
}

export interface ExpedienteDonacion {
  idExpediente: string;
  idAsignacion: string;
  nroActaDonacion: string;
  valorTotalCosto: number;
  fechaGeneracion: string;
  hashCertificadoSunat: string;
  codigoQrFiscal: string;
  estadoExpediente: string;
  idLote: string;
  codigoLote: string;
  palletNro: string;
  nombreProducto: string;
  cantidadCajasAsignadas: number;
  razonSocialEntidad: string;
  rucEntidad: string;
  resolucionMidis: string;
  direccionEntidad: string;
  nroGuiaRemitente: string;
  placaVehiculo: string;
  choferNombreCompleto: string;
  choferLicencia: string;
  rucTransportista: string;
  transportistaRazonSocial: string;
  ticketSunatCdr: string;
  estadoSunat: string;
}

export interface IncidenciaMerma {
  cantidadCajasDanadas: number;
  tipoDano: 'EMPAQUE_ABOLLADO' | 'FILM_ROTO' | 'FUGA_PRODUCTO' | 'OTRO';
  justificacionTecnica: string;
}

export interface AuditoriaTransaccional {
  idAuditoria: number;
  tablaAfectada: string;
  accionEjecutada: string;
  registroId: string;
  usuarioId?: string;
  ipOrigen: string;
  datosAnteriores?: string;
  datosNuevos?: string;
  timestampEvento: string;
}
