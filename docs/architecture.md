# Architecture

## Dependencies

- feature는 domain과 core에 의존하고 data에는 의존하지 않는다.
- domain은 Android, Retrofit, kotlinx.serialization과 data, feature에 의존하지 않는다. 다른 domain과 `core/model`은 쓸 수 있다.
- feature끼리는 의존하지 않는다. 예외는 `feature/main`과 `app`이다.

## Adding a module

- feature, data 모듈은 `sopt("feature")`, domain 모듈은 `sopt("kotlin.jvm")`을 쓴다. Compose 화면이 있으면 `sopt("compose")`를 더한다.
- 딥링크를 받는 모듈은 `sopt("deeplink")`를 더한다.
- 새 data 모듈은 `app/build.gradle.kts`에, 새 feature 모듈은 `app`이나 `feature/main`에 추가한다.

## app

- 새 기능은 `app`에 넣지 않는다. 대신 `feature/<기능>` 모듈을 만든다.
- `app`의 기존 코드 구조는 새 코드의 본보기로 삼지 않는다.
