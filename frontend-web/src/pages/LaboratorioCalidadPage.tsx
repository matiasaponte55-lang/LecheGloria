import React, { useEffect, useState } from 'react';
import { FlaskConical, CheckCircle2, AlertTriangle, FileBadge } from 'lucide-react';
import { api } from '../services/api';
import { DictamenCalidad, SolicitudInspeccion } from '../types';

export const LaboratorioCalidadPage: React.FC = () => {
  const [solicitudes, setSolicitudes] = useState<SolicitudInspeccion[]>([]);
  const [dictamenes, setDictamenes] = useState<DictamenCalidad[]>([]);
  const [selected, setSelected] = useState<SolicitudInspeccion | null>(null);
  const [mensaje, setMensaje] = useState('');
  const [error, setError] = useState('');

  const [form, setForm] = useState({
    acidezDornic: 19.5,
    valorPh: 6.65,
    recuentoPetrifilm: 12,
    hermeticidadConforme: true,
    aspectoOrganolepticoConforme: true,
    resultadoAptitud: 'APTO_PARA_DONACION' as 'APTO_PARA_DONACION' | 'NO_APTO_MERMA',
    observaciones: 'Producto conforme a parametros fisicoquimicos y microbiologicos DIGESA.',
  });

  const cargar = async () => {
    try {
      const [sols, dicts] = await Promise.all([api.listarSolicitudes(), api.listarDictamenes()]);
      setSolicitudes(sols);
      setDictamenes(dicts);
      const primeraPendiente = sols.find((s) => s.estadoSolicitud !== 'DICTAMINADO') || null;
      setSelected(primeraPendiente);
    } catch (err: any) {
      setError(err.message);
    }
  };

  useEffect(() => {
    cargar();
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selected) return;
    setError('');
    setMensaje('');
    try {
      const res = await api.emitirDictamen({
        idSolicitud: selected.idSolicitud,
        ...form,
      });
      setMensaje(`Dictamen emitido para ${selected.codigoLote}. Firma SHA-256: ${res.tokenFirmaDigital}`);
      await cargar();
    } catch (err: any) {
      setError(err.message);
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-extrabold text-slate-900">
          Laboratorio de Aseguramiento de Calidad (DIGESA)
        </h2>
        <p className="text-sm text-slate-600">
          Inspeccion fisicoquimica y microbiologica de lotes en cuarentena antes de liberar para donacion.
        </p>
      </div>

      {mensaje && (
        <div className="flex items-center gap-2 p-4 rounded-2xl bg-emerald-50 border border-emerald-200 text-emerald-800 text-sm font-medium break-all">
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
            <FlaskConical className="w-5 h-5 text-gloria-blue" /> Bandeja de Tickets en Cuarentena
          </h3>
          {solicitudes.length === 0 ? (
            <p className="text-sm text-slate-500">No hay solicitudes registradas.</p>
          ) : (
            <div className="space-y-2.5 max-h-[480px] overflow-y-auto">
              {solicitudes.map((s) => (
                <button
                  key={s.idSolicitud}
                  onClick={() => s.estadoSolicitud !== 'DICTAMINADO' && setSelected(s)}
                  className={`w-full text-left p-4 rounded-xl border transition ${
                    selected?.idSolicitud === s.idSolicitud
                      ? 'border-gloria-blue bg-gloria-light'
                      : 'border-slate-200 hover:bg-slate-50'
                  }`}
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="font-mono font-bold text-slate-900 text-sm">{s.codigoLote}</span>
                    <span
                      className={`px-2 py-0.5 rounded-full text-[11px] font-bold ${
                        s.estadoSolicitud === 'DICTAMINADO'
                          ? 'bg-emerald-100 text-emerald-800'
                          : 'bg-amber-100 text-amber-800'
                      }`}
                    >
                      {s.estadoSolicitud}
                    </span>
                  </div>
                  <p className="text-xs font-semibold text-slate-700 mt-1">{s.nombreProducto}</p>
                  <p className="text-xs text-slate-500 mt-1">{s.motivoRetencion}</p>
                </button>
              ))}
            </div>
          )}
        </div>

        <div className="lg:col-span-7 bg-white rounded-2xl border border-slate-200 shadow-sm p-6">
          <h3 className="font-bold text-lg text-slate-900 mb-4">
            Formulario Analitico de Inocuidad
          </h3>
          {!selected ? (
            <div className="p-8 text-center text-slate-500 bg-slate-50 rounded-xl">
              Seleccione un ticket pendiente de la bandeja para emitir el dictamen tecnico.
            </div>
          ) : (
            <form onSubmit={handleSubmit} className="space-y-4">
              <div className="p-3.5 rounded-xl bg-slate-50 border border-slate-200 text-sm flex flex-wrap justify-between gap-2">
                <span>
                  Lote: <strong className="font-mono">{selected.codigoLote}</strong>
                </span>
                <span>
                  Pallet: <strong className="font-mono">{selected.palletNro}</strong>
                </span>
                <span>
                  Stock: <strong>{selected.cantidadCajasActual} cajas</strong>
                </span>
              </div>

              <div className="grid sm:grid-cols-3 gap-4">
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">
                    Acidez Dornic (18.00 - 22.00 °D)
                  </label>
                  <input
                    type="number"
                    step="0.01"
                    required
                    value={form.acidezDornic}
                    onChange={(e) => setForm({ ...form, acidezDornic: Number(e.target.value) })}
                    className="w-full px-3 py-2.5 rounded-xl border border-slate-300"
                  />
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">
                    Valor pH (6.50 - 6.80)
                  </label>
                  <input
                    type="number"
                    step="0.01"
                    required
                    value={form.valorPh}
                    onChange={(e) => setForm({ ...form, valorPh: Number(e.target.value) })}
                    className="w-full px-3 py-2.5 rounded-xl border border-slate-300"
                  />
                </div>
                <div>
                  <label className="block text-xs font-bold text-slate-700 mb-1">
                    Petrifilm (UFC/ml &le; 100)
                  </label>
                  <input
                    type="number"
                    required
                    value={form.recuentoPetrifilm}
                    onChange={(e) => setForm({ ...form, recuentoPetrifilm: Number(e.target.value) })}
                    className="w-full px-3 py-2.5 rounded-xl border border-slate-300"
                  />
                </div>
              </div>

              <div className="flex flex-wrap gap-6 pt-1">
                <label className="inline-flex items-center gap-2 text-sm font-medium text-slate-700">
                  <input
                    type="checkbox"
                    checked={form.hermeticidadConforme}
                    onChange={(e) => setForm({ ...form, hermeticidadConforme: e.target.checked })}
                    className="w-4 h-4 rounded text-gloria-blue"
                  />
                  Prueba de Vacio y Hermeticidad Conforme
                </label>
                <label className="inline-flex items-center gap-2 text-sm font-medium text-slate-700">
                  <input
                    type="checkbox"
                    checked={form.aspectoOrganolepticoConforme}
                    onChange={(e) => setForm({ ...form, aspectoOrganolepticoConforme: e.target.checked })}
                    className="w-4 h-4 rounded text-gloria-blue"
                  />
                  Integridad Organoleptica Conforme
                </label>
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Veredicto Tecnico</label>
                <div className="grid grid-cols-2 gap-3">
                  <button
                    type="button"
                    onClick={() => setForm({ ...form, resultadoAptitud: 'APTO_PARA_DONACION' })}
                    className={`py-3 rounded-xl font-bold text-sm border transition ${
                      form.resultadoAptitud === 'APTO_PARA_DONACION'
                        ? 'bg-emerald-600 text-white border-emerald-600'
                        : 'bg-white text-slate-700 border-slate-300'
                    }`}
                  >
                    APTO PARA DONACION
                  </button>
                  <button
                    type="button"
                    onClick={() => setForm({ ...form, resultadoAptitud: 'NO_APTO_MERMA' })}
                    className={`py-3 rounded-xl font-bold text-sm border transition ${
                      form.resultadoAptitud === 'NO_APTO_MERMA'
                        ? 'bg-gloria-red text-white border-gloria-red'
                        : 'bg-white text-slate-700 border-slate-300'
                    }`}
                  >
                    NO APTO - MERMA
                  </button>
                </div>
              </div>

              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Observaciones</label>
                <textarea
                  rows={2}
                  value={form.observaciones}
                  onChange={(e) => setForm({ ...form, observaciones: e.target.value })}
                  className="w-full px-3 py-2 rounded-xl border border-slate-300 text-sm"
                />
              </div>

              <button
                type="submit"
                className="w-full py-3 rounded-xl bg-gloria-blue text-white font-bold hover:bg-gloria-dark transition flex items-center justify-center gap-2"
              >
                <FileBadge className="w-5 h-5" /> Emitir Dictamen con Firma Digital SHA-256
              </button>
            </form>
          )}
        </div>
      </div>

      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="px-5 py-4 border-b border-slate-200 font-bold text-slate-900">
          Historial de Dictamenes Emitidos
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 text-xs uppercase text-slate-600 font-bold">
              <tr>
                <th className="px-4 py-3">Lote</th>
                <th className="px-4 py-3">Acidez / pH / Petrifilm</th>
                <th className="px-4 py-3">Resultado</th>
                <th className="px-4 py-3">Token Firma Digital</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200">
              {dictamenes.map((d) => (
                <tr key={d.idDictamen}>
                  <td className="px-4 py-3">
                    <p className="font-mono font-bold">{d.codigoLote}</p>
                    <p className="text-xs text-slate-500">{d.nombreProducto}</p>
                  </td>
                  <td className="px-4 py-3 text-xs">
                    {d.acidezDornic} °D | pH {d.valorPh} | {d.recuentoPetrifilm} UFC/ml
                  </td>
                  <td className="px-4 py-3">
                    <span
                      className={`px-2.5 py-1 rounded-full text-xs font-bold ${
                        d.resultadoAptitud === 'APTO_PARA_DONACION'
                          ? 'bg-emerald-100 text-emerald-800'
                          : 'bg-red-100 text-red-800'
                      }`}
                    >
                      {d.resultadoAptitud}
                    </span>
                  </td>
                  <td className="px-4 py-3 font-mono text-xs text-slate-500">
                    {d.tokenFirmaDigital?.slice(0, 32)}...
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
