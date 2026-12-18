# 와르르 이삿날

고양이 기사가 모는 트럭으로 이삿짐을 배달하는 한 손 운전 게임입니다. 언덕 앞에서 페달을 얼마나 일찍 떼느냐에 따라 같은 코스의 결과가 달라집니다.

## 운전 방법

1. 홈의 화살표로 코스를 고르고 **출발하기**를 누릅니다. 물음표에서 규칙을 다시 볼 수 있습니다.
2. 페달에 처음 손을 대면 시간이 흐릅니다. 꾹 누르면 가속하고 손을 떼면 감속합니다. 앞에 보이는 표지와 거리 안내를 보고 언덕에 닿기 전에 감속하세요.
3. 시속 36km를 넘으면 초과 속도의 제곱에 비례해 밧줄에 추가 하중이 걸립니다. 장력이 100% 이상으로 0.3초간 이어지면 맨 위 짐부터 하나씩 떨어집니다. 손을 떼도 이미 흔들린 짐은 바로 멈추지 않습니다. 한 번 떨어진 뒤 1초 동안은 추가 낙하를 막습니다.
4. 시간 안에 짐이 3개 이상 남아야 성공합니다. 5개 이상이면 별 두 개, 6개를 모두 지키고 목표 시간 안에 들어오면 별 세 개입니다. 점수는 짐 한 개당 1,000점에 남은 시간 1초당 10점을 더해 계산합니다.
5. 일시정지 버튼이나 뒤로 가기로 정차합니다. 다른 앱에서 돌아왔을 때는 **계속하기**를 눌러야 다시 움직입니다. 코스별 최고 점수와 별, 선택한 코스와 소리 설정은 기기에 저장됩니다. 앱 프로세스가 종료되면 주행 중인 판은 복원하지 않습니다.

| 코스 | 거리 | 제한 시간 | 별 세 개 목표 |
| --- | ---: | ---: | ---: |
| 햇살 골목 | 270 m | 42초 | 32초 |
| 노을 언덕 | 246 m | 40초 | 32초 |
| 달빛 고갯길 | 222 m | 39초 | 32초 |

### 1.2에서 달라진 점

주행 중에는 30초 길이의 피아노 곡이 반복됩니다. 정차하거나 다른 앱으로 전환하면 음악이 멈추고, 다시 주행하면 멈춘 곳에서 이어집니다. 버튼, 장력 경고, 짐 낙하, 성공, 실패 효과음도 바꿨습니다.

