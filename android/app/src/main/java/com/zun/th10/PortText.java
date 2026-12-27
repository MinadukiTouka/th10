package com.zun.th10;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

/**
 * In-game port menu / touch-layout editor strings. The language follows the
 * launcher's "Launcher language" preference (port.ui_language); unknown or
 * missing entries fall back to English, as in the launcher.
 */
final class PortText {
    final String title, paused, resume, touchEdit;
    final String hint, size, opacity, show, reset, cancel, save;
    final String lblShot, lblBomb, lblFocus;

    private PortText(String title, String paused, String resume, String touchEdit,
                     String hint, String size, String opacity, String show,
                     String reset, String cancel, String save,
                     String lblShot, String lblBomb, String lblFocus) {
        this.title = title;
        this.paused = paused;
        this.resume = resume;
        this.touchEdit = touchEdit;
        this.hint = hint;
        this.size = size;
        this.opacity = opacity;
        this.show = show;
        this.reset = reset;
        this.cancel = cancel;
        this.save = save;
        this.lblShot = lblShot;
        this.lblBomb = lblBomb;
        this.lblFocus = lblFocus;
    }

    private static final PortText ZH = new PortText(
            "移植菜单", "游戏已暂停", "继续", "触控按钮布局",
            "拖动按钮调整位置；点选一个按钮后可调大小、不透明度和显示",
            "大小", "不透明度", "显示", "重置布局", "取消", "保存",
            "射击", "Bomb", "低速");

    private static final PortText EN = new PortText(
            "Port menu", "Game paused", "Resume", "Touch button layout",
            "Drag a button to move it; tap one to change its size, opacity and visibility",
            "Size", "Opacity", "Show", "Reset layout", "Cancel", "Save",
            "Shot", "Bomb", "Focus");

    private static final PortText JA = new PortText(
            "移植メニュー", "ゲーム一時停止中", "続ける", "タッチボタン配置",
            "ボタンをドラッグして移動。選択するとサイズ・不透明度・表示を変更できます",
            "サイズ", "不透明度", "表示", "配置をリセット", "キャンセル", "保存",
            "ショット", "Bomb", "低速");

    private static final PortText RU = new PortText(
            "Меню порта", "Игра на паузе", "Продолжить", "Раскладка кнопок",
            "Перетащите кнопку, чтобы переместить её; нажмите на неё, чтобы менять размер, прозрачность и видимость",
            "Размер", "Прозрачность", "Показать", "Сбросить раскладку", "Отмена", "Сохранить",
            "Выстрел", "Бомба", "Фокус");

    private static final PortText ES = new PortText(
            "Menú del port", "Juego en pausa", "Continuar", "Diseño de botones táctiles",
            "Arrastra un botón para moverlo; tócalo para cambiar tamaño, opacidad y visibilidad",
            "Tamaño", "Opacidad", "Mostrar", "Restablecer diseño", "Cancelar", "Guardar",
            "Disparo", "Bomba", "Enfoque");

    private static final PortText PT = new PortText(
            "Menu do port", "Jogo pausado", "Continuar", "Layout dos botões de toque",
            "Arraste um botão para mover; toque nele para mudar tamanho, opacidade e visibilidade",
            "Tamanho", "Opacidade", "Mostrar", "Redefinir layout", "Cancelar", "Salvar",
            "Tiro", "Bomba", "Foco");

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
