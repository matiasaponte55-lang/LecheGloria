import {
  AsignacionDonacion,
  AuditoriaTransaccional,
  DemoProfile,
  DictamenCalidad,
  EntidadBenefica,
  ExpedienteDonacion,
  GloriaUser,
  IncidenciaMerma,
  LoteProducto,
  MatchSugerencia,
  Producto,
  SolicitudInspeccion,
} from '../types';

const API_BASE = '/api';

function getToken(): string | null {
  return localStorage.getItem('gloria_jwt');
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getToken();
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string> | undefined),
  };
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  if (!res.ok) {
    const errBody = await res.json().catch(() => ({}));
    throw new Error(errBody.error || `Error HTTP ${res.status}`);
  }
  return res.json();
}

export const api = {
  // Auth
  getDemoProfiles: () => request<DemoProfile[]>('/auth/profiles'),
  login: (email: string, password: string) =>
    request<{ token: string; user: GloriaUser }>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),

  // Almacen y Semaforo
  listarLotes: () => request<LoteProducto[]>('/lotes'),
  listarProductos: () => request<Producto[]>('/lotes/productos'),
  crearLote: (payload: Partial<LoteProducto>) =>
    request<{ idLote: string; mensaje: string }>('/lotes', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  ejecutarSemaforizacion: () =>
    request<LoteProducto[]>('/lotes/semaforizar', { method: 'POST' }),
  enviarACuarentena: (idLote: string, motivo?: string) =>
    request<{ ok: boolean; mensaje: string }>(`/lotes/${idLote}/cuarentena`, {
      method: 'POST',
      body: JSON.stringify({ motivo }),
    }),

  // Calidad
  listarSolicitudes: () => request<SolicitudInspeccion[]>('/calidad/solicitudes'),
  listarDictamenes: () => request<DictamenCalidad[]>('/calidad/dictamenes'),
  emitirDictamen: (dictamen: DictamenCalidad) =>
    request<DictamenCalidad>('/calidad/dictamenes', {
      method: 'POST',
      body: JSON.stringify(dictamen),
    }),

  // RSC & Matching
  listarLotesAptos: () => request<LoteProducto[]>('/rsc/lotes-aptos'),
  listarEntidades: () => request<EntidadBenefica[]>('/rsc/entidades'),
  sugerirEntidades: (idLote: string) => request<MatchSugerencia[]>(`/rsc/matching/${idLote}`),
  listarAsignaciones: () => request<AsignacionDonacion[]>('/rsc/asignaciones'),
  asignarDonacion: (payload: {
    idLote: string;
    idEntidad: string;
    cantidadCajasAsignadas: number;
    fechaTentativaRecojo: string;
  }) =>
    request<{ idAsignacion: string; mensaje: string }>('/rsc/asignar', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  // SUNAT / Expedientes
  listarExpedientes: () => request<ExpedienteDonacion[]>('/rsc/expedientes'),
  generarExpediente: (payload: {
    idAsignacion: string;
    rucTransportista: string;
    transportistaRazonSocial: string;
    choferNombreCompleto: string;
    choferLicencia: string;
    placaVehiculo: string;
  }) =>
    request<ExpedienteDonacion>('/rsc/expedientes/generar', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  // Rampa Despacho
  listarOrdenesRampa: () => request<ExpedienteDonacion[]>('/despacho/ordenes'),
  confirmarEntregaRampa: (payload: {
    idExpediente: string;
    firmaOperadorBase64: string;
    firmaTransportistaBase64: string;
    firmaReceptorBase64: string;
    incidencias: IncidenciaMerma[];
  }) =>
    request<{ idActa: string; mensaje: string }>('/despacho/confirmar', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  // Auditoria
  listarLogsAuditoria: (tabla?: string, accion?: string) => {
    const params = new URLSearchParams();
    if (tabla) params.set('tabla', tabla);
    if (accion) params.set('accion', accion);
    const qs = params.toString();
    return request<AuditoriaTransaccional[]>(`/auditoria/logs${qs ? `?${qs}` : ''}`);
  },
};