보고서의 코드 줄 번호와 실험 결과는 [1.1 소스 전체 보기](https://github.com/synex9744-spec/WarruruMove/tree/dad90ccd1187a48829e98db19ae62de1a619985a)에서 확인할 수 있습니다. 주행 규칙과 점수 계산은 1.1과 같습니다.

피아노는 Alexander Holm의 [Salamander Grand Piano](https://sfzinstruments.github.io/pianos/salamander/) 녹음 샘플의 음높이를 조절해 믹싱했습니다. [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/)

### 1.1에서 달라진 점

세 코스 모두 짐을 지키며 약 30초에 완주하도록 조정했습니다. 어려운 코스일수록 급한 언덕이 촘촘해 평균 속도를 낮춰야 합니다. 기록은 이전 코스와 분리해서 저장합니다.

`DeliveryTest.eachRoadCanBeFinishedIntact`는 속도가 상한에 닿으면 페달을 떼고 1.75m/s 낮아지면 다시 밟습니다. 아래는 120Hz로 계산한 결과입니다. 실제 손으로 달린 시간은 달라집니다.

| 코스 | 감속을 시작하는 속도 | 짐 6개 완주 | 계속 가속 시 4번째 낙하 |
| --- | ---: | ---: | ---: |
| 햇살 골목 | 10.5 m/s | 29.07초 | 10.45초 |
| 노을 언덕 | 8.8 m/s | 31.82초 | 7.58초 |
| 달빛 고갯길 | 8.2 m/s | 30.98초 | 6.92초 |

`RulesTest.starTargetsAreReachableOnEveryCourse`에서 완주 시간과 별 세 개를, `DeliveryTest.holdingPedalLosesFourItemsOnEveryRoad`에서 전속 주행 실패를 검사합니다. 보고서의 초기 주행과 정차 로그는 1.0(`30c82ca`)에서 수집했습니다. 이전 거리와 실험을 재현할 때는 아래의 해당 커밋을 사용하세요.

## Android Studio에서 실행

- `settings.gradle.kts`가 있는 이 폴더를 엽니다. ZIP을 받았다면 먼저 압축을 해제합니다.
- 빌드 확인 환경은 JDK 21, SDK Platform 37, Build Tools 36.0.0, Gradle Wrapper 9.6.0입니다. 첫 빌드에는 의존성 다운로드를 위한 인터넷 연결이 필요합니다.
- 설치 대상은 Android 8.0(API 26) 이상입니다. Android Studio에서 기기를 골라 **app**을 실행합니다. 앱 자체는 인터넷 연결이나 사용자 계정이 필요 없습니다.
- Windows 명령줄에서 다음과 같이 빌드할 수도 있습니다. macOS와 Linux에서는 `gradlew.bat` 대신 `./gradlew`를 사용합니다.

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

마지막 명령은 연결된 테스트용 기기에서 계측 테스트를 실행합니다. 설치 파일은 `app/build/outputs/apk/debug/app-debug.apk`에 생깁니다. 다른 PC에서 새로 빌드하면 디버그 서명 키가 달라 기존 APK 위에 설치할 수 없을 수 있습니다.

## 코드를 읽는 순서

`app/src/main/java/kr/warruru/move` 아래에 게임 코드가 있습니다.

| 파일 | 확인할 내용 |
| --- | --- |
| `MainActivity.kt`, `ui/MovingDay.kt` | 화면 진입, 백그라운드 전환, 가로·세로 배치와 팝업 |
| `MovingGame.kt` | 코스 선택과 조작, 정차와 재개, 기록 저장 |
| `GameLoop.kt` | 주행할 때만 등록하는 LaunchedEffect, 시작·종료 기록 |
| `game/Delivery.kt`, `game/Course.kt` | 프레임 간격을 틱으로 변환하는 방식과 언덕, 속도, 짐 판정 |
| `ui/Controls.kt`, `ui/Play.kt` | 입력, 속도계, 장력, 전방 안내와 코스 지도 |
| `ui/Street.kt`, `ui/Truck.kt`, `ui/Ink.kt` | 배경과 도로, 기울어지는 적재물, 떨어지는 물건을 그리는 과정 |
| `GameSounds.kt` | 주행 음악 반복 재생, 효과음 재생과 자원 해제 |

## 실행 이력 확인

Android Studio Logcat에서 `tag:Warruru`로 필터링하거나 `adb logcat -s Warruru:D`를 사용합니다. 다른 앱으로 전환한 다음 돌아와서 PAUSE, STOP, FOREGROUND, RESUME, START 순으로 같은 tick과 mm가 유지되는지 확인합니다. 일시정지 때는 취소로 종료하고 완주 또는 실패 때는 루프가 정상 종료됩니다.

## 비교 실험 재현

배포용 코드는 `main`입니다. 세 실험은 같은 기준 커밋 `b3b0b6e`에서 한 항목씩만 바꾼 독립 브랜치입니다. 실험용 버전은 비교가 목적이며 정상 게임에 합치지 않습니다.

| 브랜치 | 바꾼 항목 | 관찰 방법 |
| --- | --- | --- |
| `experiment/frame-count` | 첫 프레임 이후 매 프레임 두 틱으로 고정 | 4초에 30·60·90·120 Hz 입력을 각각 넣어 tick과 mm 비교 |
| `experiment/instant-drop` | 장력 유예를 36틱에서 1틱으로 단축 | 코스·목표 속도별 첫 낙하 지점과 남은 짐 비교 |
| `experiment/effect-key` | LaunchedEffect 키에 ride.ticks 추가 | 햇살 골목에서 약 3초간 페달을 누른 뒤 정차하고 BRAKE 직전 거리와 START·STOP 횟수 비교 |

이력까지 복원한 저장소에서 다음 예시처럼 비교용 작업 폴더를 따로 만들면 기존 소스가 바뀌지 않습니다. 원격의 이름은 `origin`으로 가정합니다.

```powershell
git worktree add --detach ../WarruruBaseline b3b0b6e
git worktree add --detach ../WarruruFrame origin/experiment/frame-count
git worktree add --detach ../WarruruGrace origin/experiment/instant-drop
git worktree add --detach ../WarruruKey origin/experiment/effect-key
```

첫 세 폴더 각각에서 다음 명령을 실행합니다. SDK 경로가 설정되지 않았다면 Android Studio로 각 폴더를 한 번 열거나 ANDROID_HOME을 설정합니다.

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "kr.warruru.move.game.MeasurementTest"
```

`app/build/test-results/testDebugUnitTest/TEST-kr.warruru.move.game.MeasurementTest.xml`의 `system-out`에서 FRAME, GRACE, RELEASE를 찾습니다. FRAME은 합성 시각을 넣은 실험입니다. GRACE에서 firstMm이 -1이면 낙하한 짐이 없습니다. 속도 단위는 m/s이고, 상한 15.0은 게임의 최고 속도 14.0을 넘으므로 계속 가속하는 조건입니다.

키 실험은 기준 폴더와 마지막 폴더에서 각각 앱을 실행해 확인합니다. 1080×2400 세로 기기에서 첫 코스를 선택하고 출발 준비를 마친 뒤 `adb shell input swipe 540 2110 540 2111 3000`으로 페달을 누를 수 있습니다. 다른 화면 크기에서는 좌표를 페달 중앙으로 조정합니다. 실제 프레임 간격에 따라 시작 횟수와 거리가 조금씩 달라집니다.
