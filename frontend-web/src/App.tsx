import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { Navbar } from './components/Navbar';
import { LoginPage } from './pages/LoginPage';
import { AlmacenSemaforoPage } from './pages/AlmacenSemaforoPage';
import { LaboratorioCalidadPage } from './pages/LaboratorioCalidadPage';
import { CatalogoSocialPage } from './pages/CatalogoSocialPage';
import { ExpedienteFiscalPage } from './pages/ExpedienteFiscalPage';
import { RampaDespachoPage } from './pages/RampaDespachoPage';
import { AuditoriaLogsPage } from './pages/AuditoriaLogsPage';

const ProtectedLayout: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  return (
    <div className="min-h-screen flex flex-col lg:flex-row bg-slate-100">
      <Navbar />
      <div className="flex-1 min-w-0 flex flex-col">
        <div className="hidden lg:flex h-12 bg-white border-b border-slate-200 px-8 items-center justify-between">
          <div className="flex items-center gap-2 text-xs font-bold text-gloria-blue">
            <span className="w-2.5 h-2.5 rounded-full bg-gloria-red" />
            <span>Sistema de Trazabilidad, Control de Mermas y Redistribucion Solidaria</span>
          </div>
          <span className="text-xs font-semibold px-3 py-1 rounded-full bg-gloria-light text-gloria-blue border border-blue-200">
            Planta Industrial Arequipa · Supabase Cloud
          </span>
        </div>
        <main className="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-6">
          {children}
        </main>
      </div>
    </div>
  );
};

export const App: React.FC = () => {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route
            path="/almacen/semaforo"
            element={
              <ProtectedLayout>
                <AlmacenSemaforoPage />
              </ProtectedLayout>
            }
          />
          <Route
            path="/calidad/inspeccion"
            element={
              <ProtectedLayout>
                <LaboratorioCalidadPage />
              </ProtectedLayout>
            }
          />
          <Route
            path="/rsc/donaciones"
            element={
              <ProtectedLayout>
                <CatalogoSocialPage />
              </ProtectedLayout>
            }
          />
          <Route
            path="/rsc/expediente-fiscal"
            element={
              <ProtectedLayout>
                <ExpedienteFiscalPage />
              </ProtectedLayout>
            }
          />
          <Route
            path="/rampa/despacho"
            element={
              <ProtectedLayout>
                <RampaDespachoPage />
              </ProtectedLayout>
            }
          />
          <Route
            path="/auditoria/logs"
            element={
              <ProtectedLayout>
                <AuditoriaLogsPage />
              </ProtectedLayout>
            }
          />
          <Route path="*" element={<Navigate to="/almacen/semaforo" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
};

export default App;
