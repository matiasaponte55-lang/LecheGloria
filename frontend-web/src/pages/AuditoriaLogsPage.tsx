import React, { useEffect, useState } from 'react';
import { ShieldCheck, RefreshCw } from 'lucide-react';
import { api } from '../services/api';
import { AuditoriaTransaccional } from '../types';

const formatJsonPretty = (raw?: string | null) => {
  if (!raw) return '—';
  try {
    return JSON.stringify(JSON.parse(raw), null, 2);
  } catch {
    return raw;
  }
};

export const AuditoriaLogsPage: React.FC = () => {
  const [logs, setLogs] = useState<AuditoriaTransaccional[]>([]);
  const [tabla, setTabla] = useState('');
  const [accion, setAccion] = useState('');
  const [loading, setLoading] = useState(true);

  const cargar = async () => {
    setLoading(true);
    try {
      const data = await api.listarLogsAuditoria(tabla || undefined, accion || undefined);
      setLogs(data);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, [tabla, accion]);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-extrabold text-slate-900">
            Auditoria Inmutable y Trazabilidad JSONB (RNF-05)
          </h2>
          <p className="text-sm text-slate-600">
            Bitacora de transacciones criticas registradas en Supabase con estado anterior y nuevo.
          </p>
        </div>
        <button
          onClick={cargar}
          className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-gloria-blue text-white font-semibold hover:bg-gloria-dark"
        >
          <RefreshCw className="w-4 h-4" /> Actualizar
        </button>
      </div>

      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-4 flex flex-wrap gap-3">
        <select
          value={tabla}
          onChange={(e) => setTabla(e.target.value)}
          className="px-3 py-2 rounded-xl border border-slate-300 text-sm"
        >
          <option value="">Todas las tablas</option>
          <option value="lote_producto">lote_producto</option>
          <option value="dictamen_calidad">dictamen_calidad</option>
          <option value="asignacion_donacion">asignacion_donacion</option>
          <option value="expediente_donacion">expediente_donacion</option>
          <option value="acta_despacho">acta_despacho</option>
        </select>

        <select
          value={accion}
          onChange={(e) => setAccion(e.target.value)}
          className="px-3 py-2 rounded-xl border border-slate-300 text-sm"
        >
          <option value="">Todas las acciones</option>
          <option value="INSERT">INSERT</option>
          <option value="UPDATE">UPDATE</option>
          <option value="DELETE">DELETE</option>
        </select>
      </div>

      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 text-xs uppercase text-slate-600 font-bold">
              <tr>
                <th className="px-4 py-3">ID / Fecha</th>
                <th className="px-4 py-3">Tabla / Accion</th>
                <th className="px-4 py-3">Datos Anteriores (JSONB)</th>
                <th className="px-4 py-3">Datos Nuevos (JSONB)</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200">
              {loading ? (
                <tr>
                  <td colSpan={4} className="px-4 py-8 text-center text-slate-500">
                    Cargando bitacora...
                  </td>
                </tr>
              ) : logs.length === 0 ? (
                <tr>
                  <td colSpan={4} className="px-4 py-8 text-center text-slate-500">
                    No hay eventos registrados con los filtros seleccionados.
                  </td>
                </tr>
              ) : (
                logs.map((l) => (
                  <tr key={l.idAuditoria} className="align-top">
                    <td className="px-4 py-3 text-xs">
                      <p className="font-bold text-slate-900 flex items-center gap-1">
                        <ShieldCheck className="w-3.5 h-3.5 text-gloria-blue" /> #{l.idAuditoria}
                      </p>
                      <p className="text-slate-500">{new Date(l.timestampEvento).toLocaleString()}</p>
                      <p className="font-mono text-[11px] text-slate-400">IP: {l.ipOrigen}</p>
                    </td>
                    <td className="px-4 py-3">
                      <p className="font-mono font-bold text-xs">{l.tablaAfectada}</p>
                      <span className="inline-block mt-1 px-2 py-0.5 rounded-full text-[10px] font-bold bg-blue-100 text-blue-800">
                        {l.accionEjecutada}
                      </span>
                    </td>
                    <td className="px-4 py-3">
                      <pre className="text-[11px] font-mono bg-slate-50 border border-slate-200 p-2.5 rounded-lg whitespace-pre-wrap break-words max-w-sm">
                        {formatJsonPretty(l.datosAnteriores)}
                      </pre>
                    </td>
                    <td className="px-4 py-3">
                      <pre className="text-[11px] font-mono bg-emerald-50 border border-emerald-200 p-2.5 rounded-lg whitespace-pre-wrap break-words max-w-sm">
                        {formatJsonPretty(l.datosNuevos)}
                      </pre>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
