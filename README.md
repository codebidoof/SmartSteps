<div align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/design/assets/logo-mark-white.svg">
    <img src="docs/design/assets/logo-mark-cobalt.svg" alt="Smart Step 로고" width="96">
  </picture>

  # Smart Step

  걸음 수와 기본 활동 지표를 빠르고 단순하게 확인하는 Android 만보기 앱
</div>

---

## 🛠 Tech Stack

**Language / Platform**

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)

**UI**

![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material_3-757575?style=for-the-badge&logo=materialdesign&logoColor=white)

**Async / DI / Local Data**

![Coroutines](https://img.shields.io/badge/Coroutines_·_Flow-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Koin](https://img.shields.io/badge/Koin-F58220?style=for-the-badge)
![Room](https://img.shields.io/badge/Room_3-003B57?style=for-the-badge&logo=sqlite&logoColor=white)

**Build / Test**

![Gradle](https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit_5-25A162?style=for-the-badge&logo=junit5&logoColor=white)

---

## 📖 프로젝트 소개

Smart Step은 오늘 얼마나 걸었는지 큰 숫자로 보여 주고, 목표까지 남은 걸음을 알려 주는 가벼운 피트니스 앱입니다. 모바일 개발 연습과 포트폴리오를 위한 프로젝트이며 스토어에는 출시하지 않습니다.

모든 화면은 라이트/다크 테마, 폰과 넓은 화면, WCAG 2.2 AA 접근성을 지원하도록 만듭니다.

### 기능과 진행 상황

현재 M1을 개발하고 있습니다. 프로젝트 기반과 디자인 시스템까지 만들었고, 기능 화면은 아직 없습니다.

| 마일스톤 | 기능 | 상태 |
|---|---|---|
| **M1** 기본 만보기 | 프로필 설정, 권한 안내, 실시간 걸음 측정, 홈, 걸음 목표 | 진행 중 |
| **M2** 측정 확장 | 백그라운드 측정, 일시정지, 걸음 수 편집·초기화, 거리·칼로리·시간, 상시 알림 | 예정 |
| **M3** AI 코치 | 홈 인사이트, 걷기와 활동에 관해 묻는 AI 코치 | 예정 |
| **M4** 리포트 | 주간 추세와 요일별 기록 | 예정 |

M1의 세부 단계는 다음과 같습니다.

- [x] 멀티 모듈 구조와 공통 기반
- [x] 디자인 시스템 테마와 공용 컴포넌트
- [ ] 시작 화면과 프로필 설정
- [ ] 권한 안내, 걸음 측정, 홈
- [ ] 개인 설정과 걸음 목표

---

## 🚀 시작하기

**필요한 것**

- Android Gradle Plugin 9.5를 지원하는 Android Studio
- Android SDK 37
- Android 8.0(API 26) 이상의 기기나 에뮬레이터

**빌드와 테스트**

```bash
# 디버그 APK 빌드
./gradlew assembleDebug

# 연결된 기기에 설치
./gradlew :app:installDebug

# 전체 모듈의 단위 테스트
./gradlew test

# 모듈 의존 규칙 테스트
./gradlew :build-logic:convention:test

# 공용 컴포넌트 기기 테스트 (기기나 에뮬레이터 필요)
./gradlew :core:design-system:connectedDebugAndroidTest
```

---

## 🛠 기술 스택 상세

버전은 [`gradle/libs.versions.toml`](gradle/libs.versions.toml)에서 관리합니다.

| 구분 | 내용 |
|---|---|
| 언어 | Kotlin |
| 지원 버전 | minSdk 26, targetSdk 37 |
| UI | Jetpack Compose, Material 3 |
| 아키텍처 | 멀티 모듈, 기능별 `domain` / `data` / `presentation` 3계층, MVI |
| 비동기 | Coroutines, Flow |
| 상태 관리 | ViewModel, StateFlow, Channel |
| DI | Koin |
| 로컬 저장소 | Room 3 |
| 빌드 | Gradle Kotlin DSL, 버전 카탈로그, 컨벤션 플러그인, KSP |
| 단위 테스트 | JUnit 5, AssertK, Turbine |
| 기기 테스트 | Compose UI Test |
| 도입 예정 | Navigation 3, DataStore, Firebase AI Logic(Gemini) |

---

## 📂 프로젝트 폴더 구조

```
SmartSteps/
├── app/                    # 앱 진입점, 모든 모듈과 Koin 모듈 조립
├── build-logic/
│   └── convention/         # 컨벤션 플러그인, 모듈 의존 규칙
├── core/
│   ├── domain/             # Result, 오류 타입, 여러 기능이 쓰는 모델과 Repository 인터페이스
│   ├── data/               # 여러 기능이 쓰는 Repository 구현
│   ├── database/           # Room 데이터베이스
│   ├── presentation/       # MVI 기반 ViewModel, 이벤트 수집, UI 문구
│   ├── design-system/      # 테마, 공용 Compose 컴포넌트
│   └── tracking/           # 걸음 측정
├── feature/                # 기능마다 domain / data / presentation 모듈
│   ├── profile/            # 프로필 설정, 개인 설정
│   ├── home/               # 오늘의 걸음과 목표
│   ├── coach/              # AI 인사이트와 코치
│   └── report/             # 주간 리포트
├── docs/
│   ├── decisions.md        # 측정, 계산, 저장, 권한, AI의 동작 규칙
│   └── design/             # 디자인 브리프, 토큰, 시안
├── openspec/               # 기능 명세와 변경 기록
└── gradle/                 # 버전 카탈로그, Gradle Wrapper
```

### 모듈 의존 규칙

기능끼리는 서로 의존하지 않고, 화면(`presentation`)과 데이터(`data`)는 `domain`을 통해서만 이어집니다. 허용하지 않은 의존을 추가하면 [`ModuleDependencyRule`](build-logic/convention/src/main/kotlin/kr/co/mky/smartsteps/convention/ModuleDependencyRule.kt)이 빌드를 실패시킵니다.

```mermaid
graph TD
    app[":app"] --> presentation
    app --> data

    subgraph feature [":feature:기능"]
        presentation --> domain
        data --> domain
    end

    presentation --> corePresentation[":core:presentation"]
    presentation --> designSystem[":core:design-system"]
    data --> coreData[":core:data"]
    data --> coreDatabase[":core:database"]
    app --> tracking[":core:tracking"]

    coreData --> coreDatabase
    domain --> coreDomain[":core:domain"]
    corePresentation --> coreDomain
    coreDatabase --> coreDomain
    tracking --> coreDomain
```

주요 의존만 나타낸 그림입니다. `:app`은 모든 모듈에, `:core:design-system`을 뺀 나머지 모듈은 `:core:domain`에 직접 의존할 수 있습니다.

---

## 📝 컨벤션

### 커밋 메시지 규칙

[Conventional Commits](https://www.conventionalcommits.org/ko/v1.0.0/) 형식을 쓰고, 설명은 한국어로 적습니다. 본문에는 무엇을 바꿨는지보다 왜 바꿨는지를 적습니다.

```
type(scope): 설명

바꾼 이유
```

| 타입 | 설명 |
|---|---|
| `feat` | 새 기능 |
| `fix` | 버그 수정 |
| `refactor` | 동작이 바뀌지 않는 구조 변경 |
| `test` | 테스트만 변경 |
| `docs` | 문서만 변경 |
| `build` | Gradle, 의존성 변경 |
| `chore` | 그 밖의 저장소 관리 |

예시: `feat(design-system): 진행률 막대 추가`

### 코드 규칙

- 화면은 하나의 상태를 받아 그리고, 사용자 입력은 액션으로만 전달합니다.
- 실패할 수 있는 저장과 조회는 예외 대신 `Result`를 돌려줍니다.
- 색, 글자, 간격은 직접 적지 않고 디자인 시스템의 테마와 토큰을 씁니다.
- 두 개 이상의 기능에서 쓰는 컴포넌트만 `core:design-system`에 둡니다.
- 프리뷰는 해당 컴포저블과 같은 파일에 둡니다.

### 개발 방식

기능은 마일스톤 안에서 작은 변경으로 나눠 [OpenSpec](https://github.com/Fission-AI/OpenSpec)으로 진행합니다. 제안, 명세, 설계를 먼저 쓰고 구현한 뒤, 완료한 변경은 `openspec/changes/archive/`에 보관합니다.

---

## 📚 문서

| 문서 | 내용 |
|---|---|
| [기획 결정](docs/decisions.md) | 측정, 계산, 저장, 권한, AI의 동작 규칙과 이유 |
| [디자인 브리프](docs/design/brief.md) | 화면, 상태, 디자인 결정 |
| [디자인 토큰](docs/design/tokens.json) | 색, 글자, 간격, 모서리, 그림자 |
| [기능 명세](openspec/specs) | 구현한 동작의 요구사항과 시나리오 |

앱에 포함한 글꼴 IBM Plex Sans KR과 Barlow Condensed는 [SIL Open Font License](core/design-system/src/main/assets/licenses)를 따릅니다.
