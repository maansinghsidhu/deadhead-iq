# DeadheadIQ — Terminal de Cálculo de RPM por Milla y Despacho IFTA

**Conozca su RPM real en vacío antes de aceptar la carga.**

DeadheadIQ (`com.northfield.deadheadiq`) es una calculadora de rentabilidad de cargas fuera de línea, solucionador de contraofertas para corredores y libro trimestral de impuestos al combustible IFTA para camioneros independientes, conductores de hotshot y transportistas de automóviles.

## Aspectos Destacados

- **Motor RPM Total Incluido y En Vacío:** Calcula ganancias netas, CPM de equilibrio, RPM real todo incluido, consumo de combustible, costos fijos diarios, tarifas de factoraje y peajes/lumpers sin conexión y sin muro de registro.
- **Tacómetro de Ganancias Interactivo (`Canvas`):** Tacómetro de ganancias de arco dividido en vivo que compara el CPM de equilibrio frente al RPM ofrecido con una aguja de contraoferta ajustable para el corredor.
- **Libro Trimestral IFTA por Estado:** Rastrea millas estatales y paradas de diésel con cálculos integrados de tasas IFTA y exportación CSV compatible con hojas de cálculo.
- **Widget de Pantalla de Inicio:** Muestra el RPM de 7 días móviles, el piso CPM de equilibrio y un acceso directo de un toque para `+ Reg. Combustible`.
- **Nivel Pro (Google Play Billing v8):** Escáner multimodal de confirmación de tarifas y recibos con Gemini 2.5 Flash, paquete contable IFTA y P&L en PDF + CSV listo para el contador, análisis multianual de rentabilidad por ruta, perfiles de costos personalizados y sincronización opcional en la nube con Google Sign-In y Firestore.

## Compilación y Verificación

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Privacidad y Licencia

- **Cero permisos en tiempo de ejecución sensibles** — utiliza únicamente el selector de fotos y documentos de Android.
- **Política de Privacidad:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq
- **Licencia:** Apache-2.0 (`LICENSE`)
