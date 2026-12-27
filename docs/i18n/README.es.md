# QuantSprint (`quant-sprint`)

Aplicación #21 de 150 · ID de Paquete: `com.northfield.quantsprint`

QuantSprint es un estudio de cálculo mental de consultoría sin retraso, calculadora de delta porcentual y estudio estructurado de dimensionamiento de mercado Fermi, diseñado para entrevistas de casos, mesas de operaciones y dominio cuantitativo.

## Arquitectura e Identidad Visual
- **Arquetipo de Diseño:** Terminal Financiera Suiza (`#0066FF` acento principal, `#00B87C` acento secundario, `#F7F8FA` superficie clara, `#0C1117` superficie oscura).
- **Tipografía:** Space Grotesk + JetBrains Mono (`tnum` numerales tabulares habilitados para todas las métricas aritméticas y temporizadores).
- **Teclado y Telemetría:** Teclado numérico táctil personalizado de latencia cero con gráficos de chispa de latencia en vivo por pregunta.
- **Superpoder Nativo de Android:** Widget de Sprint Diario de 60s en Pantalla de Inicio Glance 2×2 y Accesos Directos del Lanzador.

## Módulos Principales
1. **Arena de Teclado Rápido sin Cromo:** Aritmética de Zetamac, delta porcentual (`Δ%`), crecimiento compuesto (`CAGR` y Regla del 72) y ejercicios de fracción a porcentaje en niveles de dificultad adaptativa de `L1` a `L4`.
2. **Banco de Trabajo de Árboles de Dimensionamiento Fermi:** Libros de trabajo de estimación de mercado de arriba hacia abajo y de abajo hacia arriba con validación automatizada de álgebra de unidades y diagramas interactivos de nodos de factores.
3. **Laboratorio Quant y Entrenador de IA:** Mapa de calor de latencia de operación × dificultad, generador de avisos de casos de la industria Gemini `2.5-flash` y entrenador de cuellos de botella, además de exportación CSV/TSV/PDF/JSON.
4. **Sincronización en la Nube y Play Billing v8:** Inicio de sesión opcional con Google Credential Manager, Firebase Auth scoped por tenant (`quant-sprint-4ftto`) + Cloud Firestore nombrado (`quant-sprint`), y Play Billing (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`).

## Garantía de Privacidad
- Cero anuncios, cero rastreadores de comportamiento, cero inicio de sesión obligatorio y cero permisos sensibles de tiempo de ejecución.
- Política de Privacidad Completa: [PRIVACY_POLICY.md](PRIVACY_POLICY.md) · [Política Web](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint)

## Compilación
```bash
./gradlew assembleDebug
```

---
© 2026 Northfield Software LTD. Todos los derechos reservados.
