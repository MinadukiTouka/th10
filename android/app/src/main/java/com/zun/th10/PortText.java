package com.zun.th10;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

/**
 * In-game port menu / touch button strings. The language follows the
 * launcher's "Launcher language" preference (port.ui_language); unknown or
 * missing entries fall back to English, as in the launcher.
 *
 * The wording and menu structure mirror the TH08 port's portmenu (via the
 * TH15 Android port's Java adaptation): dark egui-style popup, heading, weak
 * "paused" line, Resume, the touch-button page and a weak footer.
 */
final class PortText {
    final String portMenuTitle, resumeGame, touchMenu, portPaused, portFooter, menuBack;
    final String touchTitle, touchHelp, touchEnabled, touchDisabled, touchEdit, touchReset, touchHint;
    final String touchSmaller, touchLarger, touchToggle, touchLessOpaque, touchMoreOpaque, touchDone;
    final String touchSelectedFormat, touchShown, touchHidden;
    final String[] touchActions;

    private PortText(String portMenuTitle, String resumeGame, String touchMenu,
                     String portPaused, String portFooter, String menuBack,
                     String touchTitle, String touchHelp, String touchEnabled, String touchDisabled,
                     String touchEdit, String touchReset, String touchHint,
                     String touchSmaller, String touchLarger, String touchToggle,
                     String touchLessOpaque, String touchMoreOpaque, String touchDone,
                     String touchSelectedFormat, String touchShown, String touchHidden,
                     String[] touchActions) {
        this.portMenuTitle = portMenuTitle;
        this.resumeGame = resumeGame;
        this.touchMenu = touchMenu;
        this.portPaused = portPaused;
        this.portFooter = portFooter;
        this.menuBack = menuBack;
        this.touchTitle = touchTitle;
        this.touchHelp = touchHelp;
        this.touchEnabled = touchEnabled;
        this.touchDisabled = touchDisabled;
        this.touchEdit = touchEdit;
        this.touchReset = touchReset;
        this.touchHint = touchHint;
        this.touchSmaller = touchSmaller;
        this.touchLarger = touchLarger;
        this.touchToggle = touchToggle;
        this.touchLessOpaque = touchLessOpaque;
        this.touchMoreOpaque = touchMoreOpaque;
        this.touchDone = touchDone;
        this.touchSelectedFormat = touchSelectedFormat;
        this.touchShown = touchShown;
        this.touchHidden = touchHidden;
        this.touchActions = touchActions;
    }

    private static final PortText ZH = new PortText(
            "移植菜单", "继续游戏", "屏幕触屏按键…",
            "游戏已暂停", "Esc / 返回键：返回上一级", "返回",
            "屏幕触屏按键", "屏幕触屏按键默认关闭。打开总开关后，可逐个显示／隐藏按键，并进入布局编辑拖动位置、调整大小和透明度。设置仅保存在本机。",
            "开启", "关闭", "编辑按键与布局…", "恢复默认布局",
            "点选一个按键后拖动可改变位置；用下方按钮调整大小、透明度和显示状态。隐藏的按键会以淡轮廓显示，仍可选中编辑。",
            "缩小", "放大", "显示／隐藏", "更透明", "更清晰", "完成",
            "已选：%s · %d dp · %d%% · %s", "显示", "隐藏",
            new String[]{"射击", "Bomb（灵击）", "低速（Focus）", "暂停／返回",
                    "上", "下", "左", "右", "确认（Enter）", "跳过对话"});

    private static final PortText EN = new PortText(
            "Port menu", "Resume game", "On-screen touch buttons…",
            "Game paused", "Esc / Back: go back", "Back",
            "On-screen touch buttons",
            "On-screen touch buttons are off by default. Turn on the main switch to show or hide each button, then edit the layout to drag its position and change its size and opacity. Settings are saved on this device.",
            "on", "off", "Edit buttons and layout…", "Restore default layout",
            "Tap a button and drag to move it. The bar below changes its size, opacity and visibility. Hidden buttons remain as dim outlines and can still be selected.",
            "Smaller", "Larger", "Show / Hide", "Less opaque", "More opaque", "Done",
            "Selected: %s · %d dp · %d%% · %s", "Shown", "Hidden",
            new String[]{"Shot", "Bomb", "Focus", "Pause",
                    "Up", "Down", "Left", "Right", "Confirm", "Skip dialogue"});

