import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Lock, Mail, UserCheck, AlertCircle } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export const LoginPage: React.FC = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await login(email, password);
      navigate('/almacen/semaforo');
    } catch (err: any) {
      setError(err.message || 'Credenciales corporativas invalidas');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-gloria-dark via-gloria-blue to-slate-900 flex items-center justify-center p-4">
      <div className="bg-white rounded-3xl shadow-2xl w-full max-w-4xl grid md:grid-cols-2 overflow-hidden border border-white/10">
        {/* Recuadro izquierdo con la imagen oficial de Leche Gloria */}
        <div className="relative min-h-[280px] md:min-h-[520px] bg-gloria-blue">
          <img
            src="/gloria-lata.jpg"
            alt="Leche Evaporada Entera Gloria"
            className="w-full h-full object-cover object-center"
          />
        </div>

        {/* Formulario de Acceso */}
        <div className="p-8 sm:p-10 flex flex-col justify-center">
          <div className="mb-7">
            <h3 className="text-2xl font-extrabold text-gloria-dark">Acceso Corporativo</h3>
            <p className="text-sm text-slate-500 mt-1">
              Ingrese con su cuenta institucional <span className="font-semibold text-gloria-blue">@gloria.com.pe</span>
            </p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="block text-sm font-semibold text-slate-700 mb-1.5">
                Correo Corporativo
              </label>
              <div className="relative">
                <Mail className="w-4 h-4 text-slate-400 absolute left-3.5 top-3.5" />
                <input
                  type="email"
                  required
                  autoComplete="username"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className="w-full pl-10 pr-4 py-3 rounded-xl border border-slate-300 focus:outline-none focus:ring-2 focus:ring-gloria-blue"
                  placeholder="usuario@gloria.com.pe"
                />
              </div>
            </div>

            <div>
              <label className="block text-sm font-semibold text-slate-700 mb-1.5">
                Contrasena
              </label>
              <div className="relative">
                <Lock className="w-4 h-4 text-slate-400 absolute left-3.5 top-3.5" />
                <input
                  type="password"
                  required
                  autoComplete="current-password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="w-full pl-10 pr-4 py-3 rounded-xl border border-slate-300 focus:outline-none focus:ring-2 focus:ring-gloria-blue"
                  placeholder="••••••••••••"
                />
              </div>
            </div>

            {error && (
              <div className="flex items-center gap-2 text-sm text-red-700 bg-red-50 border border-red-200 rounded-xl p-3">
                <AlertCircle className="w-4 h-4 shrink-0" />
                <span>{error}</span>
              </div>
            )}

            <button
              type="submit"
              disabled={loading}
              className="w-full py-3.5 rounded-xl bg-gloria-red text-white font-bold shadow-lg hover:bg-red-700 transition flex items-center justify-center gap-2 disabled:opacity-50"
            >
              <UserCheck className="w-5 h-5" />
              {loading ? 'Autenticando...' : 'Ingresar al Sistema'}
            </button>
          </form>

          <p className="text-xs text-slate-400 text-center mt-8">
            Leche Gloria S.A. · Planta Industrial Arequipa
          </p>
        </div>
      </div>
    </div>
  );
};
