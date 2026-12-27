# 東方風神録 ～ Mountain of Faith — Android ネイティブ移植 / Android Port (TH10)

**这是 MinadukiTouka 制作的《东方风神录 ～ Mountain of Faith》（东方 Project 第 10 作，TH10，Touhou 10）的 Android 原生移植。**
**This is an unofficial Android native port of Touhou 10: Mountain of Faith (東方風神録 ～ Mountain of Faith), made by MinadukiTouka.**
**本プロジェクトは MinadukiTouka による『東方風神録 ～ Mountain of Faith』（東方 Project 第10作・TH10）の Android ネイティブ移植です。**

| 项目 / Item | 内容 |
| --- | --- |
| 名称 / Title | 東方風神録 ～ Mountain of Faith（Touhou 10 / TH10）Android Port |
| 作者 / Author | **MinadukiTouka** |
| 包名 / Package | `com.zun.th10` |
| 类型 / Type | 非官方、非盈利的粉丝移植；C++ 原生重写 + SDL2 + OpenGL ES 3，**不是模拟器** |
| 平台 / Platform | Android 5.0+（arm64-v8a，OpenGL ES 3.0） |
| 源码 / Source | https://github.com/MinadukiTouka/th10 |
| 下载 / Releases | https://github.com/MinadukiTouka/th10/releases |
| 测试与交流 QQ 群 / QQ group | **1074127230** |

---

## 简体中文

**东方风神录 ～ Mountain of Faith** 是上海爱丽丝幻乐团（Team Shanghai Alice / ZUN）2007 年发行的东方 Project 第 10 作。
本移植是非官方、非盈利的粉丝项目：游戏逻辑用 C++ 重写，画面上用 SDL2 + OpenGL ES 3 原生渲染，
在 Android 上直接运行。包名 `com.zun.th10`，支持 Android 5.0 及以上（arm64-v8a，需要 OpenGL ES 3.0）。

- 源码：<https://github.com/MinadukiTouka/th10>
- 下载：<https://github.com/MinadukiTouka/th10/releases>
- 测试与交流 QQ 群：**1074127230**

### 安装

1. 安装 APK：`th10-1.5.0-android-apk.apk`（约 14 MB）。
2. 自备正版 1.00a 的 `th10.dat` 与 `thbgm.dat`，用 **MT 管理器**（或其它能访问 `Android/data` 的文件管理器）
   放进应用的私有目录：

   ```
   Android/data/com.zun.th10/files/th10/th10.dat
   Android/data/com.zun.th10/files/th10/thbgm.dat
   ```

3. 打开应用，启动器显示「已找到游戏数据」后点「开始游戏」。

应用**不申请存储权限**，所以不会出现权限弹窗；直接把文件放进上面的目录即可，
不需要放进 `Download/` 之类的公共目录。会用 adb 的话也可以：

```bash
adb push th10.dat thbgm.dat /sdcard/Android/data/com.zun.th10/files/th10/
```

### 特性

- **触控**：任意位置拖动移动（模拟量位移、方向跟手、斜向不减速），按住即射击（松手后 180 ms 尾），
  第二根手指低速，菜单滑动 / 点按 / 双指返回
- **移植菜单**：点按 `≡` 打开 TH08 风格的移植菜单（压暗画面 + 居中深色面板，游戏暂停）：
  继续游戏 / 屏幕触屏按键 / 版本号；Esc、Back 逐级返回。圆 `Esc` 只发 Esc（不再长按）
- **可选触屏按键（1.5.0）**：默认关闭，在「屏幕触屏按键…」页开总开关。动作为 `Z` 射击、`B` Bomb、
  `Shift` 低速、**摇杆**（左下，拖动 8 向移动）、`Enter` 确认、`跳过` 对话；可逐个显示/隐藏、拖动位置、
  调大小/透明度、恢复默认。默认布局显示 Z / B / Shift / 摇杆；编辑时选中 Z 的高光为浅草绿（其余粉色）
