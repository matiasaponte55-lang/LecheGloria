import React, { useState } from 'react';
import { NavLink } from 'react-router-dom';
import {
  Activity,
  FlaskConical,
  HeartHandshake,
  FileText,
  Truck,
  ShieldCheck,
  LogOut,
  Menu,
  X,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const navItems = [
  { to: '/almacen/semaforo', label: 'Almacen y Semaforo', icon: Activity },
  { to: '/calidad/inspeccion', label: 'Laboratorio Calidad', icon: FlaskConical },
  { to: '/rsc/donaciones', label: 'RSC y Matching MIDIS', icon: HeartHandshake },
  { to: '/rsc/expediente-fiscal', label: 'Expediente SUNAT', icon: FileText },
  { to: '/rampa/despacho', label: 'Rampa Despacho (Tablet)', icon: Truck },
  { to: '/auditoria/logs', label: 'Auditoria Inmutable', icon: ShieldCheck },
];

export const Navbar: React.FC = () => {
  const { user, logout } = useAuth();
  const [mobileOpen, setMobileOpen] = useState(false);

  const SidebarContent = (
    <div className="flex flex-col h-full bg-gradient-to-b from-gloria-dark via-gloria-blue to-[#004A8F] text-white">
      {/* Franja superior tricolor Gloria */}
      <div className="h-1.5 w-full flex shrink-0">
        <div className="flex-1 bg-gloria-red" />
        <div className="w-20 bg-gloria-gold" />
        <div className="w-10 bg-white" />
      </div>

      {/* Marca Institucional */}
      <div className="px-5 py-6 border-b border-white/15 flex items-center gap-3.5">
        <div className="bg-white p-1.5 rounded-2xl shadow-lg ring-2 ring-gloria-gold shrink-0">
          <img
            src="/gloria-logo.jpg"
            alt="Logo Leche Gloria"
            className="w-11 h-11 object-contain rounded-xl"
          />
        </div>
        <div className="min-w-0">
          <h1 className="font-extrabold text-base tracking-wide leading-tight text-white">
            LECHE GLORIA S.A.
          </h1>
          <p className="text-xs text-gloria-gold font-semibold mt-0.5 truncate">
            Planta Industrial Arequipa
          </p>
          <p className="text-[11px] text-blue-200 leading-tight">
            Trazabilidad · Ley N.° 30498
          </p>
        </div>
      </div>

      {/* Menu Vertical */}
      <div className="px-3 py-5 flex-1 overflow-y-auto space-y-1.5">
        <p className="px-3 pb-2 text-[10px] font-bold uppercase tracking-widest text-blue-200/80">
          Modulos Operativos
        </p>
        {navItems.map((item) => {
          const Icon = item.icon;
          return (
            <NavLink
              key={item.to}
              to={item.to}
              onClick={() => setMobileOpen(false)}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3.5 py-3 rounded-xl text-sm font-semibold transition-all border-l-4 ${
                  isActive
                    ? 'bg-white text-gloria-blue border-gloria-red shadow-md'
                    : 'text-blue-100 border-transparent hover:bg-white/10 hover:text-white'
                }`
              }
            >
              <Icon className="w-5 h-5 shrink-0" />
              <span className="truncate">{item.label}</span>
            </NavLink>
          );
        })}
      </div>

      {/* Perfil RBAC y Cerrar Sesion */}
      <div className="p-4 border-t border-white/15 bg-gloria-dark/50 space-y-3">
        {user && (
          <div className="flex items-start justify-between gap-2">
            <div className="min-w-0">
              <p className="text-sm font-bold text-white truncate">{user.nombreCompleto}</p>
              <p className="text-[11px] text-blue-200 truncate">{user.area}</p>
              <span className="inline-block mt-1.5 text-[10px] font-extrabold px-2.5 py-0.5 rounded-full bg-gloria-red text-white tracking-wide">
                {user.rol}
              </span>
            </div>
          </div>
        )}
        <button
          onClick={logout}
          className="w-full inline-flex items-center justify-center gap-2 px-3 py-2.5 rounded-xl bg-white/10 hover:bg-gloria-red text-white text-xs font-bold transition"
        >
          <LogOut className="w-4 h-4" />
          Cerrar Sesion
        </button>
      </div>
    </div>
  );

  return (
    <>
      {/* Barra superior solo para movil/tablet pequena */}
      <header className="lg:hidden bg-gloria-blue text-white shadow-md sticky top-0 z-40 border-b-2 border-gloria-red">
        <div className="px-4 h-14 flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <div className="bg-white p-1 rounded-xl ring-1 ring-gloria-gold">
              <img
                src="/gloria-logo.jpg"
                alt="Logo Leche Gloria"
                className="w-8 h-8 object-contain rounded-lg"
              />
            </div>
            <div>
              <span className="font-extrabold text-sm tracking-wide">LECHE GLORIA S.A.</span>
              <span className="block text-[10px] text-gloria-gold font-semibold leading-none">
                Planta Arequipa · Ley 30498
              </span>
            </div>
          </div>
          <button
            onClick={() => setMobileOpen(!mobileOpen)}
            className="p-2 rounded-xl bg-white/10 hover:bg-white/20"
            aria-label="Abrir menu"
          >
            {mobileOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
          </button>
        </div>
      </header>

      {/* Drawer movil */}
      {mobileOpen && (
        <div className="lg:hidden fixed inset-0 z-50 flex">
          <div className="w-72 max-w-[85vw] h-full shadow-2xl">{SidebarContent}</div>
          <div
            className="flex-1 bg-slate-900/60"
            onClick={() => setMobileOpen(false)}
          />
        </div>
      )}

      {/* Sidebar fija en desktop */}
      <aside className="hidden lg:block w-72 shrink-0 sticky top-0 h-screen shadow-xl z-30">
        {SidebarContent}
      </aside>
    </>
  );
};
