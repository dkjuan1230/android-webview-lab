# WebView Lab

An offline Android experiment in Java. Can a page finish loading and still look blank?

Run the three cases in one WebView. Compare the event times and the actual screen. The key comparison is **Control → Empty**. Both can report that a frame is ready, but only one contains a heading.

[Activity and callbacks](app/src/main/java/dev/sample/webviewlab/LabActivity.java) · [Diagnostic logic](app/src/main/java/dev/sample/webviewlab/Probe.java) · [Six JVM checks](checks/ProbeTest.java)

| Case | Change | Expected observation |
| --- | --- | --- |
| Control | Local HTML with a heading | Text on a mint background |
| Hidden | Same document, invisible view | Layout warning, no visible page |
| Empty | Visible view, no heading | Mint background, no text, visual state can still be ready |

The callback indicates that the current state is ready for a subsequent draw. It cannot tell whether the page contains useful content. A per-run URL and callback ID isolate late events when switching scenarios. The hidden case deliberately skips the visual callback. No network permission, JavaScript, remote pages, customer data or external logging.

## Run

Use JDK 17, Gradle 8.11.1, Android SDK 35 and an API 26+ device with WebView. Open this directory in Android Studio with a local Gradle installation or run `gradle :app:assembleDebug`. The first build may need to fetch Android Gradle Plugin 8.10.1.

## Local checks

```
javac -d out app/src/main/java/dev/sample/webviewlab/Probe.java checks/ProbeTest.java
java -cp out ProbeTest
```

These checks cover classification only. On a device, try Control → Hidden → Empty → Control rapidly. Verify that an earlier callback never replaces the last run and that rotating the device starts a clean control case.

## 日本語

同じ WebView で表示・非表示・本文なしの3条件を比較します。読み込み完了と、ユーザーが実際に内容を読める状態との違いを確認するためのサンプルです。

まず Control と Empty を切り替え、描画の準備が完了していても見出しが表示されないケースを確認します。次に Hidden を選び、ビュー自体が非表示の場合と比較します。ネットワーク接続は不要です。