- **两种操纵方案**：默认隔离——开触屏按键时只走按键/摇杆方案，拖动/双指/黑边手势停用；
  触屏按键页可开「同时启用两种操纵方案」并用两套；此时若 Z 键显示，手势的自动射击停用
  （拖动移动、双指低速、黑边 Bomb 仍有效）
- **Bomb**：点优势手一侧的黑边（右手右侧 / 左手左侧）
- **惯用手切换**：右手（Esc 左上 / Bomb 右侧）或左手（Esc 右上 / Bomb 左侧），启动器里切换
- **启动器多语言**：设置页最上方常驻 **🌐 Language** 入口（固定英文，任何人一眼能认），
  可选 跟随系统 / 中文 / 日本語 / English / Русский / Español / Português（语言名都以本语言书写）
- **官网**：启动界面最下方是移植站链接 <https://minadukitouka.github.io/touka-touhou-droid/>（点击打开）
- **游戏内语言**：启动器里可选 日本語 / English / 简体中文。日文 `th10.dat` 是基底，
  英文与中文为差异包 `th10_en.dat` / `th10_zh.dat`（只含与基底不同的文件）；繁体数据不完整，1.4.1 起移除该选项
- **Esc**：圆「Esc」= 键盘 Esc，Back 键同 Esc；细「≡」= 移植菜单（Android MENU 键同）；没有退出按钮，回桌面用 Home
- **字体内置**：公开包自带 `msgothic.ttc`，不依赖系统字体
- **60 fps 固定节奏**：在 90 Hz / 120 Hz 屏幕上请求并锁定 60 Hz

### 操作

| 操作 | 作用 |
| --- | --- |
| 任意位置**拖动** | 自机跟手移动 |
| 按住 | 射击 |
| **第二根手指**按住 | 低速（Focus） |
| 点**优势手一侧黑边** | 放 Bomb |
| **≡** | 移植菜单（暂停；继续游戏 / 屏幕触屏按键） |
| 圆形 **Esc** / Back 键 | 暂停 / 返回 / 取消 |
| 触屏按键（可选） | `Z` 射击、`B` Bomb、`Shift` 低速、摇杆移动、`Enter` 确认、`跳过` 对话 |
| 菜单滑动 / 点按 / 双指点击 | 移动光标 / 确认 / 返回 |
| 对话 | 点按推进，按住 0.5 秒跳过 |

键盘：方向键移动，`Z` 射击，`X` Bomb，`Shift` 低速，`Esc` 暂停。

### 构建

