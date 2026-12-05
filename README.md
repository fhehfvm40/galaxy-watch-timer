# 갤럭시 워치 타이머 (Wear OS)

기존 Z플립 타이머(HTML)의 모든 기능을 **갤럭시 워치(Wear OS 3.0+ / 갤럭시 워치 4·5·6·7·Ultra)** 원형 화면에 맞춰 재구성한 Kotlin + Jetpack Compose 네이티브 앱입니다.

## 주요 기능 및 워치 최적화

- **메인 화면 (Page 1)**
  - 상단 누적 시간(`누적 00:00`) 및 자동 반복 아이콘 표시
  - 중앙 시안 타이머 숫자 **탭 → 휠 피커로 분 단위(0~180분) 직접 설정**
  - `+10분`, `+20분`, `+30분` 원터치 추가 및 자동 시작
  - `리셋` 버튼: **1회 탭** 현재 회차 초기화 / **2회 연속 탭** 누적 시간 포함 전체 초기화
  - `시작 / 정지` 버튼
- **설정 및 기록 화면 (오른쪽으로 스와이프 → Page 2)**
  - **자동 반복** 토글 (0초 도달 시 진동·알람 후 자동 재시작)
  - **화면 켜짐 유지** 토글 (타이머 실행 중 화면 꺼짐 방지)
  - **누적 시간 저장**: 워치용 프리셋(`집중`, `공부`, `운동`, `휴식`, `업무`) 또는 직접 입력 저장 (`SharedPreferences` 영구 저장)
  - **기록 보기**: 저장된 기록 목록 확인, 개별 삭제 및 전체 삭제

## 빌드 및 워치 설치 방법

### 방법 1: GitHub Actions로 자동 빌드 (Android Studio 설치 불필요)

이 프로젝트에는 `.github/workflows/build-apk.yml`이 포함되어 있어 GitHub에 올리면 자동으로 APK를 빌드합니다.

1. GitHub에서 새 저장소(Repository)를 생성합니다.
2. 프로젝트 파일들을 저장소에 업로드(또는 `git push`)합니다.
   - **주의**: GitHub 웹에서 드래그 앤 드롭으로 올릴 때 `.github` 폴더가 숨겨져 빠질 수 있으니, 파일 탐색기에서 **숨긴 항목 표시**를 켜고 `.github` 폴더까지 함께 올리거나 **GitHub Desktop / Git**을 사용하세요.
3. GitHub 저장소 상단의 **Actions** 탭으로 이동합니다.
4. `Build Wear OS APK` 워크플로우 실행이 완료(초록색 체크)되면, 해당 실행을 클릭해 하단의 **Artifacts → `galaxy-watch-timer-apk`**를 다운로드하고 압축을 풉니다 (`app-debug.apk`).
5. 다운로드한 APK를 워치에 설치합니다 (폰에 `Easy Fire Tools` 또는 `Wear Installer 2` 앱을 설치해 워치 무선 디버깅으로 전송하거나, PC에서 `adb install app-debug.apk` 실행).

### 방법 2: Android Studio로 직접 빌드

1. [Android Studio](https://developer.android.com/studio) 설치 후 `File > Open`으로 이 폴더(`galaxy-watch-timer`)를 엽니다.
   - Gradle 동기화가 완료될 때까지 기다립니다.
2. **APK 빌드**
   - 상단 메뉴 `Build > Build Bundle(s) / APK(s) > Build APK(s)` 클릭
   - 생성 위치: `app/build/outputs/apk/debug/app-debug.apk`
3. **갤럭시 워치에 무선 디버깅(ADB)으로 설치**
   - 워치 `설정 > 워치 정보 > 소프트웨어 정보 > 소프트웨어 버전` 7번 연속 탭 (개발자 옵션 활성화)
   - `개발자 옵션 > ADB 디버깅` 및 `무선 디버깅` 켜기
   - Android Studio의 **Device Manager > Pair Devices Using Wi-Fi**로 워치와 페어링한 뒤 상단 실행(▶) 버튼을 누르면 워치에 바로 설치됩니다.
