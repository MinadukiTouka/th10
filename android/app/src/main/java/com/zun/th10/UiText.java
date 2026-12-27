package com.zun.th10;

/**
 * Launcher UI strings. The in-game language is chosen separately; this only
 * controls the launcher itself, so a player who cannot read Chinese can still
 * find the language switch.
 */
final class UiText {
    final String appSubtitle;
    final String uiLanguageTitle;
    final String uiLanguageAuto;
    final String languageCard;
    final String play;
    final String recheck;
    final String handedLeft, handedRight, handedCard;
    final String cheatOn, cheatOff, cheatCard;
    final String inGameCard, inGameTitle, cancel;
    final String[] inGameOptions;
    final String statusFound, statusNoData, statusMissing;
    final String dataDirLabel, bgmLabel, bgmYes, bgmNo, fontLabel, fontYes, fontNo;
    final String langLabel, saveLabel, searchedLabel, bundledHint, packMissing;
    final String missingHint;
    final String progressPreparing, progressReady, progressPercent, progressFailed;
    final String help;
    final String siteLabel;

    private UiText(Builder b) {
        appSubtitle = b.appSubtitle;
        uiLanguageTitle = b.uiLanguageTitle;
        uiLanguageAuto = b.uiLanguageAuto;
        languageCard = b.languageCard;
        play = b.play;
        recheck = b.recheck;
        handedLeft = b.handedLeft;
        handedRight = b.handedRight;
        handedCard = b.handedCard;
        cheatOn = b.cheatOn;
        cheatOff = b.cheatOff;
        cheatCard = b.cheatCard;
        inGameCard = b.inGameCard;
        inGameTitle = b.inGameTitle;
        cancel = b.cancel;
        inGameOptions = b.inGameOptions;
        statusFound = b.statusFound;
        statusNoData = b.statusNoData;
        statusMissing = b.statusMissing;
        dataDirLabel = b.dataDirLabel;
        bgmLabel = b.bgmLabel;
        bgmYes = b.bgmYes;
        bgmNo = b.bgmNo;
        fontLabel = b.fontLabel;
        fontYes = b.fontYes;
        fontNo = b.fontNo;
        langLabel = b.langLabel;
        saveLabel = b.saveLabel;
        searchedLabel = b.searchedLabel;
        bundledHint = b.bundledHint;
        packMissing = b.packMissing;
        missingHint = b.missingHint;
        progressPreparing = b.progressPreparing;
        progressReady = b.progressReady;
        progressPercent = b.progressPercent;
        progressFailed = b.progressFailed;
        help = b.help;
        siteLabel = b.siteLabel;
    }

    private static final class Builder {
        String appSubtitle, uiLanguageTitle, uiLanguageAuto, languageCard, play, recheck;
        String handedLeft, handedRight, handedCard, cheatOn, cheatOff, cheatCard;
        String inGameCard, inGameTitle, cancel;
        String[] inGameOptions;
        String statusFound, statusNoData, statusMissing;
        String dataDirLabel, bgmLabel, bgmYes, bgmNo, fontLabel, fontYes, fontNo;
        String langLabel, saveLabel, searchedLabel, bundledHint, packMissing, missingHint;
        String progressPreparing, progressReady, progressPercent, progressFailed;
        String help;
        String siteLabel;
        Builder app(String s) { appSubtitle = s; return this; }
        Builder ui(String a, String b) { uiLanguageTitle = a; uiLanguageAuto = b; return this; }
        Builder cards(String language, String play, String recheck) { languageCard = language; this.play = play; this.recheck = recheck; return this; }
        Builder handed(String left, String right, String card) { handedLeft = left; handedRight = right; handedCard = card; return this; }
        Builder cheat(String on, String off, String card) { cheatOn = on; cheatOff = off; cheatCard = card; return this; }
        Builder inGame(String card, String title, String cancel, String[] options) {
            inGameCard = card; inGameTitle = title; this.cancel = cancel; inGameOptions = options; return this;
        }
        Builder status(String found, String noData, String missing) { statusFound = found; statusNoData = noData; statusMissing = missing; return this; }
        Builder detail(String data, String bgm, String bgmYes, String bgmNo, String font, String fontYes, String fontNo) {
            dataDirLabel = data; bgmLabel = bgm; this.bgmYes = bgmYes; this.bgmNo = bgmNo;
            fontLabel = font; this.fontYes = fontYes; this.fontNo = fontNo; return this;
        }
        Builder misc(String lang, String save, String searched, String bundled, String packMissing, String missingHint) {
            langLabel = lang; saveLabel = save; searchedLabel = searched; bundledHint = bundled;
            this.packMissing = packMissing; this.missingHint = missingHint; return this;
        }
        Builder progress(String preparing, String ready, String percent, String failed) {
            progressPreparing = preparing; progressReady = ready; progressPercent = percent; progressFailed = failed; return this;
        }
        Builder help(String s) { help = s; return this; }
        Builder site(String s) { siteLabel = s; return this; }
        UiText build() { return new UiText(this); }
    }

