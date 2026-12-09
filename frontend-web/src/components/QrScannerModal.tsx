import React, { useState } from 'react';
import { QrCode, CheckCircle2, AlertTriangle, X } from 'lucide-react';

interface Props {
  expectedPallet: string;
  expectedLote: string;
  isOpen: boolean;
  onClose: () => void;
  onVerified: () => void;
}

export const QrScannerModal: React.FC<Props> = ({
  expectedPallet,
  expectedLote,
  isOpen,
  onClose,
  onVerified,
}) => {
  const [scannedCode, setScannedCode] = useState('');
  const [error, setError] = useState('');

  if (!isOpen) return null;

  const validateCode = (code: string) => {
    const clean = code.trim().toUpperCase();
    if (clean === expectedPallet.toUpperCase() || clean === expectedLote.toUpperCase()) {
      setError('');
      onVerified();
      onClose();
    } else {
      setError(`El codigo "${clean}" no coincide con el pallet ${expectedPallet} (${expectedLote}).`);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/60 p-4">
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-md overflow-hidden border border-slate-200">
        <div className="bg-gloria-blue text-white px-5 py-4 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <QrCode className="w-5 h-5" />
            <h3 className="font-bold">Escaner QR de Pallet en Rampa</h3>
          </div>
          <button onClick={onClose} className="p-1 rounded-lg hover:bg-white/10">
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="p-5 space-y-4">
          <div className="bg-gloria-light border border-blue-200 rounded-xl p-4 text-sm">
            <p className="font-semibold text-gloria-blue">Pallet esperado:</p>
            <p className="font-mono text-base font-bold text-slate-900 mt-1">
              {expectedPallet} / {expectedLote}
            </p>
          </div>

          <div>
            <label className="block text-sm font-semibold text-slate-700 mb-1">
              Lectura de pistola Honeywell / Camara Tablet:
            </label>
            <input
              type="text"
              value={scannedCode}
              onChange={(e) => setScannedCode(e.target.value)}
              placeholder={`Ej. ${expectedPallet}`}
              className="w-full px-4 py-3 rounded-xl border border-slate-300 font-mono text-base focus:outline-none focus:ring-2 focus:ring-gloria-blue"
            />
          </div>

          {error && (
            <div className="flex items-center gap-2 text-sm text-red-700 bg-red-50 border border-red-200 rounded-xl p-3">
              <AlertTriangle className="w-4 h-4 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          <div className="flex flex-col sm:flex-row gap-2 pt-2">
            <button
              type="button"
              onClick={() => validateCode(expectedPallet)}
              className="flex-1 inline-flex items-center justify-center gap-2 px-4 py-3 rounded-xl bg-emerald-600 text-white font-semibold hover:bg-emerald-700"
            >
              <CheckCircle2 className="w-4 h-4" /> Simular Lectura QR OK
            </button>
            <button
              type="button"
              onClick={() => validateCode(scannedCode)}
              className="flex-1 px-4 py-3 rounded-xl bg-gloria-blue text-white font-semibold hover:bg-gloria-dark"
            >
              Validar Codigo
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
