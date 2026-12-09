import React, { useEffect, useState } from 'react';
import { HeartHandshake, Sparkles, CheckCircle2, AlertTriangle, Building2 } from 'lucide-react';
import { api } from '../services/api';
import { AsignacionDonacion, LoteProducto, MatchSugerencia } from '../types';

export const CatalogoSocialPage: React.FC = () => {
  const [lotesAptos, setLotesAptos] = useState<LoteProducto[]>([]);
  const [sugerencias, setSugerencias] = useState<MatchSugerencia[]>([]);
  const [asignaciones, setAsignaciones] = useState<AsignacionDonacion[]>([]);
  const [selectedLote, setSelectedLote] = useState<LoteProducto | null>(null);
  const [selectedEntidadId, setSelectedEntidadId] = useState('');
  const [cajas, setCajas] = useState(0);
  const [fechaRecojo, setFechaRecojo] = useState(() => new Date(Date.now() + 86400000).toISOString().slice(0, 10));
  const [mensaje, setMensaje] = useState('');
  const [error, setError] = useState('');

  const cargar = async () => {
    try {
      const [aptos, asigs] = await Promise.all([api.listarLotesAptos(), api.listarAsignaciones()]);
      setLotesAptos(aptos);
      setAsignaciones(asigs);
      if (aptos.length > 0) {
        seleccionarLote(aptos[0]);
      } else {
        setSelectedLote(null);
        setSugerencias([]);
      }
    } catch (err: any) {
      setError(err.message);
    }
  };

  const seleccionarLote = async (lote: LoteProducto) => {
    setSelectedLote(lote);
    setCajas(lote.cantidadCajasActual);
    try {
      const matches = await api.sugerirEntidades(lote.idLote);
      setSugerencias(matches);
      if (matches.length > 0) {
        setSelectedEntidadId(matches[0].entidad.idEntidad);
      }
    } catch (err: any) {
      setError(err.message);
    }
  };

  useEffect(() => {
    cargar();
  }, []);

  const handleAsignar = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedLote || !selectedEntidadId) return;
    setError('');
    setMensaje('');
    try {
      await api.asignarDonacion({
        idLote: selectedLote.idLote,
        idEntidad: selectedEntidadId,
        cantidadCajasAsignadas: cajas,
        fechaTentativaRecojo: fechaRecojo,
      });
      setMensaje(`Asignacion creada para el lote ${selectedLote.codigoLote}. Ahora puede generar el Expediente SUNAT.`);
      await cargar();
    } catch (err: any) {
      setError(err.message);
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-extrabold text-slate-900">
          Responsabilidad Social (RSC) y Matching MIDIS
        </h2>
        <p className="text-sm text-slate-600">
          Catalogo de lotes dictaminados APTO_DONACION y emparejamiento inteligente con entidades acreditadas MIDIS.
        </p>
      </div>

      {mensaje && (
        <div className="flex items-center gap-2 p-4 rounded-2xl bg-emerald-50 border border-emerald-200 text-emerald-800 text-sm font-medium">
          <CheckCircle2 className="w-5 h-5 shrink-0" />
          <span>{mensaje}</span>
        </div>
      )}
      {error && (
        <div className="flex items-center gap-2 p-4 rounded-2xl bg-red-50 border border-red-200 text-red-800 text-sm font-medium">
          <AlertTriangle className="w-5 h-5 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      <div className="grid lg:grid-cols-12 gap-6">
        <div className="lg:col-span-5 bg-white rounded-2xl border border-slate-200 shadow-sm p-5 space-y-3">
          <h3 className="font-bold text-slate-900 flex items-center gap-2">
            <HeartHandshake className="w-5 h-5 text-gloria-red" /> Stock Apto para Donacion
          </h3>
          {lotesAptos.length === 0 ? (
            <p className="text-sm text-slate-500 p-4 bg-slate-50 rounded-xl">
              No hay lotes en estado APTO_DONACION. Dictamine primero un lote en Laboratorio.
            </p>
          ) : (
            <div className="space-y-2.5">
              {lotesAptos.map((l) => (
                <button
                  key={l.idLote}
                  onClick={() => seleccionarLote(l)}
                  className={`w-full text-left p-4 rounded-xl border transition ${
                    selectedLote?.idLote === l.idLote
                      ? 'border-gloria-blue bg-gloria-light'
                      : 'border-slate-200 hover:bg-slate-50'
                  }`}
                >
                  <div className="flex justify-between items-center">
                    <span className="font-mono font-bold text-slate-900">{l.codigoLote}</span>
                    <span className="text-xs font-bold px-2 py-0.5 rounded-full bg-emerald-100 text-emerald-800">
                      {l.cantidadCajasActual} cajas
                    </span>
                  </div>
                  <p className="text-xs font-semibold text-slate-700 mt-1">{l.nombreProducto}</p>
                  <p className="text-xs text-slate-500 mt-1">
                    Vigencia restante: {l.diasRestantes} dias | Linea: {l.lineaLactea}
                  </p>
                </button>
              ))}
            </div>
          )}
        </div>

        <div className="lg:col-span-7 bg-white rounded-2xl border border-slate-200 shadow-sm p-6 space-y-5">
          <h3 className="font-bold text-lg text-slate-900 flex items-center gap-2">
            <Sparkles className="w-5 h-5 text-amber-500" /> Motor de Emparejamiento MIDIS
          </h3>
          {!selectedLote ? (
            <p className="text-sm text-slate-500">Seleccione un lote apto para ver las entidades recomendadas.</p>
          ) : (
            <form onSubmit={handleAsignar} className="space-y-4">
              <div className="space-y-2.5">
                {sugerencias.map((s) => (
                  <label
                    key={s.entidad.idEntidad}
                    className={`block p-4 rounded-xl border cursor-pointer transition ${
                      selectedEntidadId === s.entidad.idEntidad
                        ? 'border-gloria-blue bg-gloria-light'
                        : 'border-slate-200 hover:bg-slate-50'
                    }`}
                  >
                    <div className="flex items-start justify-between gap-2">
                      <div className="flex items-center gap-2">
                        <input
                          type="radio"
                          name="entidad"
                          checked={selectedEntidadId === s.entidad.idEntidad}
                          onChange={() => setSelectedEntidadId(s.entidad.idEntidad)}
                        />
                        <div>
                          <p className="font-bold text-slate-900 text-sm flex items-center gap-1.5">
                            <Building2 className="w-4 h-4 text-gloria-blue" />
                            {s.entidad.razonSocial}
                          </p>
                          <p className="text-xs text-slate-500">
                            RUC {s.entidad.ruc} · {s.entidad.resolucionMidis} · {s.entidad.direccionFiscal}
                          </p>
                        </div>
                      </div>
                      <span className="px-2.5 py-1 rounded-full bg-gloria-blue text-white text-xs font-bold shrink-0">
                        Match {s.puntajeCompatibilidad}%
                      </span>
                    </div>
                    <p className="text-xs text-slate-600 mt-2 pl-6">{s.motivoSugerencia}</p>
                  </label>
                ))}
              </div>

              <div className="grid sm:grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">Cajas a Asignar</label>
                  <input
                    type="number"
                    min={1}
                    max={selectedLote.cantidadCajasActual}
                    required
                    value={cajas}
                    onChange={(e) => setCajas(Number(e.target.value))}
                    className="w-full px-3 py-2.5 rounded-xl border border-slate-300"
                  />
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">Fecha Tentativa de Recojo</label>
                  <input
                    type="date"
                    required
                    value={fechaRecojo}
                    onChange={(e) => setFechaRecojo(e.target.value)}
                    className="w-full px-3 py-2.5 rounded-xl border border-slate-300"
                  />
                </div>
              </div>

              <button
                type="submit"
                className="w-full py-3 rounded-xl bg-gloria-red text-white font-bold hover:bg-red-700 transition"
              >
                Confirmar Reserva Solidaria
              </button>
            </form>
          )}
        </div>
      </div>

      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="px-5 py-4 border-b border-slate-200 font-bold text-slate-900">
          Reservas de Donacion Registradas
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 text-xs uppercase text-slate-600 font-bold">
              <tr>
                <th className="px-4 py-3">Lote / Producto</th>
                <th className="px-4 py-3">Entidad MIDIS</th>
                <th className="px-4 py-3">Cajas</th>
                <th className="px-4 py-3">Recojo</th>
                <th className="px-4 py-3">Estado</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200">
              {asignaciones.map((a) => (
                <tr key={a.idAsignacion}>
                  <td className="px-4 py-3">
                    <p className="font-mono font-bold">{a.codigoLote}</p>
                    <p className="text-xs text-slate-500">{a.nombreProducto}</p>
                  </td>
                  <td className="px-4 py-3">
                    <p className="font-semibold">{a.razonSocialEntidad}</p>
                    <p className="text-xs text-slate-500">{a.resolucionMidis}</p>
                  </td>
                  <td className="px-4 py-3 font-bold">{a.cantidadCajasAsignadas}</td>
                  <td className="px-4 py-3 text-xs">{a.fechaTentativaRecojo}</td>
                  <td className="px-4 py-3">
                    <span className="px-2.5 py-1 rounded-full text-xs font-bold bg-blue-100 text-blue-800">
                      {a.estadoAsignacion}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