    static UiText forCode(String code) {
        switch (code) {
            case "ja": return JA;
            case "ru": return RU;
            case "es": return ES;
            case "pt": return PT;
            case "en": return EN;
            default: return ZH;
        }
    }

    static final UiText ZH = new Builder()
            .app("Android 移植 · 原版 1.00a 数据")
            .ui("界面语言", "跟随系统")
            .cards("界面语言", "开始游戏", "重新检查")
            .handed("左手", "右手", "触屏惯用手：%s（Esc %s / Bomb %s）")
            .cheat("开启（自机不限速）", "关闭（原版速度）", "作弊移动：%s")
            .inGame("游戏内语言", "游戏内语言", "取消",
                    new String[]{"日本語（原版）", "English（官方英文）", "简体中文（汉化版）", "繁體中文（汉化版 · 部分簡體）"})
            .status("已找到游戏数据", "找不到游戏数据（th10.dat）", "缺少 %s")
            .detail("数据目录：", "thbgm.dat：", "有（可播放 BGM）", "缺失（游戏可运行但无声）",
                    "msgothic.ttc：", "有", "无（使用系统 CJK 字体）")
            .misc("当前语言：", "存档目录：", "已查找：",
                    "本 APK 内置了数据，点「开始游戏」会先释放到应用目录。",
                    "  ← 语言包缺失",
                    "当前语言（%s）需要把 %s 放进：\n%s\n\n可以在上面「界面语言」旁边的「游戏内语言」换回日本語，或用 MT 管理器放入对应的 dat。")
            .progress("准备释放内置数据…", "内置数据已就绪", "释放 %s：%d%%", "释放失败：%s")
            .help("把 th10.dat 与 thbgm.dat 用 MT 管理器（或其它能访问 Android/data 的文件管理器）放进：\n"
                    + "/sdcard/Android/data/com.zun.th10/files/th10/\n"
                    + "应用不申请存储权限，所以不会弹权限框；也可以用 adb push 推到同一路径。\n"
                    + "游戏内语言：th10.dat 是日文基底（必需）；英文差异包 th10_en.dat、简繁差异包 th10_zh.dat\n"
                    + "（由官方英文版与汉化版的完整 dat 与日文版逐文件比对合并而来，只含不同的文件）放进同一目录后，\n"
                    + "在「游戏内语言」里选即可。\n"
                    + "存档（scoreth10.dat、th10.cfg、replay/）写在 /sdcard/Android/data/com.zun.th10/files/th10-save/。\n\n"
                    + "触屏：按住拖动移动并射击，第二根手指 = 低速。\n"
                    + "Bomb = 点画面一侧的黑边（右手模式在右侧，左手模式在左侧）。\n"
                    + "「≡」打开移植菜单（继续游戏 / 屏幕触屏按键）；圆形「Esc」和 Back 键 = Esc。没有退出按钮，回桌面用 Home。")
            .site("官网")
            .build();

