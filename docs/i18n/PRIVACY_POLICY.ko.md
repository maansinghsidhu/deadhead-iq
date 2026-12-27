# 개인정보 처리방침 — DeadheadIQ (Korean)

**시행일:** 2026년 12월 27일  
**개발사:** Northfield Software LTD (`Maani Singh`)  
**등록 사업장 주소:** 89 Queens Head Road, Birmingham, UK  
**문의 이메일:** maanindersinghsidhu@gmail.com  
**웹 정책 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq

## 1. 오프라인 우선 &amp; 강제 회원가입 없음
DeadheadIQ(`com.northfield.deadheadiq`)는 강제 가입 벽 없이 완전한 오프라인으로 작동합니다. 화물 계산, 트럭 비용 프로필, 저장된 견적, 분기별 IFTA 연료세 장부는 기기 내 Room / DataStore 저장소에 로컬로 저장됩니다.

## 2. 권한 및 미디어 처리
- **민감한 런타임 권한 없음:** DeadheadIQ는 위치, 카메라, 연락처, 마이크 또는 광범위한 저장소 권한을 요청하지 않습니다.
- **문서 및 사진 피커:** 화물 계약서 PDF 또는 주유 영수증 사진을 스캔하기로 선택한 경우, Android 시스템 피커를 통해 선택한 파일에 대한 임시 읽기 권한만 부여됩니다.

## 3. 선택적 Google 로그인, 클라우드 동기화 &amp; Gemini AI 기능 (Pro)
- **선택적 Google 로그인 &amp; Firestore 동기화:** 설정에서 Google 로그인을 명시적으로 수행한 경우에만, DeadheadIQ는 Firebase Authentication(`deadhead-iq-6blxc`) 및 Cloud Firestore(`deadhead-iq`)를 사용하여 화물 견적과 IFTA 주유 기록을 기기 간에 동기화합니다. 언제든지 로그아웃하고 오프라인으로 앱을 계속 사용할 수 있습니다.
- **AI 계약서 &amp; 영수증 추출:** **PDF 스캔** 또는 **사진 스캔**을 탭한 경우에만(Pro), 선택한 문서가 Firebase AI Logic(`gemini-2.5-flash`)을 통해 처리되어 마일, 라인홀 운임, 갤런, 주 코드, 디젤 단가가 추출됩니다.

## 4. 구매 및 결제
인앱 구독 및 평생 업그레이드(`deadheadiq_pro_monthly`, `deadheadiq_pro_yearly`, `deadheadiq_pro_lifetime`)는 Google Play Billing을 통해서만 독점적으로 처리됩니다. DeadheadIQ는 결제 카드 번호를 수집하거나 저장하지 않습니다.

## 5. 내보내기 및 사용자 제어
IFTA CSV 파일, 세무사 PDF 보고서, JSON 백업은 내보내기를 탭할 때만 생성되며 선택한 Android 대상을 통해서만 공유됩니다. 앱 내에서 저장된 화물 견적이나 주유 기록을 삭제하거나 앱을 제거하여 로컬 데이터를 완전히 지울 수 있습니다.

## 6. 문의
개인정보 보호 관련 질문이나 데이터 삭제 요청은 **maanindersinghsidhu@gmail.com**으로 문의해 주세요.
