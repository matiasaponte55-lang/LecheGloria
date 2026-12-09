import React, { useEffect, useState } from 'react';
import { QrCode, PenTool, AlertOctagon, CheckCircle2, AlertTriangle, Truck } from 'lucide-react';
import { api } from '../services/api';
import { ExpedienteDonacion, IncidenciaMerma } from '../types';
import { QrScannerModal } from '../components/QrScannerModal';
import { SignatureCanvasModal } from '../components/SignatureCanvasModal';

export const RampaDespachoPage: React.FC = () => {
  const [ordenes, setOrdenes] = useState<ExpedienteDonacion[]>([]);
  const [selected, setSelected] = useState<ExpedienteDonacion | null>(null);
  const [qrValidado, setQrValidado] = useState(false);
  const [showQrModal, setShowQrModal] = useState(false);

  const [firmaOperador, setFirmaOperador] = useState('');
  const [firmaTransportista, setFirmaTransportista] = useState('');
  const [firmaReceptor, setFirmaReceptor] = useState('');
  const [activeSigner, setActiveSigner] = useState<'OPERADOR' | 'TRANSPORTISTA' | 'RECEPTOR' | null>(null);

  const [conIncidencia, setConIncidencia] = useState(false);
  const [incidencia, setIncidencia] = useState<IncidenciaMerma>({
    cantidadCajasDanadas: 1,
    tipoDano: 'EMPAQUE_ABOLLADO',
    justificacionTecnica: '',
  });

  const [mensaje, setMensaje] = useState('');
  const [error, setError] = useState('');

  const cargar = async () => {
    try {
      const data = await api.listarOrdenesRampa();
      setOrdenes(data);
      const pendiente = data.find((d) => d.estadoExpediente !== 'CERRADO_CON_FIRMAS') || null;
      setSelected(pendiente);
      setQrValidado(false);
      setFirmaOperador('');
      setFirmaTransportista('');
      setFirmaReceptor('');
    } catch (err: any) {
      setError(err.message);
    }
  };

  useEffect(() => {
    cargar();
  }, []);

  const handleConfirmarDespacho = async () => {
    if (!selected) return;
    setError('');
    setMensaje('');
    try {
      const res = await api.confirmarEntregaRampa({
        idExpediente: selected.idExpediente,
        firmaOperadorBase64: firmaOperador,
        firmaTransportistaBase64: firmaTransportista,
        firmaReceptorBase64: firmaReceptor,
        incidencias: conIncidencia && incidencia.justificacionTecnica.trim() ? [incidencia] : [],
      });
      setMensaje(`${res.mensaje} (Acta: ${res.idActa})`);
      await cargar();
    } catch (err: any) {
      setError(err.message);
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-extrabold text-slate-900">
          Rampa de Despacho y Firma Tripartita (Modo Tablet)
        </h2>
        <p className="text-sm text-slate-600">
          Escaneo QR de pallet, captura tactil de 3 firmas electronicas y descargo automatico de inventario en Supabase.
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
        <div className="lg:col-span-4 bg-white rounded-2xl border border-slate-200 shadow-sm p-5 space-y-3">
          <h3 className="font-bold text-slate-900 flex items-center gap-2">
            <Truck className="w-5 h-5 text-gloria-blue" /> Ordenes en Muelle
          </h3>
          {ordenes.length === 0 ? (
            <p className="text-sm text-slate-500">No hay expedientes listos para rampa.</p>
          ) : (
            <div className="space-y-2.5">
              {ordenes.map((o) => (
                <button
                  key={o.idExpediente}
                  onClick={() => {
                    if (o.estadoExpediente !== 'CERRADO_CON_FIRMAS') {
                      setSelected(o);
                      setQrValidado(false);
                    }
                  }}
                  className={`w-full text-left p-4 rounded-2xl border transition ${
                    selected?.idExpediente === o.idExpediente
                      ? 'border-gloria-blue bg-gloria-light'
                      : 'border-slate-200 hover:bg-slate-50'
                  }`}
                >
                  <div className="flex justify-between items-center gap-2">
                    <span className="font-mono font-bold text-xs text-slate-900">{o.nroGuiaRemitente}</span>
                    <span
                      className={`px-2 py-0.5 rounded-full text-[10px] font-bold ${
                        o.estadoExpediente === 'CERRADO_CON_FIRMAS'
                          ? 'bg-emerald-100 text-emerald-800'
                          : 'bg-amber-100 text-amber-800'
                      }`}
                    >
                      {o.estadoExpediente}
                    </span>
                  </div>
                  <p className="text-xs font-bold text-slate-800 mt-1">{o.razonSocialEntidad}</p>
                  <p className="text-xs text-slate-500">
                    Pallet: {o.palletNro} · {o.cantidadCajasAsignadas} cajas
                  </p>
                </button>
              ))}
            </div>
          )}
        </div>

        <div className="lg:col-span-8 bg-white rounded-2xl border border-slate-200 shadow-sm p-6 space-y-6">
          {!selected ? (
            <div className="p-10 text-center text-slate-500 bg-slate-50 rounded-2xl">
              Seleccione un expediente timbrado para iniciar el despacho fisico en rampa.
            </div>
          ) : (
            <>
              <div className="p-4 rounded-2xl bg-slate-50 border border-slate-200 flex flex-wrap items-center justify-between gap-4">
                <div>
                  <p className="text-xs text-slate-500 font-bold uppercase">Orden Seleccionada</p>
                  <p className="text-lg font-extrabold text-slate-900">
                    {selected.palletNro} · {selected.codigoLote}
                  </p>
                  <p className="text-xs text-slate-600">
                    {selected.razonSocialEntidad} · Placa: {selected.placaVehiculo} · {selected.cantidadCajasAsignadas} cajas
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => setShowQrModal(true)}
                  className={`inline-flex items-center gap-2 px-5 py-3.5 rounded-2xl font-bold text-sm shadow ${
                    qrValidado
                      ? 'bg-emerald-600 text-white'
                      : 'bg-gloria-blue text-white hover:bg-gloria-dark'
                  }`}
                >
                  <QrCode className="w-5 h-5" />
                  {qrValidado ? 'Pallet QR Validado' : 'Escanear QR Pallet'}
                </button>
              </div>

              <div>
                <h4 className="font-bold text-slate-900 mb-3">
                  Captura Tactil de Firma Tripartita (Obligatoria)
                </h4>
                <div className="grid sm:grid-cols-3 gap-4">
                  {[
                    { key: 'OPERADOR' as const, label: '1. Operador Gloria', val: firmaOperador },
                    { key: 'TRANSPORTISTA' as const, label: '2. Transportista', val: firmaTransportista },
                    { key: 'RECEPTOR' as const, label: '3. Receptor MIDIS', val: firmaReceptor },
                  ].map((item) => (
                    <div
                      key={item.key}
                      className="border-2 border-dashed border-slate-300 rounded-2xl p-4 flex flex-col items-center justify-between gap-3 bg-slate-50"
                    >
                      <p className="text-xs font-bold text-slate-700 text-center">{item.label}</p>
                      {item.val ? (
                        <img src={item.val} alt={item.label} className="h-20 object-contain bg-white rounded-xl p-1 border" />
                      ) : (
                        <div className="h-20 flex items-center justify-center text-xs text-slate-400">
                          Sin firma
                        </div>
                      )}
                      <button
                        type="button"
                        onClick={() => setActiveSigner(item.key)}
                        className="w-full inline-flex items-center justify-center gap-1.5 px-3 py-2.5 rounded-xl bg-white border border-slate-300 text-xs font-bold hover:bg-slate-100"
                      >
                        <PenTool className="w-4 h-4" /> Firmar
                      </button>
                    </div>
                  ))}
                </div>
              </div>

              <div className="border border-slate-200 rounded-2xl p-4 space-y-3">
                <label className="inline-flex items-center gap-2 text-sm font-bold text-slate-800 cursor-pointer">
                  <input
                    type="checkbox"
                    checked={conIncidencia}
                    onChange={(e) => setConIncidencia(e.target.checked)}
                    className="w-4 h-4"
                  />
                  <AlertOctagon className="w-4 h-4 text-amber-600" />
                  Registrar incidencia por rotura / empaque danado durante la estiba
                </label>

                {conIncidencia && (
                  <div className="grid sm:grid-cols-3 gap-3 pt-2">
                    <div>
                      <label className="block text-xs font-bold mb-1">Cajas Danadas</label>
                      <input
                        type="number"
                        min={1}
                        value={incidencia.cantidadCajasDanadas}
                        onChange={(e) =>
                          setIncidencia({ ...incidencia, cantidadCajasDanadas: Number(e.target.value) })
                        }
                        className="w-full px-3 py-2 rounded-xl border border-slate-300 text-sm"
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-bold mb-1">Tipo de Dano</label>
                      <select
                        value={incidencia.tipoDano}
                        onChange={(e) =>
                          setIncidencia({
                            ...incidencia,
                            tipoDano: e.target.value as IncidenciaMerma['tipoDano'],
                          })
                        }
                        className="w-full px-3 py-2 rounded-xl border border-slate-300 text-sm"
                      >
                        <option value="EMPAQUE_ABOLLADO">EMPAQUE_ABOLLADO</option>
                        <option value="FILM_ROTO">FILM_ROTO</option>
                        <option value="FUGA_PRODUCTO">FUGA_PRODUCTO</option>
                        <option value="OTRO">OTRO</option>
                      </select>
                    </div>
                    <div>
                      <label className="block text-xs font-bold mb-1">Justificacion</label>
                      <input
                        placeholder="Detalle de estiba"
                        value={incidencia.justificacionTecnica}
                        onChange={(e) =>
                          setIncidencia({ ...incidencia, justificacionTecnica: e.target.value })
                        }
                        className="w-full px-3 py-2 rounded-xl border border-slate-300 text-sm"
                      />
                    </div>
                  </div>
                )}
              </div>

              <button
                type="button"
                disabled={!qrValidado || !firmaOperador || !firmaTransportista || !firmaReceptor}
                onClick={handleConfirmarDespacho}
                className="w-full py-4 rounded-2xl bg-emerald-600 text-white font-extrabold text-base shadow-lg hover:bg-emerald-700 disabled:opacity-40 transition"
              >
                Confirmar Entrega y Descargar Inventario (Saldo = 0)
              </button>
            </>
          )}
        </div>
      </div>

      {selected && (
        <QrScannerModal
          expectedPallet={selected.palletNro}
          expectedLote={selected.codigoLote}
          isOpen={showQrModal}
          onClose={() => setShowQrModal(false)}
          onVerified={() => setQrValidado(true)}
        />
      )}

      <SignatureCanvasModal
        title={
          activeSigner === 'OPERADOR'
            ? 'Firma Operador de Almacen Gloria'
            : activeSigner === 'TRANSPORTISTA'
            ? 'Firma Conductor del Furgon'
            : 'Firma Representante Entidad Benefica'
        }
        isOpen={activeSigner !== null}
        onClose={() => setActiveSigner(null)}
        onSave={(base64) => {
          if (activeSigner === 'OPERADOR') setFirmaOperador(base64);
          if (activeSigner === 'TRANSPORTISTA') setFirmaTransportista(base64);
          if (activeSigner === 'RECEPTOR') setFirmaReceptor(base64);
        }}
      />
    </div>
  );
};