- 原生层：`ndk-build`（SDL2 2.32.10 + FreeType 2.15.0 + 游戏 + host）→ `libmain.so`
- 打包：Gradle 9.8.2 + AGP 9.4.1 + JDK 17，NDK r27b，minSdk 21 / target 36，arm64-v8a
- 当前版本 [v1.5.0](https://github.com/MinadukiTouka/th10/releases/tag/v1.5.0)
- 公开包只内置字体（约 14 MB）；另有内置全部数据的 `-full` 自用包（约 489 MB），不对外提供

### 性能与已知问题

目标是稳定 60 fps（请求 60 Hz 模式 + 最近 tick 累加 + 每帧最多补 2 tick），在 OnePlus PJE110 上可以跑满。
在 GPU 较弱的机器（如荣耀 JDY-AN00 / Mali-G57）上，画面特效密集时会掉帧（boss 光轮、符卡演出、
自机死亡闪烁、敌机受击闪烁等）。已定位为**渲染提交开销**：同一场景关掉 GL 提交后 `step` 从约 20 ms
降到约 2 ms，游戏逻辑本身只占 2–3 ms；draw call 从 ~30 涨到 ~110 时帧率从 60 掉到 12–15。
**1.1.0 已把这条修掉**：整帧的顶点数据只上传一次、draw 命令排队回放，每帧缓冲上传从 36–75 次降到 1 次，提交耗时从 15–25 ms 降到 2–3 ms，特效场景在 Adreno 740 上稳定 60 fps。1.0.6a 的 uniform 打包（调用约减 30%）和 1.0.6b 的顶点环形缓冲（更慢，已回退）是这之前的两次尝试。

运行时诊断：日志在 `Android/data/com.zun.th10/files/th10-save/th10-android.log`，每 600 帧或 5 秒一行。

### 已验证设备

| 设备 | 系统 | 结果 |
| --- | --- | --- |
| OnePlus PJE110 | Android 16，120 Hz 面板 | 60 fps、触控与黑边拖动、左右手 Bomb、Esc/Back、存档、BGM 正常 |
| 荣耀 JDY-AN00 | Android 14，90 Hz 面板 | 轻场景 60 fps；特效密集场景掉帧 |

### 版本历史

| 版本 | 内容 |
| --- | --- |
| `1.0.0` | 首个可运行版本 |
| `1.0.1` | 60 fps 节奏修正、Back 键映射 Esc、启动自检 |
| [`1.0.2`](https://github.com/MinadukiTouka/th10/releases/tag/v1.0.2) | 圆形「Esc」按钮、拖进黑边修复、Bomb 与惯用手、公开包 / `-full` 分包（历史版本） |
| `1.0.5` | 恢复 1.0.3 的节奏策略，加入逐帧诊断 |
| `1.0.6a` | 矩阵 / 向量打包上传（实验） |
| **`1.1.0`** | 整帧一次顶点上传（draw 命令队列）、作弊移动开关、回放改 .rpyv 旁挂 |
| `1.0.6b` | 顶点环形缓冲（实验，已回退） |
| **`1.2.x`** | 启动器「游戏内语言」：日本語 / English / 简体中文（繁体数据不完整，1.4.1 移除）；英文与中文采用「日文基底 + 差异包」（`th10_en.dat` / `th10_zh.dat`） |
| **`1.3.x`** | 启动界面多语言（跟随系统 / 中 / 日 / 英 / 俄 / 西 / 葡），🌐 语言切换置于最上方 |
| **`1.4.x`** | minSdk 21（Android 5.0+）；修复语言差异包不生效（简中/英文显示日文），移除不完整的繁体选项；🌐 常驻入口与官网链接 |
| **`1.5.0`** | TH08 风格移植菜单（点按 `≡` 打开）；TH15 触屏按键浮层（`Z` / `B` / `Shift` / 摇杆 / `Enter` / `跳过`，可编辑布局，选中 Z 浅草绿高光）；两种操纵方案默认隔离 + 「同时启用两种操纵方案」；both+Z 时禁用手势自动射击；`PointerHandles` 每面释放、文字与渲染优化 |

---

## English

**Touhou 10: Mountain of Faith** is the 10th Touhou Project game, released in 2007 by Team Shanghai Alice / ZUN.
This is an unofficial, non-commercial fan port: the game logic is rewritten in C++ and rendered natively with
SDL2 + OpenGL ES 3, running directly on Android. Package name `com.zun.th10`, Android 5.0+ (arm64-v8a, OpenGL ES 3.0 required).

- Source: <https://github.com/MinadukiTouka/th10>
- Downloads: <https://github.com/MinadukiTouka/th10/releases>
- Test / chat QQ group: **1074127230**

### Install

1. Install `th10-1.5.0-android-apk.apk` (about 14 MB).
2. Take `th10.dat` and `thbgm.dat` from your own copy of the 1.00a release and copy them into the app's
   private folder with **MT Manager** (or any file manager that can reach `Android/data`):

   ```
   Android/data/com.zun.th10/files/th10/th10.dat
   Android/data/com.zun.th10/files/th10/thbgm.dat
   ```

3. Launch the app; press **Start** once the launcher reports that the data was found.

The app **does not request storage permission**, so no permission dialog ever appears; putting the files in
the folder above is all that is needed — a public folder such as `Download/` is not used. With adb:

```bash
adb push th10.dat thbgm.dat /sdcard/Android/data/com.zun.th10/files/th10/
```

### Features

- **Touch**: drag anywhere to move (analog, follows the finger, no diagonal slowdown), hold to shoot
  (180 ms tail after release), a second finger for focus, swipe / tap / two-finger-tap in menus
- **Port menu**: tap `≡` to open the TH08-style port menu (dimmed frame + centered dark panel, game paused):
  Resume game / On-screen touch buttons / version. Esc or Back step back. The round `Esc` only sends Escape
- **Optional touch buttons (1.5.0)**: off by default; switch on in the port menu's On-screen touch buttons page.
  Actions: `Z` Shot, `B` Bomb, `Shift` Focus, a **joystick** (bottom-left, 8-way drag to move), `Enter` Confirm,
  `Skip` dialogue; each can be shown/hidden, dragged, resized, made translucent, reset. Default layout:
  Z / B / Shift / joystick. While editing, the selected Z gets a light grass green highlight (others pink)
- **Two control schemes**: isolated by default — with the touch buttons on, only the button/joystick scheme is
  live and drag / two-finger / black-bar gestures are off. The touch page has "Use both control schemes
  together" to run both; with both on and a visible Z, the gesture scheme's auto-shoot is off
  (drag move, two-finger focus and black-bar Bomb still work)
- **Bomb**: tap the black bar on your dominant-hand side (right for right-handed, left for left-handed)
- **Handedness**: right-handed (Esc top-left, bomb on the right) or left-handed (Esc top-right, bomb on the
  left), switchable in the launcher
- **In-game language**: the launcher picks Japanese / English / Simplified Chinese. `th10.dat` (Japanese)
  is the base archive; English and Chinese are diff packs (`th10_en.dat` / `th10_zh.dat`) holding only the
  files that differ from it. Traditional Chinese data is incomplete, so the option was dropped in 1.4.1
- **Esc**: the round `Esc` sends Escape and Back does the same; the thin `≡` opens the port menu (Android
  MENU key too). There is no quit button — leave with Home
- **Multilingual launcher**: a permanent **🌐 Language** entry sits at the top of the settings page
  (always English, so anyone can find it) offering Follow system / 中文 / 日本語 / English / Русский /
  Español / Português, with each name in its own script
- **Official site**: the port's site link <https://minadukitouka.github.io/touka-touhou-droid/> is at the
  very bottom of the launcher and opens in the browser
- **Bundled font**: the public build ships `msgothic.ttc`, no system font required
- **Fixed 60 fps**: a 60 Hz mode is requested on 90 Hz / 120 Hz panels


### Controls

| Input | Action |
| --- | --- |
| Drag anywhere | Move |
| Hold | Shoot |
| Second finger | Focus (slow) |
| Tap the dominant-hand black bar | Bomb |
| `≡` | Port menu (pause; Resume game / On-screen touch buttons) |
| Round `Esc` / Back key | Pause / back / cancel |
| Touch buttons (optional) | `Z` Shot, `B` Bomb, `Shift` Focus, joystick move, `Enter` Confirm, `Skip` dialogue |
| Menu: swipe / tap / two-finger tap | Move cursor / confirm / back |
| Dialogue: tap / hold 0.5 s | Advance / skip |

Keyboard: arrows to move, `Z` shoot, `X` bomb, `Shift` focus, `Esc` pause.

### Build

- Native: `ndk-build` (SDL2 2.32.10 + FreeType 2.15.0 + game + host) → `libmain.so`
- Packaging: Gradle 9.8.2 + AGP 9.4.1 + JDK 17, NDK r27b, minSdk 21 / target 36, arm64-v8a
- Current release: [v1.5.0](https://github.com/MinadukiTouka/th10/releases/tag/v1.5.0)
- The public build bundles only the font (about 14 MB); a private `-full` build with all data
  (about 489 MB) is not distributed

### Performance and known issues

The target is a steady 60 fps (60 Hz mode request, nearest-tick accumulator, at most two ticks per frame),
which holds on a OnePlus PJE110. On weaker GPUs (e.g. Honor JDY-AN00 / Mali-G57) the frame rate drops in
effect-heavy scenes (boss light wheels, spell card effects, player death flash, enemy hit flash).
Measurements show this is **draw submission cost**: with GL submission disabled the same scene drops from
about 20 ms to about 2 ms per frame while the game logic itself needs 2–3 ms, and going from ~30 to ~110 draw
calls per frame takes the frame rate from 60 to 12–15. **1.1.0 fixes this**: the frame's vertex data is uploaded once and the draw commands are replayed in order - buffer uploads drop from 36-75 to 1 per frame and submission time from 15-25 ms to 2-3 ms, holding 60 fps in effect scenes on an Adreno 740. 1.0.6a packed uniforms (about 30 % fewer calls, no
visible change); 1.0.6b tried a vertex ring buffer (slower on that device, reverted).

Runtime diagnostics live in `Android/data/com.zun.th10/files/th10-save/th10-android.log`, one line every
600 frames or 5 seconds.

### Verified devices

| Device | OS | Result |
| --- | --- | --- |
| OnePlus PJE110 | Android 16, 120 Hz panel | 60 fps, touch and bar dragging, left/right bomb, Esc/Back, saves, BGM |
| Honor JDY-AN00 | Android 14, 90 Hz panel | 60 fps in light scenes; drops in effect-heavy scenes |

### Changelog

| Version | Notes |
| --- | --- |
| `1.0.0` | First playable build |
| `1.0.1` | 60 fps pacing fix, Back key mapped to Esc, startup diagnostics |
| [`1.0.2`](https://github.com/MinadukiTouka/th10/releases/tag/v1.0.2) | Round Esc button, drag-into-bar fix, bomb and handedness, public / `-full` split (historical) |
| `1.0.5` | Restored the 1.0.3 pacing strategy, per-frame diagnostics |
| `1.0.6a` | Packed matrix / vector uploads (experimental) |
| **`1.1.0`** | One vertex upload per frame (draw command queue), cheat-move option, .rpyv replay sidecar |
| `1.0.6b` | Vertex ring buffer (experimental, reverted) |
| **`1.2.x`** | In-game language switch; English and Chinese ship as diff packs over the Japanese base (`th10_en.dat` / `th10_zh.dat`) |
| **`1.3.x`** | Multilingual launcher (Follow system / 中文 / 日本語 / English / Русский / Español / Português), 🌐 switch at the top |
| **`1.4.x`** | minSdk 21 (Android 5.0+); fixed the language diff packs (Chinese/English showed Japanese), dropped incomplete Traditional Chinese; permanent 🌐 entry and official site link |
| **`1.5.0`** | TH08-style port menu (tap `≡`); TH15 touch-button overlay (`Z` / `B` / `Shift` / joystick / `Enter` / `Skip`, editable layout, light-grass-green highlight on the selected Z); control schemes isolated by default with an opt-in "Use both control schemes together" (a visible Z then turns gesture auto-shoot off); per-stage `PointerHandles` release; text/renderer optimizations |

---

## 日本語

『**東方風神録 ～ Mountain of Faith**』は、2007 年に上海アリス幻樂団（Team Shanghai Alice / ZUN）が発表した
東方 Project 第10作です。本プロジェクトは非公式・非営利のファンポートで、ゲームロジックを C++ で書き直し、
SDL2 + OpenGL ES 3 でネイティブに描画して Android 上で直接動作します。パッケージ名は `com.zun.th10`、
Android 5.0 以上（arm64-v8a、OpenGL ES 3.0 必須）に対応しています。

- ソース: <https://github.com/MinadukiTouka/th10>
- ダウンロード: <https://github.com/MinadukiTouka/th10/releases>
- テスト・交流用 QQ グループ: **1074127230**

### インストール

1. `th10-1.5.0-android-apk.apk`（約 14 MB）をインストールします。
2. 正規品 1.00a の `th10.dat` と `thbgm.dat` を用意し、**MT マネージャー**（`Android/data` にアクセスできる
   ファイルマネージャー）でアプリのプライベートフォルダへコピーします:

   ```
   Android/data/com.zun.th10/files/th10/th10.dat
   Android/data/com.zun.th10/files/th10/thbgm.dat
   ```

3. アプリを起動し、ランチャーに「ゲームデータが見つかりました」と表示されたら「開始」を押します。

本アプリは**ストレージ権限を要求しません**。そのため権限ダイアログは表示されず、上記フォルダへ直接
コピーするだけで動作します（`Download/` などの公開フォルダは使用しません）。adb を使う場合:

```bash
adb push th10.dat thbgm.dat /sdcard/Android/data/com.zun.th10/files/th10/
```

### 特徴

- **タッチ操作**: 画面のどこでもドラッグで移動（アナログ・指に追従・斜めも減速しない）、押し続けで射撃
  （離してから 180 ms 継続）、2本目の指で低速、メニューはスワイプ / タップ / 2本指タップ
- **移植メニュー**: `≡` をタップすると TH08 風の移植メニューが開きます（画面を暗くして中央にダークパネル、
  ゲームは一時停止）。「ゲームに戻る」/「画面タッチボタン…」/ バージョン。Esc・戻るで一段ずつ戻る。
  円形 `Esc` は Esc のみ（長押しなし）
- **画面タッチボタン（1.5.0・任意）**: 既定はオフ。「画面タッチボタン…」で総スイッチを入れると使えます。
  `Z` 射撃 / `B` ボム / `Shift` 低速 / **スティック**（左下・ドラッグで8方向移動）/ `Enter` 決定 / `スキップ`。
  個別の表示切替・ドラッグ移動・サイズ・透明度・初期化に対応。既定の表示は Z / B / Shift / スティック。
  編集中に選択した Z のハイライトは浅草色（他はピンク）
- **2つの操作方式**: 既定では分離——画面タッチボタンをオンにするとボタン／スティック方式のみになり、
  ドラッグ・2本指低速・黒帯ボムは無効。タッチボタン画面の「2つの操作方式を同時に使う」で併用できます。
  併用時、Z が表示されているとジェスチャーの自動射撃は停止（ドラッグ移動・2本指低速・黒帯ボムは有効）
- **ボム**: 利き手側の黒帯をタップ（右利きは右、左利きは左）
- **利き手切り替え**: 右利き（Esc 左上・ボム右）／左利き（Esc 右上・ボム左）をランチャーで切り替え
- **ゲーム内言語**: ランチャーで 日本語 / English / 簡体字 を選択。`th10.dat`（日本語）が基底で、
  英語と中国語は差分パック `th10_en.dat` / `th10_zh.dat`（基底と異なるファイルのみ収録）。
  繁体字データは不完全なため 1.4.1 で削除しました
- **Esc**: 円形の「Esc」は Esc、戻るキーも Esc。細い「≡」は移植メニューを開きます（Android の MENU キーも同じ）。
  終了ボタンはありません（ホームで抜けます）
- **ランチャーの多言語化**: 設定ページ最上部に **🌐 Language** を常設（常に英語表記なので誰でも見つけられます）。
  システムに従う / 中文 / 日本語 / English / Русский / Español / Português から選べます（各言語名はその言語で表記）
- **公式サイト**: 起動画面の最下部に移植サイト <https://minadukitouka.github.io/touka-touhou-droid/> への
  リンクがあり、タップでブラウザが開きます
- **フォント同梱**: 公開版には `msgothic.ttc` が入っており、システムフォント不要
- **60 fps 固定**: 90 Hz / 120 Hz の画面では 60 Hz モードを要求します

### 操作

| 操作 | 動作 |
| --- | --- |
| 任意の場所をドラッグ | 移動 |
| 押し続ける | 射撃 |
| 2本目の指 | 低速（集中） |
| 利き手側の黒帯をタップ | ボム |
| `≡` | 移植メニュー（ポーズ；ゲームに戻る / 画面タッチボタン） |
| 円形 `Esc` / 戻るキー | ポーズ / 戻る / キャンセル |
| 画面タッチボタン（任意） | `Z` 射撃、`B` ボム、`Shift` 低速、スティック移動、`Enter` 決定、`スキップ` |
| メニュー: スワイプ / タップ / 2本指タップ | カーソル / 決定 / 戻る |
| 会話: タップ / 0.5 秒押し | 進める / スキップ |

キーボード: 矢印キーで移動、`Z` 射撃、`X` ボム、`Shift` 低速、`Esc` ポーズ。

### ビルド

- ネイティブ層: `ndk-build`（SDL2 2.32.10 + FreeType 2.15.0 + ゲーム + host）→ `libmain.so`
- パッケージング: Gradle 9.8.2 + AGP 9.4.1 + JDK 17、NDK r27b、minSdk 21 / target 36、arm64-v8a
- 現行リリース: [v1.5.0](https://github.com/MinadukiTouka/th10/releases/tag/v1.5.0)
- 公開版はフォントのみ同梱（約 14 MB）。全データを同梱した `-full` 版（約 489 MB）は配布していません

### 性能と既知の問題

目標は 60 fps 固定（60 Hz モード要求、最近 tick 累積、1 フレーム最大 2 tick）で、OnePlus PJE110 では
安定します。GPU が弱い端末（Honor JDY-AN00 / Mali-G57 など）では、エフェクトが多い場面
（ボスの光輪、スペルカード演出、自機の死亡フラッシュ、敵の被弾フラッシュなど）でフレームレートが
低下します。計測の結果、原因は**描画コマンドの送信コスト**です: GL 送信を止めると同シーンで
1 フレームの `step` が約 20 ms から約 2 ms に下がり、ゲームロジック自体は 2–3 ms しか使いません。
draw call が ~30 から ~110 に増えると 60 fps が 12–15 fps まで落ちます。**1.1.0 で解消済み**: フレームの頂点データを 1 回だけアップロードし、描画コマンドを順に再生する方式に変更（バッファ転送 36–75 回 → 1 回、送信 15–25 ms → 2–3 ms、Adreno 740 ではエフェクト多用時も 60 fps）。1.0.6a で uniform の
パッキング（呼び出し約 30 % 削減、フレーム時間はほぼ変化なし）、1.0.6b で頂点リングバッファ
（この端末では遅くなったため撤回）を試しました。

実行時ログ: `Android/data/com.zun.th10/files/th10-save/th10-android.log`（600 フレームまたは 5 秒ごとに 1 行）。

### 動作確認済み端末

| 端末 | OS | 結果 |
| --- | --- | --- |
| OnePlus PJE110 | Android 16、120 Hz パネル | 60 fps、タッチ・黒帯ドラッグ、左右ボム、Esc/戻る、セーブ、BGM |
| Honor JDY-AN00 | Android 14、90 Hz パネル | 軽い場面では 60 fps、エフェクトが多い場面では低下 |

### 更新履歴

| バージョン | 内容 |
| --- | --- |
| `1.0.0` | 最初の動作版 |
| `1.0.1` | 60 fps ペーシング修正、戻るキーを Esc に、起動時診断 |
| [`1.0.2`](https://github.com/MinadukiTouka/th10/releases/tag/v1.0.2) | 円形「Esc」ボタン、黒帯ドラッグ修正、ボムと利き手、公開版 / `-full` 版の分離（過去のリリース） |
| `1.0.5` | 1.0.3 のペーシング方式に戻し、フレーム診断を追加 |
| `1.0.6a` | 行列・ベクトルのパッキング（実験） |
| **`1.1.0`** | 1 フレーム 1 回の頂点アップロード（描画コマンドキュー）、チート移動、.rpyv サイドカー |
| `1.0.6b` | 頂点リングバッファ（実験、撤回） |
| **`1.2.x`** | ゲーム内言語の切り替え。英語・中国語は日本語基底への差分パック（`th10_en.dat` / `th10_zh.dat`） |
| **`1.3.x`** | ランチャーの多言語化（システムに従う / 中文 / 日本語 / English / Русский / Español / Português）、🌐 を最上部に配置 |
| **`1.4.x`** | minSdk 21（Android 5.0+）；言語差分パックが効かない不具合（中国語・英語が日本語表示）を修正、不完全な繁体字を削除；🌐 常設入口と公式サイトリンク |
| **`1.5.0`** | TH08 風の移植メニュー（`≡` をタップで開く）；TH15 の画面タッチボタン層（`Z` / `B` / `Shift` / スティック / `Enter` / `スキップ`、レイアウト編集可、選択中の Z は浅草色ハイライト）；操作方式は既定で分離＋「2つの操作方式を同時に使う」；両方有効かつ Z 表示時はジェスチャーの自動射撃を停止；`PointerHandles` のステージ毎解放、文字・描画の最適化 |

---

## 免责声明 / Disclaimer / 免責事項

**中文**：本项目为非官方、非盈利的技术研究项目，与上海爱丽丝幻乐团及 ZUN 无任何关联。
《东方风神录 ～ Mountain of Faith.》的著作权归上海爱丽丝幻乐团及 ZUN 所有。
本仓库与公开 APK 均不包含任何原版游戏数据，使用者需自行合法持有原作。

**English**: This is an unofficial, non-commercial fan project, not affiliated with Team Shanghai
Alice or ZUN. Touhou 10 and all game assets belong to Team Shanghai Alice. Neither this repository
nor its public APKs contain any game data; users must own a legitimate copy of the original game.

**日本語**：本プロジェクトは非公式・非営利の技術研究プロジェクトであり、上海アリス幻樂団および
ZUN とは一切関係ありません。『東方風神録 ～ Mountain of Faith.』の著作権は上海アリス幻樂団に
帰属します。本リポジトリと公開 APK にはゲームデータを含みません。利用者は正規品を自身で
用意する必要があります。

## 许可与致谢 / License & Credits / ライセンスと謝辞

**中文**：代码以 MIT 许可提供。游戏逻辑重写来自 YomotsuHisami / Ritosa2333 的 th10，
`saekaze/th10-switch` 的 Switch 专属文件为 CC0 1.0，本 Android 后端同样以 MIT 提供。
依赖：SDL2（zlib）、FreeType（FTL / GPLv2 双许可）、miniaudio / stb（public domain / MIT-0）。
游戏文本与素材版权归上海爱丽丝幻乐团 / ZUN。上游 Switch 版说明保留在
[README-switch.md](README-switch.md)。

**English**: Code is MIT licensed. The rewritten game logic comes from YomotsuHisami / Ritosa2333's
th10; the Switch-only files of `saekaze/th10-switch` are CC0 1.0, and this Android backend is MIT as
well. Dependencies: SDL2 (zlib), FreeType (FTL / GPLv2), miniaudio / stb (public domain / MIT-0).
Game text and assets are © Team Shanghai Alice / ZUN. The upstream Switch README is kept in
[README-switch.md](README-switch.md).

**日本語**：コードは MIT ライセンスです。ゲームロジックの書き直しは YomotsuHisami / Ritosa2333 の
th10 に由来し、`saekaze/th10-switch` の Switch 専用ファイルは CC0 1.0、本 Android バックエンドも
MIT で提供します。依存: SDL2（zlib）、FreeType（FTL / GPLv2）、miniaudio / stb（public domain / MIT-0）。
ゲームテキストと素材の著作権は上海アリス幻樂団 / ZUN に帰属します。上流 Switch 版の README は
[README-switch.md](README-switch.md) に残しています。
