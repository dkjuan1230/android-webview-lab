# WebView Lab

[English](#english) · [日本語](#日本語) · [中文说明 · WebView 白屏排查](#中文说明)

## English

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

---

## 日本語

同じ WebView で表示・非表示・本文なしの3条件を比較します。読み込み完了と、ユーザーが実際に内容を読める状態との違いを確認するためのサンプルです。

まず Control と Empty を切り替え、描画の準備が完了していても見出しが表示されないケースを確認します。次に Hidden を選び、ビュー自体が非表示の場合と比較します。ネットワーク接続は不要です。

### 確認のポイント

**Control** では薄緑の背景と見出しが表示されます。**Empty** では背景だけが残り、描画の準備が完了しても本文はありません。**Hidden** ではビューを隠し、描画状態のコールバック登録を省きます。3つの状態を素早く切り替え、古い通知が最新の結果を上書きしないか確認してください。

JDK 17、Gradle 8.11.1、Android SDK 35 を用意し、`gradle :app:assembleDebug` でビルドします。WebView が使える API 26 以上の端末で実行できます。[判定処理](app/src/main/java/dev/sample/webviewlab/Probe.java)と[テスト](checks/ProbeTest.java)も参照してください。

---

## 中文说明

这个 Java 写的 Android 小实验用同一个 WebView 复现三种显示状态，帮助判断白屏发生在哪一层。所有页面都在本地，无需联网。

| 操作 | 屏幕上能看到什么？ | 排查方向 |
| --- | --- | --- |
| Control | 薄荷绿色背景和标题 | 用作正常显示的基准 |
| Hidden | 页面不可见 | 内容存在，但控件被隐藏。此场景主动跳过视觉状态回调。 |
| Empty | 只有薄荷绿色背景 | 控件可见，页面里没有标题，仍可能收到绘制就绪回调。 |

先比较 **Control → Empty**。回调只能说明当前状态已可用于后续绘制，无法证明用户看到了有用内容。再快速切换 **Control → Hidden → Empty → Control**，观察迟到的回调是否会覆盖最后一次结果。

使用 JDK 17、Gradle 8.11.1、Android SDK 35 和带 WebView 的 API 26 及以上设备。运行 `gradle :app:assembleDebug`。可对照[回调处理](app/src/main/java/dev/sample/webviewlab/LabActivity.java)、[判断逻辑](app/src/main/java/dev/sample/webviewlab/Probe.java)和[六个本地检查](checks/ProbeTest.java)。
