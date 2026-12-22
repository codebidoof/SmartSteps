# Design

## Context

동기는 `proposal.md`의 Why를 참고한다. 설계에 영향을 주는 현재 상태는 다음과 같다.

- `:app` 하나뿐이고 코드는 템플릿 화면과 테마가 전부다. 이전할 데이터나 호환성을 지킬 대상이 없다.
- AGP 9.5.3, Kotlin 2.2.10, Gradle 9.6.0, minSdk 26, Java 11 타깃이다. AGP 9는 Kotlin을 내장하므로 Android 모듈에 `org.jetbrains.kotlin.android`를 적용하지 않는다.
- 하루 기록, 목표, 프로필은 홈, 측정, 리포트, 코치가 함께 쓴다.
- 오류 수집 도구를 쓰지 않는다(`docs/decisions.md` S3).
- 자동 백업에는 기록, 프로필, 목표만 넣고 센서 기준값과 AI 대화는 제외한다(P3).

## Goals / Non-Goals

**Goals:**

- 새 기능 모듈의 빌드 파일을 플러그인 한 줄과 고유 의존성만으로 쓸 수 있게 한다.
- 모듈 의존 규칙을 사람의 검토가 아니라 빌드가 확인하게 한다.
- 오류 처리와 화면 상태의 기반을 화면 없이 단위 테스트로 확인할 수 있게 한다.

**Non-Goals:**

- `BaseViewModel`에 로딩, 공통 오류 처리, 상태 복원을 넣지 않는다. 화면마다 필요한 방식이 다르다.
- 기존 라이브러리(AGP, Kotlin, Compose BOM)의 버전을 올리지 않는다.
- 모듈별 테마 분리, 정적 분석 도구, CI는 다루지 않는다.

## Decisions

### 1. 모듈 구성

```
:app
:core:domain          :core:presentation
:core:data            :core:design-system
:core:database        :core:tracking
:feature:profile      :domain  :data  :presentation
:feature:home         :domain  :data  :presentation
:feature:coach        :domain  :data  :presentation
:feature:report       :domain  :data  :presentation

build-logic           included build, 모듈 수에서 제외
```

모두 19개이며 지금 전부 만든다(사용자 결정). 코드가 없는 모듈에는 빌드 파일만 두고 예시 클래스를 넣지 않는다.

여러 기능이 쓰는 모델과 Repository 인터페이스는 `core:domain`, 구현은 `core:data`에 둔다. 한 기능만 쓰는 코드는 그 기능 안에 둔다. 예를 들어 주간 집계는 `feature:report`, Gemini 호출은 `feature:coach`에 들어간다.

- 대안: 기능당 모듈 1개. 모듈 수가 적고 이 앱의 공유 데이터 구조에 잘 맞지만, 사용자가 계층별 분리를 선택했다.
- 대안: 필요할 때 모듈 생성. 빈 모듈이 없지만, 사용자가 전체 구조를 처음부터 두는 쪽을 선택했다.

### 2. 허용하는 의존

| 모듈 | 의존할 수 있는 프로젝트 모듈 |
|---|---|
| `:app` | 전부 |
| `:core:domain`, `:core:design-system` | 없음 |
| `:core:database`, `:core:presentation`, `:core:tracking` | `:core:domain` |
| `:core:data` | `:core:domain`, `:core:database` |
| `:feature:X:domain` | `:core:domain` |
| `:feature:X:data` | `:feature:X:domain`, `:core:domain`, `:core:data`, `:core:database` |
| `:feature:X:presentation` | `:feature:X:domain`, `:core:domain`, `:core:presentation`, `:core:design-system` |

모든 컨벤션 플러그인이 이 표를 검사하는 공통 함수를 호출한다. 프로젝트 의존이 추가될 때 표에 없으면 두 모듈의 경로를 담은 메시지와 함께 빌드 구성을 실패시킨다. 테스트 구성에도 똑같이 적용하고, 자기 자신에 대한 의존은 허용한다.

- 대안: 문서로만 규칙을 두기. 모듈이 19개라 실수로 추가한 의존을 알아채기 어렵다.
- 대안: 외부 의존 검사 플러그인. 규칙이 표 하나로 끝나서 도구를 추가할 필요가 없다.

### 3. 컨벤션 플러그인

`build-logic/convention`에 `Plugin<Project>` 클래스로 만든다.

