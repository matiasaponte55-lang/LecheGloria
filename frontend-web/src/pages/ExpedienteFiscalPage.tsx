import React, { useEffect, useState } from 'react';
import { FileText, Download, QrCode, CheckCircle2, AlertTriangle } from 'lucide-react';
import { QRCodeSVG } from 'qrcode.react';
import jsPDF from 'jspdf';
import { api } from '../services/api';
import { AsignacionDonacion, ExpedienteDonacion } from '../types';

export const ExpedienteFiscalPage: React.FC = () => {
  const [asignaciones, setAsignaciones] = useState<AsignacionDonacion[]>([]);
  const [expedientes, setExpedientes] = useState<ExpedienteDonacion[]>([]);
  const [selectedAsigId, setSelectedAsigId] = useState('');
  const [transporte, setTransporte] = useState({
    rucTransportista: '20456789012',
    transportistaRazonSocial: 'Transportes Termicos del Sur S.A.C.',
    choferNombreCompleto: 'Jorge Luis Puma Quispe',
    choferLicencia: 'Q-29584712',
    placaVehiculo: 'V8A-914',
  });
  const [mensaje, setMensaje] = useState('');
  const [error, setError] = useState('');

  const cargar = async () => {
    try {
      const [asigs, exps] = await Promise.all([api.listarAsignaciones(), api.listarExpedientes()]);
      const reservadas = asigs.filter((a) => a.estadoAsignacion === 'RESERVADO');
      setAsignaciones(reservadas);
      setExpedientes(exps);
      if (reservadas.length > 0) setSelectedAsigId(reservadas[0].idAsignacion);
    } catch (err: any) {
      setError(err.message);
    }
  };

  useEffect(() => {
    cargar();
  }, []);

  const handleGenerar = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedAsigId) return;
    setError('');
    setMensaje('');
    try {
      const exp = await api.generarExpediente({
        idAsignacion: selectedAsigId,
        ...transporte,
      });
      setMensaje(`Expediente ${exp.nroActaDonacion} y Guia ${exp.nroGuiaRemitente} timbrados ante SUNAT.`);
      await cargar();
    } catch (err: any) {
      setError(err.message);
    }
  };

  const descargarPdf = (ex: ExpedienteDonacion) => {
    const doc = new jsPDF();
    doc.setFontSize(14);
    doc.text('LECHE GLORIA S.A. - PLANTA INDUSTRIAL AREQUIPA', 15, 20);
    doc.setFontSize(11);
    doc.text('ACTA DE DONACION Y GUIA DE REMISION ELECTRONICA (LEY N° 30498)', 15, 28);
    doc.line(15, 32, 195, 32);

    doc.setFontSize(10);
    doc.text(`Nro Acta Donacion: ${ex.nroActaDonacion}`, 15, 42);
    doc.text(`Nro Guia Remitente: ${ex.nroGuiaRemitente}`, 15, 49);
    doc.text(`Estado SUNAT / CDR: ${ex.estadoSunat} (${ex.ticketSunatCdr})`, 15, 56);
    doc.text(`Beneficiario MIDIS: ${ex.razonSocialEntidad} (RUC: ${ex.rucEntidad})`, 15, 66);
    doc.text(`Resolucion MIDIS: ${ex.resolucionMidis}`, 15, 73);
    doc.text(`Producto: ${ex.nombreProducto}`, 15, 83);
    doc.text(`Lote / Pallet: ${ex.codigoLote} / ${ex.palletNro}`, 15, 90);
    doc.text(`Cantidad Donada: ${ex.cantidadCajasAsignadas} cajas`, 15, 97);
    doc.text(`Valorizado Costo Produccion: S/ ${ex.valorTotalCosto.toFixed(2)}`, 15, 104);
    doc.text(`Transportista: ${ex.transportistaRazonSocial} (Placa: ${ex.placaVehiculo})`, 15, 114);
    doc.text(`Chofer: ${ex.choferNombreCompleto} - Licencia: ${ex.choferLicencia}`, 15, 121);
    doc.text(`Cadena QR Fiscal: ${ex.codigoQrFiscal}`, 15, 134);
    doc.text(`Hash SHA-256: ${ex.hashCertificadoSunat}`, 15, 142, { maxWidth: 180 });
    doc.save(`${ex.nroActaDonacion}.pdf`);
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-extrabold text-slate-900">
          Modulo Fiscal y Expediente SUNAT (Ley N.° 30498)
        </h2>
        <p className="text-sm text-slate-600">
          Generacion del Acta valorizada al costo de produccion y Guia de Remision Electronica con QR fiscal y CDR.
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

      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm p-6">
        <h3 className="font-bold text-lg text-slate-900 mb-4 flex items-center gap-2">
          <FileText className="w-5 h-5 text-gloria-blue" /> Emitir Expediente y Timbrar Guia SUNAT
        </h3>
        {asignaciones.length === 0 ? (
          <p className="text-sm text-slate-500 p-4 bg-slate-50 rounded-xl">
            No hay asignaciones en estado RESERVADO pendientes de formalizacion fiscal.
          </p>
        ) : (
          <form onSubmit={handleGenerar} className="space-y-4">
            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">Asignacion Reservada</label>
              <select
                value={selectedAsigId}
                onChange={(e) => setSelectedAsigId(e.target.value)}
                className="w-full px-3 py-2.5 rounded-xl border border-slate-300 text-sm"
              >
                {asignaciones.map((a) => (
                  <option key={a.idAsignacion} value={a.idAsignacion}>
                    {a.codigoLote} · {a.cantidadCajasAsignadas} cajas → {a.razonSocialEntidad}
                  </option>
                ))}
              </select>
            </div>

            <div className="grid sm:grid-cols-3 gap-4">
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">RUC Transportista</label>
                <input
                  required
                  value={transporte.rucTransportista}
                  onChange={(e) => setTransporte({ ...transporte, rucTransportista: e.target.value })}
                  className="w-full px-3 py-2.5 rounded-xl border border-slate-300 text-sm"
                />
              </div>
              <div className="sm:col-span-2">
                <label className="block text-xs font-bold text-slate-700 mb-1">Razon Social Transportista</label>
                <input
                  required
                  value={transporte.transportistaRazonSocial}
                  onChange={(e) => setTransporte({ ...transporte, transportistaRazonSocial: e.target.value })}
                  className="w-full px-3 py-2.5 rounded-xl border border-slate-300 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Nombre del Chofer</label>
                <input
                  required
                  value={transporte.choferNombreCompleto}
                  onChange={(e) => setTransporte({ ...transporte, choferNombreCompleto: e.target.value })}
                  className="w-full px-3 py-2.5 rounded-xl border border-slate-300 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Licencia / Brevete</label>
                <input
                  required
                  value={transporte.choferLicencia}
                  onChange={(e) => setTransporte({ ...transporte, choferLicencia: e.target.value })}
                  className="w-full px-3 py-2.5 rounded-xl border border-slate-300 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-700 mb-1">Placa Furgon</label>
                <input
                  required
                  value={transporte.placaVehiculo}
                  onChange={(e) => setTransporte({ ...transporte, placaVehiculo: e.target.value })}
                  className="w-full px-3 py-2.5 rounded-xl border border-slate-300 text-sm"
                />
              </div>
            </div>

            <button
              type="submit"
              className="px-6 py-3 rounded-xl bg-gloria-blue text-white font-bold hover:bg-gloria-dark transition"
            >
              Generar Acta Ley 30498 y Timbrar Guia SUNAT
            </button>
          </form>
        )}
      </div>

      <div className="grid md:grid-cols-2 gap-4">
        {expedientes.map((ex) => (
          <div key={ex.idExpediente} className="bg-white rounded-2xl border border-slate-200 shadow-sm p-5 flex gap-4">
            <div className="p-2 bg-slate-50 border border-slate-200 rounded-xl h-fit">
              <QRCodeSVG value={ex.codigoQrFiscal || ex.nroActaDonacion} size={96} />
            </div>
            <div className="flex-1 min-w-0 space-y-1">
              <div className="flex items-center justify-between gap-2">
                <span className="font-mono font-bold text-sm text-gloria-blue truncate">
                  {ex.nroActaDonacion}
                </span>
                <span className="px-2 py-0.5 rounded-full text-[11px] font-bold bg-emerald-100 text-emerald-800">
                  {ex.estadoExpediente}
                </span>
              </div>
              <p className="text-xs font-semibold text-slate-800">{ex.razonSocialEntidad}</p>
              <p className="text-xs text-slate-500">
                Guia: <strong className="font-mono">{ex.nroGuiaRemitente}</strong> · CDR: {ex.ticketSunatCdr}
              </p>
              <p className="text-xs text-slate-600">
                {ex.codigoLote} ({ex.cantidadCajasAsignadas} cajas) · Valorizado: <strong>S/ {ex.valorTotalCosto.toFixed(2)}</strong>
              </p>
              <div className="pt-2 flex gap-2">
                <button
                  onClick={() => descargarPdf(ex)}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-gloria-red text-white text-xs font-bold hover:bg-red-700"
                >
                  <Download className="w-3.5 h-3.5" /> Descargar PDF SUNAT
                </button>
                <span className="inline-flex items-center gap-1 text-[11px] text-slate-500">
                  <QrCode className="w-3.5 h-3.5" /> QR Fiscal Activo
                </span>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};
