# Política de Privacidade — QuantSprint

**Data de Vigência:** 27 de dezembro de 2026  
**Editor:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**URL Canônica da Política:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint

## 1. Arquitetura Offline-First e Zero Rastreamento
O QuantSprint (`com.northfield.quantsprint`) foi projetado como um estúdio de treinamento quantitativo offline-first. Todas as sessões de sprint, buckets de dificuldade adaptativa, árvores de dimensionamento de mercado Fermi e preferências de instrumentos são armazenados localmente no seu dispositivo usando o Android Room e o Preferences DataStore.

- **Sem Redes de Anúncios de Terceiros:** O QuantSprint exibia zero anúncios e inclui zero SDKs de publicidade de terceiros ou rastreadores de análise comportamental.
- **Zero Permissões Sensíveis:** O QuantSprint não solicita permissões de localização, câmera, contatos, microfone ou armazenamento em tempo de execução.

## 2. Sincronização em Nuvem Opcional (Nível Pro)
A sincronização em nuvem é estritamente opcional e desativada por padrão:
- Se você optar por fazer login com o Google Credential Manager nas Configurações, a autenticação será gerenciada por meio do Firebase Authentication (`tenantId: quant-sprint-4ftto`) e sincronizada estritamente com seus documentos com escopo de proprietário no Cloud Firestore (banco de dados `quant-sprint`).
- Você pode sair a qualquer momento, e os exercícios offline principais e as árvores Fermi continuam funcionando sem uma conta.

## 3. Treinador de Cases e Gargalos de Gemini AI (Nível Pro)
Quando você toca explicitamente em **Gerar Prompt de Case** ou **Diagnosticar Gargalos** no Quant Lab:
- **Gerador de Cases da Indústria:** Envia apenas o rótulo da indústria inserido para o Firebase AI Logic (`gemini-2.5-flash`).
- **Treinador de Diagnóstico de Gargalos:** Envia apenas telemetria de desempenho agregado anonimizada (modo, pontuação, latência média em milissegundos, bucket de operação mais fraco) sem identificadores pessoais.

## 4. Google Play Billing
As assinaturas no aplicativo e desbloqueios vitalícios (`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`) são processados exclusivamente pelo Google Play Billing. A Northfield Software LTD nunca recebe ou armazena os dados do seu cartão de pagamento.

## 5. Exportação de Dados e Contato
Você pode exportar ou fazer backup do seu histórico de exercícios locais e árvores Fermi a qualquer momento via CSV, TSV, PDF ou JSON. Para dúvidas de privacidade ou solicitações de exclusão de dados de conta, entre em contato com **maanindersinghsidhu@gmail.com**.