    private static final PortText JA = new PortText(
            "移植版メニュー", "ゲームに戻る", "画面タッチボタン…",
            "ゲームは一時停止中", "Esc / 戻る：一つ戻る", "戻る",
            "画面タッチボタン",
            "画面タッチボタンは初期状態で無効です。総スイッチを入れると、ここで各ボタンの表示を切り替え、レイアウト編集で位置・大きさ・透明度を変更できます。設定はこの端末に保存されます。",
            "オン", "オフ", "ボタンと配置を編集…", "初期レイアウトに戻す",
            "ボタンを選んでドラッグすると移動できます。下のボタンで大きさ・透明度・表示を調整します。非表示のボタンも薄い輪郭で表示され、選んで編集できます。",
            "小さく", "大きく", "表示／非表示", "薄くする", "濃くする", "完了",
            "選択：%s・%d dp・%d%%・%s", "表示", "非表示",
            new String[]{"ショット", "ボム", "低速", "ポーズ",
                    "上", "下", "左", "右", "決定", "スキップ"});

    private static final PortText RU = new PortText(
            "Меню порта", "Продолжить игру", "Экранные сенсорные кнопки…",
            "Игра приостановлена", "Esc / Назад: вернуться", "Назад",
            "Экранные сенсорные кнопки",
            "Экранные сенсорные кнопки по умолчанию отключены. Включите общий переключатель, чтобы показывать или скрывать кнопки, а в редакторе менять их положение, размер и прозрачность. Настройки сохраняются на этом устройстве.",
            "вкл.", "выкл.", "Редактировать кнопки и раскладку…", "Вернуть раскладку по умолчанию",
            "Коснитесь кнопки и перетащите её, чтобы изменить положение. Нижняя панель меняет размер, прозрачность и видимость. Скрытые кнопки остаются бледным контуром и доступны для выбора.",
            "Меньше", "Больше", "Показать / скрыть", "Прозрачнее", "Ярче", "Готово",
            "Выбрано: %s · %d dp · %d%% · %s", "Показана", "Скрыта",
            new String[]{"Выстрел", "Бомба", "Фокус", "Пауза",
                    "Вверх", "Вниз", "Влево", "Вправо", "Подтвердить", "Пропуск"});

    private static final PortText ES = new PortText(
            "Menú del port", "Reanudar juego", "Botones táctiles en pantalla…",
            "Juego en pausa", "Esc / Atrás: volver", "Atrás",
            "Botones táctiles en pantalla",
            "Los botones táctiles en pantalla están desactivados de forma predeterminada. Activa el interruptor general para mostrar u ocultar cada botón y entra en el editor de diseño para cambiar su posición, tamaño y opacidad. Los ajustes se guardan en este dispositivo.",
            "activado", "desactivado", "Editar botones y diseño…", "Restaurar diseño predeterminado",
            "Toca un botón y arrástralo para moverlo. La barra inferior ajusta su tamaño, opacidad y visibilidad. Los botones ocultos se ven como contornos tenues y se pueden seleccionar.",
            "Más pequeño", "Más grande", "Mostrar / ocultar", "Menos opaco", "Más opaco", "Listo",
            "Elegido: %s · %d dp · %d%% · %s", "Visible", "Oculto",
            new String[]{"Disparo", "Bomba", "Enfoque", "Pausa",
                    "Arriba", "Abajo", "Izquierda", "Derecha", "Confirmar", "Saltar diálogo"});

    private static final PortText PT = new PortText(
            "Menu do port", "Continuar jogo", "Botões de toque na tela…",
            "Jogo pausado", "Esc / Voltar: voltar", "Voltar",
            "Botões de toque na tela",
            "Os botões de toque na tela vêm desativados por padrão. Ligue a chave geral para mostrar ou ocultar cada botão e abra o editor de layout para mudar posição, tamanho e opacidade. As configurações ficam salvas neste aparelho.",
            "ligado", "desligado", "Editar botões e layout…", "Restaurar layout padrão",
            "Toque em um botão e arraste para mover. A barra inferior ajusta tamanho, opacidade e visibilidade. Botões ocultos aparecem como contornos fracos e podem ser selecionados.",
            "Menor", "Maior", "Mostrar / ocultar", "Menos opaco", "Mais opaco", "Concluir",
            "Selecionado: %s · %d dp · %d%% · %s", "Visível", "Oculto",
            new String[]{"Tiro", "Bomba", "Foco", "Pausa",
                    "Cima", "Baixo", "Esquerda", "Direita", "Confirmar", "Pular diálogo"});

    /** Same resolution as the launcher: "auto" follows the system language. */
    static PortText forContext(Context ctx) {
        SharedPreferences p = ctx.getSharedPreferences("port", Context.MODE_PRIVATE);
        String code = p.getString("ui_language", "auto");
        if (code == null || "auto".equals(code)) {
            switch (Locale.getDefault().getLanguage()) {
                case "zh": code = "zh"; break;
                case "ja": code = "ja"; break;
                case "ru": code = "ru"; break;
                case "es": code = "es"; break;
                case "pt": code = "pt"; break;
                default: code = "en"; break;
            }
        }
        switch (code) {
            case "zh": return ZH;
            case "ja": return JA;
            case "ru": return RU;
            case "es": return ES;
            case "pt": return PT;
            default: return EN;
        }
    }
}
