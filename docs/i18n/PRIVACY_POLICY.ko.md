# 개인정보 처리방침 — QuantSprint

**시행일:** 2026년 12월 27일  
**발행자:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**표준 정책 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint

## 1. 오프라인 우선 및 제로 추적 아키텍처
QuantSprint (`com.northfield.quantsprint`)는 오프라인 우선 양적 트레이닝 스튜디오로 설계되었습니다. 모든 스프린트 세션, 적응형 난이도 버킷, 페르미 시장 규모 산정 트리 및 도구 환경설정은 Android Room 및 Preferences DataStore를 사용하여 기기에 로컬로 저장됩니다.

- **제3자 광고 네트워크 없음:** QuantSprint는 광고를 표시하지 않으며 제3자 광고 SDK나 행동 분석 추적기를 포함하지 않습니다.
- **민감한 권한 없음:** QuantSprint는 위치, 카메라, 연락처, 마이크 또는 저장소 런타임 권한을 요청하지 않습니다.

## 2. 선택적 클라우드 동기화 (Pro 티어)
클라우드 동기화는 엄격하게 선택 사항이며 기본적으로 비활성화되어 있습니다:
- 설정에서 Google Credential Manager로 로그인을 선택한 경우, 인증은 Firebase Authentication(`tenantId: quant-sprint-4ftto`)을 통해 처리되며 Cloud Firestore(`quant-sprint` 데이터베이스)의 소유자 범위 문서에 엄격하게 동기화됩니다.
- 언제든지 로그아웃할 수 있으며 계정 없이도 핵심 오프라인 드릴 및 페르미 트리가 계속 작동합니다.

## 3. Gemini AI 케이스 및 병목 현상 코치 (Pro 티어)
Quant Lab에서 **케이스 프롬프트 생성** 또는 **병목 현상 진단**을 명시적으로 탭하는 경우:
- **업계 케이스 생성기:** 입력한 업계 라벨만 Firebase AI Logic(`gemini-2.5-flash`)으로 전송됩니다.
- **병목 현상 진단 코치:** 개인 식별자 없이 익명화된 집계 성능 텔레메트리(모드, 점수, 밀리초 단위의 평균 지연 시간, 가장 취약한 작업 버킷)만 전송됩니다.

## 4. Google Play Billing
인앱 구독 및 평생 잠금 해제(`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`)는 Google Play Billing을 통해서만 독점적으로 처리됩니다. Northfield Software LTD는 결제 카드 세부 정보를 수신하거나 저장하지 않습니다.

## 5. 데이터 내보내기 및 연락처
CSV, TSV, PDF 또는 JSON을 통해 언제든지 로컬 드릴 기록 및 페르미 트리를 내보내거나 백업할 수 있습니다. 개인정보 보호 관련 질문이나 계정 데이터 삭제 요청은 **maanindersinghsidhu@gmail.com**으로 문의하세요.
