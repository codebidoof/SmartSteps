# Smart Step

## 프로젝트 개요

Smart Step은 걸음 수와 기본 활동 지표를 보여 주는 가벼운 Android 만보기 앱이다. 연습·포트폴리오용이라 GitHub 공개까지만 하고 스토어에는 출시하지 않는다.

| 마일스톤 | 내용 |
|---|---|
| M1 | 시작·프로필 설정, 권한 요청, 앱이 열려 있을 때의 걸음 측정, 홈, 걸음 목표, 개인 설정 |
| M2 | 포그라운드 서비스로 백그라운드 측정, 일시정지, 걸음 수 편집·초기화, 거리·칼로리·시간, 상시 알림 |
| M3 | AI 인사이트와 AI 코치 |
| M4 | 주간 리포트 |

로그인, 기기 간 동기화, Health Connect, 홈 화면 위젯, 워치 앱, 이용 분석·오류 수집 도구는 범위 밖이다.

### 기준 문서

작업과 관련된 문서를 먼저 읽는다. 동작 규칙이 시안과 다르면 `docs/decisions.md`를 따른다.

- `docs/decisions.md`: 측정, 계산, 저장, 권한, AI의 동작 규칙과 이유
- `docs/design/brief.md`: 화면, 상태, 문구, 디자인 결정 로그
- `docs/design/tokens.json`: 색, 글자, 간격, 모서리, 그림자 토큰
- `openspec/specs/`: 이미 구현한 동작의 명세
- `openspec/changes/`: 진행 중인 변경. 기능은 마일스톤 안에서 OpenSpec 변경으로 나눠 진행한다.

### 모든 화면의 공통 조건

- 라이트/다크 테마, 폰 세로와 넓은 화면(너비 600dp 초과), WCAG 2.2 AA를 지원한다.
- 화면 문구는 간결한 해요체 한국어로 쓴다.
- 문서, KDoc, 주석, 커밋 메시지 설명은 한국어로 쓴다.

## 아키텍처

기능별로 나눈 뒤 각 기능을 `domain`, `data`, `presentation` 계층으로 나눈 멀티 모듈 구조다.

```
:app                      모든 모듈을 연결하고 Koin 모듈을 조립하는 유일한 곳
:core:domain              Result, 오류 타입, 여러 기능이 쓰는 모델과 Repository 인터페이스 (순수 Kotlin)
:core:data                여러 기능이 쓰는 Repository의 구현
:core:database            Room 데이터베이스, safeDatabaseCall
:core:presentation        BaseViewModel, ObserveAsEvents, UiText
:core:design-system       테마와 공용 Compose 컴포넌트
:core:tracking            걸음 측정
:feature:<기능>:domain | data | presentation
                          기능: profile, home, coach, report
build-logic               컨벤션 플러그인과 모듈 의존 규칙
```

### 모듈 의존 규칙

아래에 없는 의존을 추가하면 빌드가 실패한다. 규칙은 `build-logic`의 `ModuleDependencyRule.kt`에 있다.

| 모듈 | 의존할 수 있는 모듈 |
|---|---|
| `:app` | 전체 |
| `:core:domain`, `:core:design-system` | 없음 |
| `:core:database`, `:core:presentation`, `:core:tracking` | `:core:domain` |
| `:core:data` | `:core:domain`, `:core:database` |
| 기능의 `domain` | `:core:domain` |
| 기능의 `data` | 자기 `domain`, `:core:domain`, `:core:data`, `:core:database` |
| 기능의 `presentation` | 자기 `domain`, `:core:domain`, `:core:presentation`, `:core:design-system` |

- 기능끼리는 서로 의존하지 않는다. 함께 쓰는 코드는 `core`에 둔다.
- `domain`은 Android 프레임워크를 쓰지 않는 JVM 모듈이다.
- 새 모듈에는 `build-logic`의 컨벤션 플러그인을 적용한다.

### 화면 상태 (MVI)

