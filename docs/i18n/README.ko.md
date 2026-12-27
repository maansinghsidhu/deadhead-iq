# DeadheadIQ — 화물 운임 RPM 계산기 &amp; IFTA 배차 터미널 (Korean)

**화물을 수락하기 전에 진정한 공차 RPM(All-In RPM)을 정확히 파악하십시오.**

DeadheadIQ(`com.northfield.deadheadiq`)는 독립 지사(Owner-Operator), 핫샷 운전자, 차량 운송업자를 위한 오프라인 우선 화물 수익 계산기, 브로커 카운터오퍼 산출기 및 분기별 IFTA 연료세 장부 앱입니다.

## 주요 특징

- **진정한 올인 RPM &amp; 공차 엔진:** 순이익, 손익분기점 CPM, 실효 올인 RPM, 연료 소모, 일일 고정비, 팩토링 수수료, 하역비 및 통행료를 인터넷 연결 없이 오프라인으로 계산합니다.
- **인터랙티브 수익 타코メーター (`Canvas`):** 손익분기점 CPM과 제시된 올인 RPM을 비교하는 라이브 분할 아크 수익 타코미터로, 드래그 가능한 브로커 협상 바늘을 제공합니다.
- **분기별 IFTA 주별 세금 장부:** 주별 주행 거리와 디젤 주유 기록을 내장된 IFTA 세율 차액 계산 및 포맷 안전한 CSV 내보내기와 함께 관리합니다.
- **홈 화면 글랜스 위젯:** 최근 7일간의 올인 RPM,손익분기점 CPM 기준선, 원탭 `+ 주유 기록` 바로 가기를 표시합니다.
- **Pro 티어 (Google Play Billing v8):** Gemini 2.5 Flash 화물 계약서 &amp; 디젤 영수증 멀티모달 OCR 파서, 세무사용 분기별 IFTA &amp; 손익 PDF + CSV 번들, 무제한 다년도 노선 수익성 분석, 맞춤형 트럭 CPM 프리셋, 선택적 Google 로그인 + Firestore 클라우드 동기화.

## 빌드 &amp; 검증

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## 개인정보 보호 &amp; 라이선스

- **민감한 런타임 권한 없음** — Android 사진/문서 피커만 사용합니다.
- **개인정보 처리방침:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq
- **라이선스:** Apache-2.0 (`LICENSE`)