    static final UiText EN = new Builder()
            .app("Android port · original 1.00a data")
            .ui("Launcher language", "Follow system")
            .cards("Launcher language", "Start game", "Check again")
            .handed("left", "right", "Touch handedness: %s (Esc %s / Bomb %s)")
            .cheat("on (no speed limit)", "off (original speed)", "Cheat movement: %s")
            .inGame("In-game language", "In-game language", "Cancel",
                    new String[]{"Japanese (original)", "English (official)", "Simplified Chinese (fan patch)",
                                 "Traditional Chinese (fan patch · partly simplified)"})
            .status("Game data found", "Game data not found (th10.dat)", "Missing %s")
            .detail("Data folder: ", "thbgm.dat: ", "present (BGM available)", "missing (game runs without music)",
                    "msgothic.ttc: ", "present", "missing (system CJK font is used)")
            .misc("Current language: ", "Save folder: ", "Searched: ",
                    "This APK bundles the game data; tapping Start unpacks it into the app folder first.",
                    "  <- language pack missing",
                    "The current language (%s) needs %s in:\n%s\n\nPick Japanese again in In-game language, or copy the dat there with a file manager.")
            .progress("Unpacking bundled data…", "Bundled data ready", "Unpacking %s: %d%%", "Unpack failed: %s")
            .help("Copy th10.dat and thbgm.dat into:\n"
                    + "/sdcard/Android/data/com.zun.th10/files/th10/\n"
                    + "The app requests no storage permission. adb push to the same folder works too.\n"
                    + "In-game language: th10.dat is the Japanese base (required); th10_en.dat (English) and\n"
                    + "th10_zh.dat (Chinese, simplified and traditional) are diff packs that only contain the\n"
                    + "files differing from the base. Put them in the same folder and pick a language above.\n"
                    + "Saves (scoreth10.dat, th10.cfg, replay/) go to /sdcard/Android/data/com.zun.th10/files/th10-save/.\n\n"
                    + "Touch: drag to move and shoot, a second finger focuses.\n"
                    + "Bomb: tap the black bar on your dominant-hand side (right side when right-handed).\n"
                    + "≡ opens the port menu (Resume game / On-screen touch buttons); round Esc and Back send Escape. Quit with Home.")
            .site("Official site")
            .build();

    static final UiText JA = new Builder()
            .app("Android 移植 · オリジナル 1.00a データ")
            .ui("ランチャー言語", "システムに従う")
            .cards("ランチャー言語", "ゲーム開始", "再確認")
            .handed("左", "右", "タッチの利き手：%s（Esc %s / ボム %s）")
            .cheat("オン（速度制限なし）", "オフ（原作どおり）", "チート移動：%s")
            .inGame("ゲーム内言語", "ゲーム内言語", "キャンセル",
                    new String[]{"日本語（オリジナル）", "English（公式英語版）", "簡体字中国語（中国語化版）",
                                 "繁体字中国語（中国語化版・一部簡体字）"})
            .status("ゲームデータを検出しました", "ゲームデータが見つかりません（th10.dat）", "%s がありません")
            .detail("データフォルダ：", "thbgm.dat：", "あり（BGM 再生可）", "なし（BGM なしで動作）",
                    "msgothic.ttc：", "あり", "なし（システム CJK フォントを使用）")
            .misc("現在の言語：", "セーブフォルダ：", "検索した場所：",
                    "この APK はデータを内蔵しています。「ゲーム開始」でアプリ領域に展開します。",
                    "  ← 言語パックがありません",
                    "現在の言語（%s）には %s が必要です。次のフォルダに置いてください：\n%s\n\n"
                            + "「ゲーム内言語」で日本語に戻すか、ファイルマネージャーで dat をコピーしてください。")
            .progress("内蔵データを展開しています…", "内蔵データの準備が完了しました", "%s を展開中：%d%%", "展開に失敗しました：%s")
            .help("th10.dat と thbgm.dat を次のフォルダに置いてください：\n"
                    + "/sdcard/Android/data/com.zun.th10/files/th10/\n"
                    + "アプリはストレージ権限を要求しないため、権限ダイアログは出ません。adb push でも同じ場所に置けます。\n"
                    + "ゲーム内言語：th10.dat が日本語の基底（必須）。th10_en.dat（英語）と th10_zh.dat（中国語・簡体/繁体）は\n"
                    + "基底と異なるファイルだけを含む差分パックです。同じフォルダに置いて上の項目から選んでください。\n"
                    + "セーブ（scoreth10.dat、th10.cfg、replay/）は /sdcard/Android/data/com.zun.th10/files/th10-save/ に保存されます。\n\n"
                    + "タッチ：ドラッグで移動と射撃、2本目の指で低速。\n"
                    + "ボム：利き手側の黒帯をタップ（右利きなら右側）。\n"
                    + "「≡」は移植メニュー（ゲームに戻る / 画面タッチボタン）、円形「Esc」と戻るキーは Esc です。終了はホームで。")
            .site("公式サイト")
            .build();

