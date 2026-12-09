import React, { useEffect, useState } from 'react';
import { RefreshCw, ShieldAlert, Plus, Package, CheckCircle2, AlertTriangle, X } from 'lucide-react';
import { api } from '../services/api';
import { LoteProducto, Producto } from '../types';
import { SemaforoBadge } from '../components/SemaforoBadge';

export const AlmacenSemaforoPage: React.FC = () => {
  const [lotes, setLotes] = useState<LoteProducto[]>([]);
  const [productos, setProductos] = useState<Producto[]>([]);
  const [loading, setLoading] = useState(true);
  const [mensaje, setMensaje] = useState('');
  const [error, setError] = useState('');
  const [filtroColor, setFiltroColor] = useState<string>('TODOS');
  const [showModal, setShowModal] = useState(false);

  const [nuevoLote, setNuevoLote] = useState({
    idProducto: '',
    codigoLote: '',
    fechaFabricacion: '',
    fechaVencimiento: '',
    cantidadCajasInicial: 200,
    palletNro: '',
    ubicacionRack: 'NAVE_B-P04-N1',
    costoUnitarioProduccion: 110.0,
  });

  const cargarDatos = async () => {
    setLoading(true);
    setError('');
    try {
      const [lotesData, prodData] = await Promise.all([api.listarLotes(), api.listarProductos()]);
      setLotes(lotesData);
      setProductos(prodData);
      if (prodData.length > 0 && !nuevoLote.idProducto) {
        setNuevoLote((prev) => ({ ...prev, idProducto: prodData[0].idProducto }));
      }
    } catch (err: any) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargarDatos();
  }, []);

  const handleSemaforizar = async () => {
    setError('');
    setMensaje('');
    try {
      const res = await api.ejecutarSemaforizacion();
      setLotes(res);
      setMensaje('Semaforizacion ejecutada: lotes <= 30 dias bloqueados en cuarentena y tickets enviados a Laboratorio.');
    } catch (err: any) {
      setError(err.message);
    }
  };

  const handleCuarentenaManual = async (idLote: string, codigoLote: string) => {
    setError('');
    setMensaje('');
    try {
      await api.enviarACuarentena(idLote, `Retencion preventiva manual del lote ${codigoLote}`);
      setMensaje(`Lote ${codigoLote} enviado a cuarentena preventiva y notificado a Laboratorio.`);
      await cargarDatos();
    } catch (err: any) {
      setError(err.message);
    }
  };

  const handleCrearLote = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      await api.crearLote(nuevoLote);
      setShowModal(false);
      setMensaje(`Lote ${nuevoLote.codigoLote} registrado en rack ${nuevoLote.ubicacionRack}.`);
      await cargarDatos();
    } catch (err: any) {
      setError(err.message);
    }
  };

  const activos = lotes.filter((l) => l.cantidadCajasActual > 0);
  const cajasVerde = activos.filter((l) => l.colorSemaforo === 'VERDE').reduce((a, b) => a + b.cantidadCajasActual, 0);
  const cajasAmarillo = activos.filter((l) => l.colorSemaforo === 'AMARILLO').reduce((a, b) => a + b.cantidadCajasActual, 0);
  const cajasRojo = activos.filter((l) => l.colorSemaforo === 'ROJO').reduce((a, b) => a + b.cantidadCajasActual, 0);

  const lotesFiltrados =
    filtroColor === 'TODOS' ? lotes : lotes.filter((l) => l.colorSemaforo === filtroColor);

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-extrabold text-slate-900">
            Almacen Central y Semaforizacion Preventiva
          </h2>
          <p className="text-sm text-slate-600">
            Monitoreo en tiempo real de pallets en Planta Arequipa (reglas &gt;60d Verde, 31-60d Amarillo, &le;30d Rojo).
          </p>
        </div>
        <div className="flex flex-wrap gap-2">
          <button
            onClick={() => setShowModal(true)}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-white border border-slate-300 text-slate-800 font-semibold hover:bg-slate-50 shadow-sm"
          >
            <Plus className="w-4 h-4" /> Nuevo Lote
          </button>
          <button
            onClick={handleSemaforizar}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-gloria-blue text-white font-semibold hover:bg-gloria-dark shadow"
          >
            <RefreshCw className="w-4 h-4" /> Ejecutar Semaforo y Bloqueos
          </button>
        </div>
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

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="bg-white rounded-2xl p-5 border border-slate-200 border-l-4 border-l-gloria-blue shadow-sm">
          <div className="flex items-center justify-between text-gloria-blue text-xs font-bold uppercase">
            <span>Lotes en Custodia</span>
            <Package className="w-5 h-5 text-gloria-blue" />
          </div>
          <p className="text-3xl font-extrabold text-gloria-dark mt-2">{activos.length}</p>
          <p className="text-xs text-slate-500 mt-1">Pallets con saldo fisico &gt; 0</p>
        </div>

        <div className="bg-emerald-50 rounded-2xl p-5 border border-emerald-200 shadow-sm">
          <p className="text-xs font-bold uppercase text-emerald-700">Semaforo Verde (&gt;60d)</p>
          <p className="text-3xl font-extrabold text-emerald-900 mt-2">{cajasVerde}</p>
          <p className="text-xs text-emerald-700 mt-1">Cajas aptas para venta ordinaria</p>
        </div>

        <div className="bg-amber-50 rounded-2xl p-5 border border-amber-200 shadow-sm">
          <p className="text-xs font-bold uppercase text-amber-700">Semaforo Amarillo (31-60d)</p>
          <p className="text-3xl font-extrabold text-amber-900 mt-2">{cajasAmarillo}</p>
          <p className="text-xs text-amber-700 mt-1">Prioridad de despacho comercial</p>
        </div>

        <div className="bg-red-50 rounded-2xl p-5 border border-red-200 shadow-sm">
          <p className="text-xs font-bold uppercase text-red-700">Semaforo Rojo (&le;30d)</p>
          <p className="text-3xl font-extrabold text-red-900 mt-2">{cajasRojo}</p>
          <p className="text-xs text-red-700 mt-1">Bloqueo comercial y cuarentena</p>
        </div>
      </div>

      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="px-5 py-4 border-b border-slate-200 flex flex-wrap items-center justify-between gap-3">
          <h3 className="font-bold text-slate-900">Inventario de Lotes en Racks</h3>
          <div className="flex gap-1.5">
            {['TODOS', 'VERDE', 'AMARILLO', 'ROJO'].map((f) => (
              <button
                key={f}
                onClick={() => setFiltroColor(f)}
                className={`px-3 py-1.5 rounded-xl text-xs font-bold transition ${
                  filtroColor === f
                    ? 'bg-gloria-blue text-white'
                    : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
                }`}
              >
                {f}
              </button>
            ))}
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 text-slate-600 text-xs uppercase font-bold">
              <tr>
                <th className="px-4 py-3">Lote / Pallet</th>
                <th className="px-4 py-3">SKU / Producto</th>
                <th className="px-4 py-3">Ubicacion Rack</th>
                <th className="px-4 py-3">Cajas</th>
                <th className="px-4 py-3">Vencimiento</th>
                <th className="px-4 py-3">Semaforo</th>
                <th className="px-4 py-3">Estado</th>
                <th className="px-4 py-3 text-right">Acciones</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200">
              {loading ? (
                <tr>
                  <td colSpan={8} className="px-4 py-8 text-center text-slate-500">
                    Consultando inventario en Supabase...
                  </td>
                </tr>
              ) : (
                lotesFiltrados.map((l) => (
                  <tr key={l.idLote} className="hover:bg-slate-50">
                    <td className="px-4 py-3">
                      <p className="font-bold text-slate-900 font-mono">{l.codigoLote}</p>
                      <p className="text-xs text-slate-500">{l.palletNro}</p>
                    </td>
                    <td className="px-4 py-3">
                      <p className="font-semibold text-slate-800">{l.nombreProducto}</p>
                      <p className="text-xs text-slate-500">{l.codigoSku}</p>
                    </td>
                    <td className="px-4 py-3 font-mono text-xs text-slate-700">{l.ubicacionRack}</td>
                    <td className="px-4 py-3 font-bold">
                      {l.cantidadCajasActual} / {l.cantidadCajasInicial}
                    </td>
                    <td className="px-4 py-3 text-xs font-medium">{l.fechaVencimiento}</td>
                    <td className="px-4 py-3">
                      <SemaforoBadge color={l.colorSemaforo} diasRestantes={l.diasRestantes} />
                    </td>
                    <td className="px-4 py-3">
                      <span className="inline-block px-2.5 py-1 rounded-lg text-xs font-bold bg-slate-100 text-slate-800">
                        {l.estadoLote}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-right">
                      {l.estadoLote === 'DISPONIBLE_COMERCIAL' && (
                        <button
                          onClick={() => handleCuarentenaManual(l.idLote, l.codigoLote)}
                          className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-gloria-red text-white text-xs font-bold hover:bg-red-700"
                        >
                          <ShieldAlert className="w-3.5 h-3.5" /> Cuarentena
                        </button>
                      )}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {showModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/60 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-lg overflow-hidden">
            <div className="bg-gloria-blue text-white px-5 py-4 flex items-center justify-between">
              <h3 className="font-bold">Registrar Nuevo Lote en Almacen</h3>
              <button onClick={() => setShowModal(false)}>
                <X className="w-5 h-5" />
              </button>
            </div>
            <form onSubmit={handleCrearLote} className="p-5 space-y-3 text-sm">
              <div>
                <label className="block font-semibold mb-1">Producto</label>
                <select
                  value={nuevoLote.idProducto}
                  onChange={(e) => setNuevoLote({ ...nuevoLote, idProducto: e.target.value })}
                  className="w-full px-3 py-2 rounded-xl border border-slate-300"
                >
                  {productos.map((p) => (
                    <option key={p.idProducto} value={p.idProducto}>
                      {p.nombreComercial} ({p.codigoSku})
                    </option>
                  ))}
                </select>
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block font-semibold mb-1">Codigo de Lote</label>
                  <input
                    required
                    placeholder="LOTE-EVA-2026-999"
                    value={nuevoLote.codigoLote}
                    onChange={(e) => setNuevoLote({ ...nuevoLote, codigoLote: e.target.value })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300"
                  />
                </div>
                <div>
                  <label className="block font-semibold mb-1">Nro Pallet</label>
                  <input
                    required
                    placeholder="PLT-999-AQP"
                    value={nuevoLote.palletNro}
                    onChange={(e) => setNuevoLote({ ...nuevoLote, palletNro: e.target.value })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300"
                  />
                </div>
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block font-semibold mb-1">Fecha Fabricacion</label>
                  <input
                    type="date"
                    required
                    value={nuevoLote.fechaFabricacion}
                    onChange={(e) => setNuevoLote({ ...nuevoLote, fechaFabricacion: e.target.value })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300"
                  />
                </div>
                <div>
                  <label className="block font-semibold mb-1">Fecha Vencimiento</label>
                  <input
                    type="date"
                    required
                    value={nuevoLote.fechaVencimiento}
                    onChange={(e) => setNuevoLote({ ...nuevoLote, fechaVencimiento: e.target.value })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300"
                  />
                </div>
              </div>
              <div className="grid grid-cols-3 gap-3">
                <div>
                  <label className="block font-semibold mb-1">Cajas</label>
                  <input
                    type="number"
                    min={1}
                    required
                    value={nuevoLote.cantidadCajasInicial}
                    onChange={(e) => setNuevoLote({ ...nuevoLote, cantidadCajasInicial: Number(e.target.value) })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300"
                  />
                </div>
                <div>
                  <label className="block font-semibold mb-1">Rack</label>
                  <input
                    required
                    value={nuevoLote.ubicacionRack}
                    onChange={(e) => setNuevoLote({ ...nuevoLote, ubicacionRack: e.target.value })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300"
                  />
                </div>
                <div>
                  <label className="block font-semibold mb-1">Costo Unit. (S/)</label>
                  <input
                    type="number"
                    step="0.01"
                    min={1}
                    required
                    value={nuevoLote.costoUnitarioProduccion}
                    onChange={(e) => setNuevoLote({ ...nuevoLote, costoUnitarioProduccion: Number(e.target.value) })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300"
                  />
                </div>
              </div>
              <div className="flex justify-end gap-2 pt-2">
                <button
                  type="button"
                  onClick={() => setShowModal(false)}
                  className="px-4 py-2 rounded-xl border border-slate-300"
                >
                  Cancelar
                </button>
                <button
                  type="submit"
                  className="px-5 py-2 rounded-xl bg-gloria-blue text-white font-bold"
                >
                  Guardar Lote
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
