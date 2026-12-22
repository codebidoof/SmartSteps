# Tasks

## 1. 빌드 기반

- [x] 1.1 `gradle/libs.versions.toml`의 키를 kebab-case로 바꾸고 `design.md` 4번의 라이브러리와 플러그인을 추가한다
- [x] 1.2 `build-logic/convention`을 included build로 만들고 버전 카탈로그 접근자와 Android, Kotlin, 단위 테스트 공통 설정을 작성한다
- [x] 1.3 `room` 컨벤션 플러그인을 작성한다 (KSP, Room 3, 스키마 폴더)
- [x] 1.4 `core:database` 모듈을 만들고 `room` 플러그인을 적용한다
- [x] 1.5 나머지 기본 플러그인 `android.application`, `android.library`, `android.compose`, `jvm.library`를 작성한다
- [x] 1.6 기능용 플러그인 `feature.domain`, `feature.data`, `feature.presentation`을 작성한다
- [x] 1.7 `design.md` 2번의 표를 검사하는 모듈 의존 규칙을 작성하고 모든 컨벤션 플러그인에서 호출한다

## 2. 모듈 생성

- [x] 2.1 `core:domain`, `core:data`, `core:presentation`, `core:design-system`, `core:tracking` 모듈을 만든다
- [x] 2.2 `feature:profile`과 `feature:home`의 `domain`, `data`, `presentation` 모듈을 만든다
- [x] 2.3 `feature:coach`와 `feature:report`의 `domain`, `data`, `presentation` 모듈을 만든다
- [x] 2.4 `:app`에 `android.application` 플러그인을 적용하고 모든 모듈을 연결한다. SDK 버전과 릴리스 최적화 설정은 유지한다

## 3. 오류 처리

- [x] 3.1 `core:domain`에 `Result`, `Error`, `EmptyResult`와 확장 함수 `map`, `onSuccess`, `onFailure`, `asEmptyResult`를 추가한다
- [x] 3.2 `core:domain`에 `DataError.Local`(`DISK_FULL`, `UNKNOWN`)을 추가한다
- [x] 3.3 `core:database`에 `design.md` 6번의 표대로 예외를 바꾸는 `safeDatabaseCall`을 추가한다
- [x] 3.4 `core:presentation`에 `UiText`와 이를 문자열로 바꾸는 함수를 추가한다
- [x] 3.5 `core:presentation`에 오류 문구 리소스와 `DataError.Local.toUiText()`를 추가한다

## 4. 화면 상태 기반

- [x] 4.1 `core:presentation`에 `BaseViewModel`을 추가한다
- [x] 4.2 `core:presentation`에 화면이 보일 때만 이벤트를 수집하는 `ObserveAsEvents`를 추가한다

## 5. 앱 연결과 문서

- [x] 5.1 테마 코드를 `core:design-system`으로 옮기고 `MainActivity`가 옮긴 테마를 쓰게 한다. 색상과 글꼴 값은 바꾸지 않는다
- [x] 5.2 `SmartStepsApplication`에서 Koin을 시작하고 매니페스트에 등록한다
- [x] 5.3 템플릿 테스트 `ExampleUnitTest`와 `ExampleInstrumentedTest`를 제거한다
- [x] 5.4 `docs/design/brief.md`의 상태 계획에서 걸음 목표, 개인 설정, 걸음 수 편집에 저장 실패 상태(입력 유지, T3)를 추가하고 결정 로그에 기록한다

## 6. 검증

- [x] 6.1 모듈 의존 규칙의 단위 테스트를 작성한다. `module-boundaries`의 금지 시나리오와 `design.md` 2번의 허용 의존을 모두 다룬다
- [x] 6.2 `Result` 확장 함수의 단위 테스트를 작성한다
- [x] 6.3 `safeDatabaseCall`의 단위 테스트를 작성한다. 성공, 저장 공간 부족, 그 밖의 DB 오류, 취소, DB와 관계없는 예외를 다룬다
- [x] 6.4 오류 문구 매핑의 단위 테스트를 작성한다
- [x] 6.5 `BaseViewModel`의 단위 테스트를 작성한다. 초기 상태, 동시 상태 변경, 이벤트 순서, 받는 쪽이 없을 때의 보관, 중복 전달 없음을 다룬다
- [x] 6.6 `ObserveAsEvents`의 기기 테스트를 작성한다. 백그라운드에서 생긴 이벤트가 돌아왔을 때 한 번 전달되는지 다룬다
- [x] 6.7 `build-logic`을 포함한 전체 단위 테스트를 실행해 통과시킨다
- [x] 6.8 전체 모듈의 디버그 빌드와 `:app`의 릴리스 빌드를 실행해 통과시킨다
- [x] 6.9 `feature:home:presentation`에 `feature:home:data` 의존을 잠시 추가해 두 모듈의 경로가 담긴 메시지로 빌드가 실패하는지 확인하고 되돌린다
- [x] 6.10 에뮬레이터나 기기에서 6.6의 테스트를 통과시키고, 앱을 실행해 변경 전과 같은 화면이 라이트와 다크에서 나오는지 확인한다