    static final UiText RU = new Builder()
            .app("Порт для Android · данные оригинала 1.00a")
            .ui("Язык лаунчера", "Как в системе")
            .cards("Язык лаунчера", "Начать игру", "Проверить снова")
            .handed("левая", "правая", "Ведущая рука: %s (Esc %s / бомба %s)")
            .cheat("вкл. (без ограничения скорости)", "выкл. (как в оригинале)", "Чит-движение: %s")
            .inGame("Язык игры", "Язык игры", "Отмена",
                    new String[]{"日本語 (оригинал)", "English (официальный)", "简体中文 (фанатский перевод)",
                                 "繁體中文 (фанатский перевод · частично упрощённый)"})
            .status("Данные игры найдены", "Данные игры не найдены (th10.dat)", "Нет файла %s")
            .detail("Папка данных: ", "thbgm.dat: ", "есть (музыка доступна)", "нет (игра без музыки)",
                    "msgothic.ttc: ", "есть", "нет (используется системный шрифт CJK)")
            .misc("Текущий язык: ", "Папка сохранений: ", "Проверено: ",
                    "В этом APK есть данные игры; при запуске они распакуются в папку приложения.",
                    "  <- языковой пакет отсутствует",
                    "Для языка (%s) нужен файл %s в папке:\n%s\n\nВерните японский в «Язык игры» или скопируйте dat файловым менеджером.")
            .progress("Распаковка встроенных данных…", "Встроенные данные готовы", "Распаковка %s: %d%%", "Ошибка распаковки: %s")
            .help("Скопируйте th10.dat и thbgm.dat в папку:\n"
                    + "/sdcard/Android/data/com.zun.th10/files/th10/\n"
                    + "Приложение не запрашивает доступ к хранилищу. Можно также использовать adb push.\n"
                    + "Язык игры: th10.dat — японская база (обязательно); th10_en.dat (английский) и th10_zh.dat\n"
                    + "(китайский, упрощённый и традиционный) — пакеты различий, содержат только отличающиеся файлы.\n"
                    + "Сохранения (scoreth10.dat, th10.cfg, replay/) пишутся в /sdcard/Android/data/com.zun.th10/files/th10-save/.\n\n"
                    + "Сенсор: перетаскивание — движение и стрельба, второй палец — фокус.\n"
                    + "Бомба: нажмите на чёрную полосу со стороны ведущей руки.\n"
                    + "≡ открывает меню порта (продолжить / экранные кнопки), круглая Esc и Back — Escape. Выход — Home.")
            .site("Официальный сайт")
            .build();

