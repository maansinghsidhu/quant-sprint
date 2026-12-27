# QuantSprint (`quant-sprint`)

Aplicativo #21 de 150 · ID do Pacote: `com.northfield.quantsprint`

O QuantSprint é um estúdio de cálculo mental de consultoria sem atraso, calculadora de delta percentual e estúdio estruturado de dimensionamento de mercado Fermi, projetado para entrevistas de cases, mesas de operações e domínio quantitativo.

## Arquitetura e Identidade Visual
- **Arquétipo de Design:** Terminal Financeiro Suíço (`#0066FF` acento principal, `#00B87C` acento secundário, `#F7F8FA` superfície clara, `#0C1117` superfície escura).
- **Tipografia:** Space Grotesk + JetBrains Mono (`tnum` numerais tabulares habilitados para todas as métricas aritméticas e temporizadores).
- **Teclado e Telemetria:** Teclado numérico tátil personalizado de zero latência com gráficos de rosca/sparklines de latência por pergunta ao vivo.
- **Superpoder Nativo do Android:** Widget Glance 2×2 de Sprint Diário de 60s na Tela Inicial e Atalhos do Launcher.

## Módulos Principais
1. **Arena de Teclado Rápido sem Cromo:** Aritmética Zetamac, delta percentual (`Δ%`), crescimento composto (`CAGR` & Regra de 72) e exercícios de fração para porcentagem em níveis de dificuldade adaptativa de `L1` a `L4`.
2. **Bancada de Trabalho de Árvores de Dimensionamento Fermi:** Planilhas de estimativa de mercado top-down e bottom-up com validação automatizada de álgebra de unidades e diagramas interativos de nós de fatores.
3. **Quant Lab & Treinador de IA:** Mapa de calor de latência de operação × dificuldade, gerador de prompts de case da indústria Gemini `2.5-flash` e treinador de gargalos, além de exportação CSV/TSV/PDF/JSON.
4. **Sincronização em Nuvem e Play Billing v8:** Login opcional via Google Credential Manager, Firebase Auth com escopo de tenant (`quant-sprint-4ftto`) + Cloud Firestore nomeado (`quant-sprint`), e Play Billing (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`).

## Garantía de Privacidade
- Zero anúncios, zero rastreadores comportamentais, zero login obrigatório e zero permissões sensíveis em tempo de execução.
- Política de Privacidade Completa: [PRIVACY_POLICY.md](PRIVACY_POLICY.md) · [Política Web](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint)

## Compilação
```bash
./gradlew assembleDebug
```

---
© 2026 Northfield Software LTD. Todos os direitos reservados.
