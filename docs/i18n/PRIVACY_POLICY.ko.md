# 개인정보 처리방침 — CoatCraft

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**패키지 ID:** `com.northfield.coatcraft`

## 1. 로컬 우선 개인정보 보호
CoatCraft는 계정을 생성하지 않고 100% 오프라인으로 작동합니다. 물감 인벤토리, 보정된 견본 16진수 색상, 레이어드 레시피, 군대 분대 수는 Android Room과 DataStore를 사용하여 기기에 로컬로 저장됩니다.

## 2. 선택적 클라우드 동기화 및 Google 로그인 (프로)
작업대 설정 내에서 Google 로그인을 선택하면, CoatCraft는 Google Credential Manager 및 테넌트가 격리된 Firebase Authentication(`fleet-03-maani` / `coat-craft-mu7s7`)을 사용하여 백업을 계정 ID와 연결하고 Cloud Firestore(`coat-craft`)에 작업대 기록을 저장합니다. 언제든지 로그아웃하거나 동기를 중단할 수 있습니다.

## 3. 선택적 카메라 및 Gemini AI 어드바이저 (프로)
CoatCraft는 물감 랙이나 미니어처 참고 사진을 분석하기 위해 선택적 Gemini 2.5 Flash 물감 어드바이저 내에서 **사진 촬영**을 탭할 때만 `android.permission.CAMERA` 권한을 요청합니다. 사진은 명시적인 작업 시에만 처리되며 백그라운드에서 수집되거나 광고에 사용되지 않습니다.

## 4. Google Play Billing
구독 및 일회성 프로 잠금 해제는 Google Play Billing을 통해 안전하게 처리됩니다. Northfield Software LTD는 결제 카드 번호를 수집하거나 저장하지 않습니다.

## 5. 연락처 및 데이터 삭제
선택적 클라우드 동기화 기록 삭제를 요청하거나 개인정보 관련 문의가 있는 경우 **maanindersinghsidhu@gmail.com** (`Northfield Software LTD, 89 Queens Head Road, Birmingham, UK`)으로 문의하세요.