    static final UiText ES = new Builder()
            .app("Port para Android · datos originales 1.00a")
            .ui("Idioma del lanzador", "Según el sistema")
            .cards("Idioma del lanzador", "Iniciar juego", "Comprobar de nuevo")
            .handed("izquierda", "derecha", "Mano táctil: %s (Esc %s / bomba %s)")
            .cheat("activado (sin límite de velocidad)", "desactivado (velocidad original)", "Movimiento trampa: %s")
            .inGame("Idioma del juego", "Idioma del juego", "Cancelar",
                    new String[]{"日本語 (original)", "English (oficial)", "简体中文 (parche de fans)",
                                 "繁體中文 (parche de fans · parcialmente simplificado)"})
            .status("Datos del juego encontrados", "No se encuentran los datos (th10.dat)", "Falta %s")
            .detail("Carpeta de datos: ", "thbgm.dat: ", "presente (música disponible)", "ausente (juego sin música)",
                    "msgothic.ttc: ", "presente", "ausente (se usa la fuente CJK del sistema)")
            .misc("Idioma actual: ", "Carpeta de guardado: ", "Buscado en: ",
                    "Este APK incluye los datos; al iniciar se extraen a la carpeta de la aplicación.",
                    "  <- falta el paquete de idioma",
                    "El idioma actual (%s) necesita %s en:\n%s\n\nVuelve a japonés en «Idioma del juego» o copia el dat con un gestor de archivos.")
            .progress("Extrayendo los datos incluidos…", "Datos incluidos listos", "Extrayendo %s: %d%%", "Error al extraer: %s")
            .help("Copia th10.dat y thbgm.dat en:\n"
                    + "/sdcard/Android/data/com.zun.th10/files/th10/\n"
                    + "La aplicación no pide permisos de almacenamiento; también puedes usar adb push.\n"
                    + "Idioma del juego: th10.dat es la base japonesa (obligatoria); th10_en.dat (inglés) y\n"
                    + "th10_zh.dat (chino, simplificado y tradicional) son paquetes de diferencias.\n"
                    + "Las partidas (scoreth10.dat, th10.cfg, replay/) se guardan en /sdcard/Android/data/com.zun.th10/files/th10-save/.\n\n"
                    + "Táctil: arrastra para moverte y disparar, un segundo dedo enfoca.\n"
                    + "Bomba: toca la barra negra del lado de tu mano dominante.\n"
                    + "≡ abre el menú del port (continuar / botones táctiles); el Esc redondo y Atrás envían Escape. Sal con Home.")
            .site("Sitio oficial")
            .build();

    static final UiText PT = new Builder()
            .app("Port para Android · dados originais 1.00a")
            .ui("Idioma do iniciador", "Seguir o sistema")
            .cards("Idioma do iniciador", "Iniciar jogo", "Verificar novamente")
            .handed("esquerda", "direita", "Mão do toque: %s (Esc %s / bomba %s)")
            .cheat("ligado (sem limite de velocidade)", "desligado (velocidade original)", "Movimento trapaça: %s")
            .inGame("Idioma do jogo", "Idioma do jogo", "Cancelar",
                    new String[]{"日本語 (original)", "English (oficial)", "简体中文 (tradução de fãs)",
                                 "繁體中文 (tradução de fãs · parcialmente simplificado)"})
            .status("Dados do jogo encontrados", "Dados do jogo não encontrados (th10.dat)", "Falta %s")
            .detail("Pasta de dados: ", "thbgm.dat: ", "presente (música disponível)", "ausente (jogo sem música)",
                    "msgothic.ttc: ", "presente", "ausente (usa a fonte CJK do sistema)")
            .misc("Idioma atual: ", "Pasta de saves: ", "Procurado em: ",
                    "Este APK inclui os dados; ao iniciar eles são extraídos para a pasta do aplicativo.",
                    "  <- pacote de idioma ausente",
                    "O idioma atual (%s) precisa de %s em:\n%s\n\nVolte para japonês em «Idioma do jogo» ou copie o dat com um gerenciador de arquivos.")
            .progress("Extraindo os dados incluídos…", "Dados incluídos prontos", "Extraindo %s: %d%%", "Falha ao extrair: %s")
            .help("Copie th10.dat e thbgm.dat para:\n"
                    + "/sdcard/Android/data/com.zun.th10/files/th10/\n"
                    + "O aplicativo não pede permissão de armazenamento; adb push também funciona.\n"
                    + "Idioma do jogo: th10.dat é a base japonesa (obrigatória); th10_en.dat (inglês) e\n"
                    + "th10_zh.dat (chinês, simplificado e tradicional) são pacotes de diferenças.\n"
                    + "Saves (scoreth10.dat, th10.cfg, replay/) vão para /sdcard/Android/data/com.zun.th10/files/th10-save/.\n\n"
                    + "Toque: arraste para mover e atirar, o segundo dedo foca.\n"
                    + "Bomba: toque na barra preta do lado da mão dominante.\n"
                    + "≡ abre o menu do port (continuar / botões de toque); o Esc redondo e Voltar enviam Escape. Saia com Home.")
            .site("Site oficial")
            .build();
}
