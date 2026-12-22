# Design

## Context

동기는 `proposal.md`의 Why를 참고한다. 설계에 영향을 주는 현재 상태는 다음과 같다.

- 테마 코드는 `:core:design-system`의 `Color.kt`, `Type.kt`, `Theme.kt`에 있고 값은 템플릿 그대로다. 쓰는 곳은 `:app`의 `MainActivity`뿐이다.
- Material 3는 1.4.0이다. 화면 모듈은 컨벤션 플러그인으로 이미 Material 3에 의존한다.
- pen의 색 변수는 `tokens.json`의 역할 색 32개와 라이트/다크 모두 일치한다.
- pen의 숫자 자간은 문자열마다 다르다(`4,712`는 +6.1, `5,200`은 +2.5). 자릿수가 같으면 결과 폭이 거의 같으므로, 고정폭 숫자를 흉내 낸 보정값으로 판단했다.
- minSdk는 26이라 글꼴 리소스를 그대로 쓸 수 있다.

## Goals / Non-Goals

**Goals:**

- Material 3 컴포넌트가 색을 따로 지정하지 않아도 디자인 색으로 나오게 한다.
- 숫자 전용 글꼴을 한글에 잘못 쓰기 어렵게 한다.
- `tokens.json`의 이름만 보고 코드의 이름을 찾을 수 있게 한다.

**Non-Goals:**

- `tokens.json`에서 Kotlin 코드를 생성하지 않는다. 값이 적고 디자인이 확정되어 생성 도구를 유지하는 비용이 더 크다.
- 개별 컴포넌트의 색과 모양은 정하지 않는다.
- `docs/design/design.html`은 다시 만들지 않는다.

## Decisions

### 1. Material 3 테마에 필요한 만큼만 확장한다

```
SmartStepsTheme { ... }
  |
  +-- MaterialTheme
  |     colorScheme   21 token roles + 27 filled slots
  |     typography    8 body-font styles
  |     shapes        4 radius steps
  |
  +-- SmartStepsTheme.colors    11 roles without a Material slot
  +-- SmartStepsTheme.numbers   5 number-font styles
```

이름이 같은 역할은 `MaterialTheme`에서만 읽고 `SmartStepsTheme`에 중복해서 두지 않는다. 확장 값은 `staticCompositionLocalOf`로 전달하고, 테마 밖에서 읽으면 오류를 낸다. 기본값을 두면 테마를 빠뜨린 화면이 라이트 색으로 조용히 나오기 때문이다.

`SmartStepsTheme`의 매개변수는 `darkTheme`(기본값은 시스템 설정)과 `content`만 둔다. `dynamicColor`는 옵션째 없앤다.

- 대안: 32개 역할을 모두 자체 테마로 만든다. 토큰 이름과 완전히 같아지지만 Material 컴포넌트마다 색을 넘겨야 하고, 빠뜨리면 보라색이 나온다. 사용자가 현재 방식을 선택했다.

### 2. 색 매핑

`primitives`의 원색은 모듈 안에서만 쓰도록 `internal`로 두고, 화면은 역할 이름으로만 색을 읽는다.

**그대로 넣는 21개:** `background`, `on-background`, `surface`, `on-surface`, `on-surface-variant`, `surface-container`, `surface-container-high`, `outline`, `outline-variant`, `error`와 `error-container` 계열 4개, `inverse-surface`, `on-inverse-surface`(Material 이름은 `inverseOnSurface`), `scrim`, `primary`와 `primary-container` 계열 4개, `inverse-primary`

**`SmartStepsTheme.colors`에 두는 11개:** `warning-container`, `success-container`, `info-container`와 각각의 `on-` 색, `focus-ring`, `progress`, `progress-track`, `field`, `on-field`

**디자인에 없어 채우는 27개:**

| Material 역할 | 넣을 값 |
|---|---|
| `secondary` 4개, `tertiary` 4개 | 같은 자리의 `primary` 계열 |
| `surfaceTint` | `primary` |
| `surfaceVariant`, `surfaceDim`, `surfaceContainerHighest` | `surface-container` |
| `surfaceBright`, `surfaceContainerLow`, `surfaceContainerLowest` | `surface` |
| `*Fixed` 3개 | `cobalt.100` |
| `*FixedDim` 3개 | `cobalt.200` |
| `on*Fixed` 3개 | `cobalt.900` |
| `on*FixedVariant` 3개 | `cobalt.800` |

48개를 모두 명시한다. 하나라도 빠뜨리면 Material의 기본 보라 계열이 들어간다.

디자인의 바텀시트, 드로어, 메뉴는 `surface-container-high`를 쓰지만 Material 바텀시트의 기본은 `surfaceContainerLow`다. 테마 값을 맞추려고 `surfaceContainerLow`의 뜻을 바꾸지 않고, 컴포넌트를 만들 때 색을 직접 지정한다.

비활성 투명도(38%, 30%, 12%)와 스크림 40%는 역할 색이 아니므로 컴포넌트에서 적용한다.

### 3. 글자 매핑

한글과 일반 글자는 `MaterialTheme.typography`에 넣는다.

