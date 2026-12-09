# Sistema Web de Trazabilidad, Control de Mermas y Redistribucion Solidaria
**Cliente:** Leche Gloria S.A. — Planta Industrial Arequipa (Majes / Arequipa)  
**Normativa:** Ley Peruana N.° 30498 (SUNAT / MIDIS / DIGESA)

## Estructura del Proyecto
- `backend-java/`: Backend en Java 17 + Spring Boot 3 (Capas + MVC + DAO con `PreparedStatement` + Spring Security JWT).
- `frontend-web/`: Frontend SPA en React + TypeScript + Tailwind CSS + Lucide Icons + QR + Canvas Firma + jsPDF.

## Ejecucion Rapida

### 1. Backend Spring Boot 3 (Puerto 8081)
```powershell
cd backend-java
mvn spring-boot:run
```

### 2. Frontend React + Vite (Puerto 5175)
```powershell
cd frontend-web
npm install
npm run dev
```
Abrir en el navegador: `http://localhost:5175`

## Credenciales Corporativas Demo (RBAC)
Contrasena para todos los perfiles: `Gloria2026!`
- `jefe.almacen@gloria.com.pe` (`JEFE_ALMACEN`)
- `operador.rampa@gloria.com.pe` (`OPERADOR_ALMACEN`)
- `analista.calidad@gloria.com.pe` (`ANALISTA_CALIDAD`)
- `coordinador.rsc@gloria.com.pe` (`COORDINADOR_RSC`)
- `auditor.ti@gloria.com.pe` (`AUDITOR_TI`)
