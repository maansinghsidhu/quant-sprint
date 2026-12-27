# QuantSprint (`quant-sprint`)

앱 #21 / 150 · 패키지 ID: `com.northfield.quantsprint`

QuantSprint는 케이스 면접, 트레이딩 데스크, 정량적 숙달을 위해 설계된 지연 없는 컨설팅 암산 스피드 드릴, 백분율 델타 계산기 및 구조화된 페르미 시장 규모 산정 스튜디오입니다.

## 아키텍처 및 시각적 아이덴티티
- **디자인 아키타입:** 스위스 금융 터미널 (`#0066FF` 기본 악센트, `#00B87C` 보조 악센트, `#F7F8FA` 밝은 표면, `#0C1117` 어두운 표면).
- **타이포그래피:** Space Grotesk + JetBrains Mono (모든 산술 메트릭 및 타이머에 대해 `tnum` 표 형식 숫자 활성화).
- **키패드 및 텔레메트리:** 질문별 실시간 지연 스파크라인이 있는 맞춤형 촉각 제로 지연 숫자 키패드.
- **네이티브 안드로이드 슈퍼파워:** Glance 2×2 홈 화면 일일 60초 스프린트 위젯 및 런처 바로 가기.

## 핵심 모듈
1. **크롬리스 래피드파이어 키패드 아레나:** Zetamac 산술, 백분율 델타(`Δ%`), 복리 성장(`CAGR` 및 72의 법칙), `L1`~`L4` 적응형 난이도 단계별 분수-백분율 드릴.
2. **페르미 사이징 트리 워크벤치:** 자동 단위 대수 검증 및 대화형 팩터 노드 다이어그램이 포함된 하향식 및 상향식 시장 추정 워크북.
3. **퀀트 Lab 및 AI 코치:** 연산 × 난이도 지연 히트맵, Gemini `2.5-flash` 업계 케이스 프롬프트 생성기 및 병목 현상 코치, CSV/TSV/PDF/JSON 내보내기.
4. **클라우드 동기화 및 Play Billing v8:** 선택적 Google Credential Manager 로그인, 테넌트 범위의 Firebase Auth(`quant-sprint-4ftto`) + 명명된 Cloud Firestore(`quant-sprint`), Play Billing(`quantsprint_pro_monthly`, `quantsprint_pro_yearly`, `quantsprint_pro_lifetime`).

## 개인정보 보호 보증
- 광고 없음, 행동 추적기 없음, 강제 로그인 없음, 민감한 런타임 권한 없음.
- 전체 개인정보 처리방침: [PRIVACY_POLICY.md](PRIVACY_POLICY.md) · [웹 정책](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint)

## 빌드
```bash
./gradlew assembleDebug
```

---
© 2026 Northfield Software LTD. All rights reserved.