| 토큰 | 크기/줄 높이, 굵기 | Material 3 |
|---|---|---|
| `headline-lg` (새로) | 30/40, 700 | `headlineMedium` |
| `headline` | 24/32, 700 | `headlineSmall` |
| `title` | 18/26, 700 | `titleLarge` |
| `title-sm` | 16/24, 700 | `titleMedium` |
| `body` | 16/25, 400 | `bodyLarge` |
| `body-sm` | 14/21, 400 | `bodyMedium` |
| `label` | 14/20, 600 | `labelLarge` |
| `caption` | 12/17, 500 | `bodySmall` |

다이얼로그 제목, 상단 바 제목, 버튼, 스낵바의 Material 기본 자리와 맞춘 배치다. 나머지 칸도 가까운 토큰으로 채운다. `display` 3개와 `headlineLarge`는 `headline-lg`, `titleSmall`은 `label`, `labelMedium`과 `labelSmall`은 `caption`이다.

숫자와 워드마크는 `SmartStepsTheme.numbers`에 `displayLg`, `display`, `displaySm`, `metric`, `wordmark`로 둔다. 모두 기울임이다. `Material`의 `display`에 넣지 않는 이유는 그 자리를 한글 제목에 쓰면 글꼴이 섞이기 때문이다.

- `wordmark`는 스플래시 기준 44/60, 굵기 800, 자간 -0.5로 추가한다. 드로어의 34는 드로어를 만들 때 크기만 바꿔 쓴다.
- `headline-lg`의 자간은 `headline`과 같은 -0.4로 한다.
- 화면에 쓰인 200, 94, 28은 자동 크기 조절의 결과로, 38, 22는 휠 선택기의 내부 값으로 보고 토큰에 넣지 않는다.

### 4. 자간, 줄 높이, 고정폭 숫자

- 크기와 줄 높이는 `sp`, 자간은 `토큰 자간 / 글자 크기`를 `em`으로 넣는다. 나중에 자동 크기 조절로 숫자가 줄어도 자간 비율이 유지된다.
- 숫자 스타일에는 `fontFeatureSettings = "tnum"`을 넣고 pen의 자간 값은 쓰지 않는다.
- 줄 높이는 가운데 정렬(`LineHeightStyle.Alignment.Center`, `Trim.None`)로 해서 CSS로 확정한 시안과 글자 위치를 맞춘다.

### 5. 글꼴은 앱에 포함한다

Google Fonts 공식 저장소(`google/fonts`)의 `ofl/ibmplexsanskr`과 `ofl/barlowcondensed`에서 받는다.

| 글꼴 | 파일 | 크기 |
|---|---|---|
| IBM Plex Sans KR | Regular, Medium, SemiBold, Bold | 약 11.4MB |
| Barlow Condensed | BoldItalic, ExtraBoldItalic | 약 0.2MB |

파일은 `res/font`에 소문자와 밑줄 이름으로 넣고, OFL 라이선스 2개는 앱에 함께 들어가도록 모듈의 `assets/licenses`에 둔다.

- 대안: Google Play 서비스로 내려받기. 앱은 작아지지만 첫 실행이나 오프라인에서 기본 글꼴이 보일 수 있다.
- 대안: 굵기를 400과 700으로 줄이기. 약 5.7MB를 아끼지만 `label`과 `caption`의 굵기가 디자인과 달라진다.

세 방식 중 모두 포함하는 쪽을 사용자가 선택했다.

### 6. 모서리 매핑

| 토큰 | Material 3 |
|---|---|
| `sm` 4 | `extraSmall` |
| `md` 6 | `small` |
| `lg` 8 | `medium` |
| `xl` 12 | `large`, `extraLarge` |

다이얼로그와 바텀시트의 Material 기본 모서리가 `extraLarge`라 디자인의 `xl`과 맞는다. `full`은 `CircleShape`를 쓴다.

### 7. 시작 창

시작 창은 Compose보다 먼저 그려지므로 `:app`의 XML 테마에서 정한다. 부모 테마와 `windowBackground` 색을 `values`와 `values-night`로 나눈다. 색은 `background` 토큰과 같은 값을 쓰고, 두 곳을 함께 고쳐야 한다는 주석을 남긴다. 템플릿의 보라, 청록 색 리소스는 쓰는 곳이 없어 지운다.

브랜드 색의 스플래시 화면은 스플래시를 만드는 변경에서 정한다.

## Risks / Trade-offs

- [앱이 약 11.6MB 커짐] → 오프라인에서 같은 모양을 보장하는 비용으로 받아들인다. 문제가 되면 굵기를 줄인다.
- [글꼴을 바꾸면 고정폭 숫자가 깨질 수 있음] → 포함한 Barlow Condensed 파일 2개에는 `tnum` 기능이 있음을 확인했다(2026-12-22). 글꼴을 바꿀 때 다시 확인한다.
- [`tokens.json`과 Kotlin 값이 어긋날 수 있음] → 검증에서 모든 역할 색과 글자 값을 대조한다. 이후 토큰을 바꿀 때는 두 곳을 함께 고친다.
- [Material 3를 올리면 새 색 역할이 생길 수 있음] → 버전을 올릴 때 `lightColorScheme`의 매개변수를 확인한다.
- [글자가 매우 커지면 `display` 숫자가 화면 폭을 넘음] → 홈 화면을 만들 때 자동 크기 조절로 한 줄을 유지한다. 이번 변경에는 큰 숫자를 쓰는 화면이 없다.
