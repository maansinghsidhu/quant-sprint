# Política de Privacidad — QuantSprint

**Fecha de Vigencia:** 27 de diciembre de 2026  
**Editor:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**URL Canónica de la Política:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint

## 1. Arquitectura Offline-First y Cero Rastreo
QuantSprint (`com.northfield.quantsprint`) está diseñado como un estudio de entrenamiento cuantitativo offline-first. Todas las sesiones de sprint, los niveles de dificultad adaptativa, los árboles de dimensionamiento de mercado Fermi y las preferencias de instrumentos se almacenan localmente en su dispositivo mediante Android Room y Preferences DataStore.

- **Sin Redes Publicitarias de Terceros:** QuantSprint muestra cero anuncios e incluye cero SDKs de publicidad de terceros o rastreadores de análisis de comportamiento.
- **Cero Permisos Sensibles:** QuantSprint no solicita permisos de ubicación, cámara, contactos, micrófono o almacenamiento en tiempo de ejecución.

## 2. Sincronización en la Nube Opcional (Nivel Pro)
La sincronización en la nube es estrictamente opcional y está deshabilitada por defecto:
- Si elige iniciar sesión con Google Credential Manager en Configuración, la autenticación se gestiona a través de Firebase Authentication (`tenantId: quant-sprint-4ftto`) y se sincroniza estrictamente con sus documentos bajo el ámbito del propietario en Cloud Firestore (base de datos `quant-sprint`).
- Puede cerrar sesión en cualquier momento, y los ejercicios offline principales y los árboles Fermi continúan funcionando sin necesidad de una cuenta.

## 3. Entrenador de Casos y Cuellos de Botella de Gemini AI (Nivel Pro)
Cuando toca explícitamente **Generar Prompt de Caso** o **Diagnosticar Cuellos de Botella** en el Laboratorio Quant:
- **Generador de Casos de Industria:** Envía únicamente la etiqueta de industria que ingresó a Firebase AI Logic (`gemini-2.5-flash`).
- **Entrenador de Diagnóstico de Cuellos de Botella:** Envía únicamente telemetría de rendimiento agregado anonimizada (modo, puntaje, latencia media en milisegundos, cubo de operación más débil) sin identificadores personales.

## 4. Google Play Billing
Las suscripciones dentro de la aplicación y las compras de por vida (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`) se procesan exclusivamente a través de Google Play Billing. Northfield Software LTD nunca recibe ni almacena los datos de su tarjeta de pago.

## 5. Exportación de Datos y Contacto
Puede exportar o respaldar su historial de ejercicios local y sus árboles Fermi en cualquier momento mediante CSV, TSV, PDF o JSON. Para preguntas sobre privacidad o solicitudes de eliminación de datos de cuenta, contacte a **maanindersinghsidhu@gmail.com**.
