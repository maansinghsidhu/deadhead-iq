# Política de Privacidad — DeadheadIQ

**Fecha de Vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`Maani Singh`)  
**Dirección Comercial Registrada:** 89 Queens Head Road, Birmingham, UK  
**Correo de Contacto:** maanindersinghsidhu@gmail.com  
**URL de la Política Web:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq

## 1. Funcionamiento sin Conexión y Sin Cuenta Obligatoria
DeadheadIQ (`com.northfield.deadheadiq`) funciona completamente sin conexión y sin muro de registro obligatorio. Los cálculos de carga, perfiles de costos, cotizaciones guardadas y libros IFTA trimestrales se almacenan localmente en su dispositivo mediante Room/DataStore.

## 2. Permisos y Manejo de Medios
- **Cero Permisos Sensibles:** DeadheadIQ no solicita ubicación, cámara, contactos, micrófono ni permisos amplios de almacenamiento.
- **Selector de Documentos y Fotos:** Al optar por escanear un PDF de rate-con o una foto de recibo de diésel, el selector del sistema Android otorga acceso temporal de lectura estrictamente al archivo seleccionado.

## 3. Inicio de Sesión con Google Opcional, Sincronización en la Nube y Funciones IA Gemini (Pro)
- **Google Sign-In y Firestore Opcionales:** Solo si inicia sesión explícitamente con Google en Configuración, DeadheadIQ utilizará Firebase Authentication (`deadhead-iq-6blxc`) y Cloud Firestore (`deadhead-iq`) para sincronizar sus cotizaciones y paradas IFTA entre sus dispositivos. Puede cerrar sesión en cualquier momento y continuar usando la aplicación sin conexión.
- **Extracción IA Rate-Con y Recibos:** Únicamente al tocar **Escanear PDF** o **Escanear Foto** (Pro), el documento seleccionado se procesa a través de Firebase AI Logic (`gemini-2.5-flash`) para extraer millas, pago de línea, galones, código de estado y precio del diésel.

## 4. Compras y Facturación
Las suscripciones y mejoras de por vida dentro de la aplicación (`deadheadiq_pro_monthly`, `deadheadiq_pro_yearly`, `deadheadiq_pro_lifetime`) se procesan exclusivamente a través de Google Play Billing. DeadheadIQ no recopila ni almacena números de tarjetas de pago.

## 5. Exportaciones y Su Control
Los archivos CSV de IFTA, informes PDF para contadores y respaldos JSON se crean únicamente al tocar Exportar y se comparten exclusivamente a través del destino Android que seleccione. Puede eliminar cualquier cotización o parada en la aplicación o borrar todos los datos locales desinstalando la aplicación.

## 6. Contacto
Para preguntas sobre privacidad o solicitudes de eliminación de datos, contacte a **maanindersinghsidhu@gmail.com**.