| 플러그인 ID (`kr.co.mky.smartsteps.` 생략) | 적용 대상 | 하는 일 |
|---|---|---|
| `android.application` | `:app` | SDK 버전, Java 11, Compose |
| `android.library` | 라이브러리 공통 | SDK 버전, Java 11, namespace, 단위 테스트 |
| `android.compose` | Compose를 쓰는 라이브러리 | Compose 컴파일러, BOM |
| `jvm.library` | `:core:domain` | 순수 Kotlin, Java 11, 단위 테스트 |
| `room` | `:core:database` | KSP, Room, 스키마 폴더 |
| `feature.domain` | `:feature:X:domain` | `jvm.library`, `:core:domain` |
| `feature.data` | `:feature:X:data` | `android.library`, 자기 도메인, `core` 데이터 모듈, Koin |
| `feature.presentation` | `:feature:X:presentation` | `android.library`, `android.compose`, 자기 도메인, `core` 화면 모듈, Koin, Lifecycle |

- 라이브러리의 namespace는 모듈 경로에서 만든다. 예: `:core:design-system` → `kr.co.mky.smartsteps.core.designsystem`
- 도메인 모듈은 `org.jetbrains.kotlin.jvm`을 쓰므로 Android API를 참조하면 컴파일되지 않는다.
- SDK 버전과 `:app`의 릴리스 최적화 설정은 지금 값을 유지한다.
- 버전 카탈로그의 키는 kebab-case로 통일한다.

### 4. 추가할 라이브러리

2026-12-22에 Maven 저장소와 공식 릴리스 노트에서 확인한 안정 버전이다.

| 라이브러리 | 버전 | 근거 |
|---|---|---|
| KSP | 2.3.16 | 2.3.15부터 Kotlin 2.2.10 이상을 지원한다고 명시한다. AGP 내장 Kotlin의 작업 의존 오류가 2.3.16에서 고쳐졌다 [1]. |
| Room | 3.0.3 (`androidx.room3`) | 아래 5번 |
| Koin | 4.2.2 | 최신 안정 버전. Kotlin 2.3.20 표준 라이브러리를 가져온다. |
| Kotlin Coroutines | 1.11.0 | 최신 안정 버전 |
| JUnit | 5.14.5 | JUnit 6은 Java 17 이상이 필요해 Java 11 타깃 모듈에서 쓸 수 없다. |
| Turbine / AssertK | 1.2.1 / 0.28.1 | Flow 테스트와 검증문 |

Navigation 3와 DataStore는 처음 쓰는 변경에서 추가한다.

### 5. Room 3 사용

Room 2.8.5 대신 3.0.3을 쓴다. 새 프로젝트라 이전 비용이 없고, 나중에 패키지와 드라이버를 바꾸는 작업을 피할 수 있다. Room 3는 KSP와 코루틴 기반 DAO만 지원하는데, 이 프로젝트는 원래 그렇게 쓸 계획이다.

SQLite 드라이버는 `AndroidSQLiteDriver`를 쓴다. 기기의 SQLite를 그대로 쓰므로 앱 크기가 늘지 않고, 저장 공간 부족이 `SQLiteFullException`으로 구분된다. 번들 드라이버는 오류를 메시지의 코드로 구분해야 한다.

`@Database`는 테이블이 하나 이상 있어야 컴파일되므로 이번에는 플러그인과 의존성까지만 준비한다. 이후 저장소는 P3에 맞춰 파일을 나눈다.

| 데이터 | 저장 위치 | 백업 |
|---|---|---|
| 기록, 프로필, 목표 | `core:database`의 DB | 포함 |
| 센서 기준값, 안내를 보여 줬는지 여부 | DataStore | 제외 |
| AI 대화 | `feature:coach:data`의 별도 DB | 제외 |

### 6. 결과와 오류 타입

`core:domain`에 `Result<D, E>`, `Error`, `DataError.Local`과 확장 함수(`map`, `onSuccess`, `onFailure`, `asEmptyResult`)를 둔다. `DataError.Local`은 `DISK_FULL`과 `UNKNOWN`만 가진다. "기록 없음"(R4)은 정상 상태이므로 오류가 아니라 `null`로 표현하고, `NOT_FOUND`는 만들지 않는다.

`core:database`의 `safeDatabaseCall`이 예외를 바꾼다.

| 예외 | 결과 |
|---|---|
| `SQLiteFullException` | `DISK_FULL` |
| 그 밖의 `android.database.SQLException` | `UNKNOWN` |
| `CancellationException`과 나머지 전부 | 그대로 던짐 |

- 대안: 모든 `Exception`을 `UNKNOWN`으로 변환. 앱은 덜 종료되지만, 오류 수집 도구가 없어 코드 결함이 조용히 묻힌다.
- 읽기용 Flow는 `Result`로 감싸지 않는다. 디자인에 화면 전체 오류 상태(T5)가 없고, 읽기 실패는 DB 손상처럼 화면에서 복구할 수 없는 경우다.