- ViewModel은 `BaseViewModel<State, Action, Event>`를 상속한다. 이벤트가 없으면 `Event`에 `Nothing`을 쓴다.
- 화면은 하나의 `state`를 받아 그리고, 사용자 입력은 `onAction`으로만 전달한다.
- 스낵바나 화면 이동 같은 일회성 이벤트는 `sendEvent`로 보내고 `ObserveAsEvents`로 받는다.
- ViewModel이 정하는 문구는 `UiText`로 전달한다.

### 데이터와 오류

- 저장이나 한 번 조회하는 작업은 예외 대신 `Result<D, E>`를 돌려준다.
- 데이터베이스 작업은 `safeDatabaseCall`로 감싼다. 데이터베이스 예외만 `DataError.Local`로 바꾸고, 취소와 그 밖의 예외는 그대로 전파한다.

### 디자인 시스템

- Material 3에 있는 역할은 `MaterialTheme`에서, 나머지 색과 숫자 글자 스타일, 그림자는 `SmartStepsTheme`에서 읽는다. 간격은 `Spacing`을 쓴다.
- 새로 만들기 전에 `:core:design-system`의 `SmartSteps*` 컴포넌트를 먼저 확인한다.
- 두 개 이상의 기능에서 쓰는 컴포넌트만 디자인 시스템에 두고, 한 기능에서만 쓰면 그 기능에 둔다.
- 프리뷰는 해당 컴포저블과 같은 파일에 둔다.

## 기술 스택

정확한 버전은 `gradle/libs.versions.toml`이 기준이다. 빌드 파일에 버전을 직접 적지 않는다.

| 분야 | 사용 기술 |
|---|---|
| 언어 | Kotlin |
| SDK | minSdk 26, targetSdk·compileSdk 37 |
| 빌드 | Gradle(Kotlin DSL), AGP, 버전 카탈로그, 컨벤션 플러그인, KSP |
| UI | Jetpack Compose, Material 3 |
| 비동기 | Coroutines, Flow |
| DI | Koin |
| 로컬 DB | Room 3 (`androidx.room3`) |
| 단위 테스트 | JUnit 5, AssertK, Turbine, kotlinx-coroutines-test |
| 기기 테스트 | Compose UI Test (JUnit 4), AssertK |

아직 의존성에 없지만 쓰기로 정한 기술:

- 화면 이동: Navigation 3
- 센서 기준값과 안내 표시 여부 저장: DataStore
- AI(M3): Firebase AI Logic으로 Gemini 호출

## 코딩 원칙 (andrej-karpathy-skills)

### 1. 코딩 전에 생각하기

- 가정은 드러내고, 확실하지 않으면 묻는다.
- 요청이 여러 뜻으로 읽히면 임의로 고르지 말고 선택지를 보여 준다.
- 더 단순한 방법이 있으면 제안하고, 필요하면 반대 의견도 낸다.
- 이해되지 않으면 멈추고 무엇이 불분명한지 말한다.

### 2. 단순하게 만들기

- 문제를 해결하는 최소한의 코드만 쓴다. 요청하지 않은 기능, 설정, 확장성은 넣지 않는다.
- 한 번만 쓰는 코드를 추상화하지 않고, 일어날 수 없는 오류를 처리하지 않는다.
- 숙련된 개발자가 과하다고 볼 코드라면 줄여서 다시 쓴다.

### 3. 필요한 곳만 고치기

- 바꾼 줄마다 요청과 이어지는 이유가 있어야 한다.
- 주변 코드, 주석, 서식을 함께 손보지 않고 기존 스타일에 맞춘다.
- 내 변경 때문에 쓰이지 않게 된 코드는 지운다. 원래 있던 죽은 코드는 알리기만 한다.

### 4. 목표를 정하고 검증하기

- 작업을 확인할 수 있는 목표로 바꾸고, 통과할 때까지 반복한다.
- 버그는 재현하는 테스트부터 쓰고, 리팩터링은 전후로 테스트가 통과하는지 확인한다.
- 여러 단계의 작업은 단계마다 확인 방법을 붙여 짧은 계획을 먼저 밝힌다.