### 7. 오류 문구

`core:presentation`에 `UiText`와 `DataError.Local.toUiText()`를 둔다. ViewModel은 `Context` 없이 문구를 정하고, 화면에서 문자열로 바꾼다. `when`에 `else`를 쓰지 않아 오류 종류가 늘면 문구가 빠진 곳에서 컴파일이 실패한다.

`UiText.StringResource`는 인자를 `Array`가 아니라 `List`로 받는 `data class`로 만든다. 배열은 내용이 같아도 서로 다르다고 판단해 상태 비교와 테스트가 어긋난다.

### 8. BaseViewModel

```kotlin
abstract class BaseViewModel<S, A, E>(initialState: S) : ViewModel() {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    private val _events = Channel<E>(Channel.BUFFERED)
    val events: Flow<E> = _events.receiveAsFlow()

    abstract fun onAction(action: A)

    protected fun updateState(reducer: (S) -> S) = _state.update(reducer)

    protected fun sendEvent(event: E) {
        viewModelScope.launch { _events.send(event) }
    }
}
```

- 이벤트가 없는 화면은 `E`에 `Nothing`을 넣는다. `Nothing` 값은 만들 수 없으므로 `sendEvent`를 호출할 수 없다.
- 이벤트는 `Channel`로 보낸다. `SharedFlow`는 받는 쪽이 없을 때 이벤트를 버리거나, 재생하면 화면 재생성 때 중복된다.
- 화면은 `ObserveAsEvents`로 이벤트를 받는다. 화면이 `STARTED` 이상일 때만 수집하므로 백그라운드에서 생긴 이벤트는 돌아왔을 때 전달된다.
- 버튼을 누르면 바로 이동하는 경우나 다이얼로그 표시 여부에는 이벤트를 쓰지 않는다. 앞은 콜백, 뒤는 상태로 처리한다.
- 대안: 이벤트가 있는 클래스와 없는 클래스를 분리. 이벤트를 추가할 때 부모 클래스를 바꿔야 해서 하나로 통일했다(사용자 결정).

### 9. 의존성 주입

`:app`의 `SmartStepsApplication`에서 Koin을 시작하고 모든 모듈 정의를 한 목록으로 조립한다. 각 모듈의 Koin 정의는 제공할 클래스가 생길 때 만든다. 이번 변경에서 목록은 비어 있다.

### 10. 저장 실패 화면

입력하던 시트나 다이얼로그를 닫지 않고 입력값을 유지한 채 T3 스낵바로 7번의 문구를 보여 준다. 이 변경에는 저장하는 화면이 없으므로 `docs/design/brief.md`의 상태 계획에만 추가하고, 시나리오는 각 화면의 명세에서 다룬다.

## Risks / Trade-offs

- [빈 모듈이 많아 빌드 구성이 느려질 수 있음] → 구성 캐시와 병렬 빌드가 이미 켜져 있다.
- [KSP 2.3.16, AGP 9.5.3, Kotlin 2.2.10 조합을 이 프로젝트에서 빌드해 보지 않음] → Room 플러그인을 다른 작업보다 먼저 연결한다. 실패하면 Kotlin 버전을 올린다.
- [Koin 4.2.2가 Kotlin 2.3으로 컴파일됨] → Kotlin 2.2 컴파일러는 한 단계 높은 2.3의 메타데이터를 읽을 수 있다. 문제가 생기면 Kotlin 2.1로 빌드된 4.1.1을 쓴다.
- [`Result`와 `Error`가 Kotlin 표준 이름과 겹침] → 직접 만든 타입을 명시적으로 import한다.
- [프로세스가 종료되면 보관하던 이벤트가 사라짐] → 잃어버리면 안 되는 정보는 이벤트가 아니라 상태나 DB에 둔다.
- [시트가 열린 동안 스낵바가 시트에 가려질 수 있음] → 디자인 시스템 변경에서 스낵바를 시트 위에 표시하는 방법을 정한다.

## 참고 문서

2026-12-22에 확인했다.

1. [KSP 릴리스](https://github.com/google/ksp/releases)
2. [내장 Kotlin으로 이전](https://developer.android.com/build/migrate-to-built-in-kotlin)
3. [Room 3 릴리스 노트](https://developer.android.com/jetpack/androidx/releases/room3)
4. [Room 2 릴리스 노트](https://developer.android.com/jetpack/androidx/releases/room)
