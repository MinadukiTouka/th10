package com.zun.th10;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Launcher: data check, unpacking the bundled files, touch options and the two
 * language switches (launcher UI language and in-game language).
 *
 * The launcher UI language is offered first and drawn as the very first card:
 * a player who cannot read Chinese must still be able to find the language
 * switch, so it starts with a globe and lists every language in its own script.
 */
public class LauncherActivity extends Activity {
    private static final String PREFS = "port";
    private static final String KEY_LEFT_HANDED = "left_handed";
    private static final String KEY_CHEAT_MOVE = "cheat_move";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_UI_LANGUAGE = "ui_language";
    /** Constant label: readable regardless of the selected launcher language. */
    private static final String LANGUAGE_ENTRY = "🌐 Language";
    private static final String SITE_URL = "https://minadukitouka.github.io/touka-touhou-droid/";

    /** In-game languages; index matches the native host. */
    private static final String[] LANGUAGE_IDS = {"ja", "en", "chs"};
    private static final String[] LANGUAGE_FILES = {"th10.dat", "th10_en.dat", "th10_zh.dat"};

    /** Launcher UI languages, in the order shown in the dialog ("auto" first). */
    private static final String[] UI_LANG_IDS = {"auto", "zh", "ja", "en", "ru", "es", "pt"};
    /** Each language in its own script, so anyone can find theirs. */
    private static final String[] UI_LANG_NAMES = {"中文", "日本語", "English", "Русский", "Español", "Português"};

    /** Assets that may be bundled; the -full build ships data plus language packs. */
    private static final String[] BUNDLED = {"th10.dat", "th10_en.dat", "th10_zh.dat", "thbgm.dat", "msgothic.ttc"};

    private UiText t;
    private TextView status;
    private TextView detail;
    private TextView progress;
    private Button play;
    private Button handed;
    private Button cheat;
    private Button inGameLanguage;
    private Button uiLanguage;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        t = UiText.forCode(resolveUiLanguage(uiLanguagePref()));

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(0xFF101014);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("東方風神録 ～ Mountain of Faith");
        title.setTextSize(22f);
        title.setTextColor(0xFFF2F2F2);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText(t.appSubtitle);
        subtitle.setTextSize(13f);
        subtitle.setTextColor(0xFF9A9AA5);
        subtitle.setPadding(0, dp(4), 0, dp(14));
        root.addView(subtitle);

        // The language entry is always the top card and always says "Language",
        // so a player who cannot read the current locale can still find it.
        uiLanguage = button(LANGUAGE_ENTRY);
        uiLanguage.setOnClickListener(v -> showUiLanguageDialog());
        root.addView(uiLanguage);

        status = new TextView(this);
        status.setTextSize(16f);
        status.setPadding(0, dp(14), 0, dp(6));
        root.addView(status);

        detail = new TextView(this);
        detail.setTextSize(12f);
        detail.setTextColor(0xFF9A9AA5);
        detail.setPadding(0, 0, 0, dp(10));
        root.addView(detail);

        progress = new TextView(this);
        progress.setTextSize(12f);
        progress.setTextColor(0xFF8AB4F8);
        progress.setPadding(0, 0, 0, dp(12));
        root.addView(progress);

        play = button("开始游戏");
        play.setOnClickListener(v -> onPlay());
        root.addView(play);

        handed = button("");
        handed.setOnClickListener(v -> {
            setLeftHanded(!isLeftHanded());
            handed.setText(labelForHandedness());
            refresh();
        });
        root.addView(handed);

        cheat = button("");
        cheat.setOnClickListener(v -> {
            setCheatMove(!isCheatMove());
            cheat.setText(labelForCheatMove());
            refresh();
        });
        root.addView(cheat);

        inGameLanguage = button("");
        inGameLanguage.setOnClickListener(v -> showInGameLanguageDialog());
        root.addView(inGameLanguage);

        Button again = button(t.recheck);
        again.setOnClickListener(v -> refresh());
        root.addView(again);

        TextView help = new TextView(this);
        help.setText(t.help);
        help.setTextSize(12f);
        help.setTextColor(0xFF7C7C88);
        help.setPadding(0, dp(20), 0, 0);
        root.addView(help);

        // Official port site, always at the very bottom.
        TextView site = new TextView(this);
        site.setText(t.siteLabel + "\n" + SITE_URL);
        site.setTextSize(12f);
        site.setTextColor(0xFF8AB4F8);
        site.setPadding(0, dp(18), 0, dp(8));
        site.setClickable(true);
        site.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(SITE_URL)));
            } catch (Throwable ignored) {
            }
        });
        root.addView(site);

        setContentView(scroll);
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    // ---------------------------------------------------------- launcher language

    private String uiLanguagePref() {
        return prefs().getString(KEY_UI_LANGUAGE, "auto");
    }

    private static String resolveUiLanguage(String pref) {
        if (!"auto".equals(pref)) return pref;
        String lang = Locale.getDefault().getLanguage();
        switch (lang) {
            case "zh":
            case "ja":
            case "ru":
            case "es":
            case "pt":
            case "en":
                return lang;
            default:
                return "en";
        }
    }

    private static String nativeUiName(String code) {
        for (int i = 0; i < UI_LANG_IDS.length; i++) {
            if (UI_LANG_IDS[i].equals(code)) return UI_LANG_NAMES[i];
        }
        return "English";
    }

    private String labelForUiLanguage() {
        return LANGUAGE_ENTRY;
    }

    private void showUiLanguageDialog() {
        final String pref = uiLanguagePref();
        int checked = 0;
        for (int i = 0; i < UI_LANG_IDS.length; i++) {
            if (UI_LANG_IDS[i].equals(pref)) checked = i;
        }
        // Row 0 is "follow system"; the remaining rows are the native names, so
        // the array has exactly one entry per UI_LANG_IDS element (no holes).
        String[] entries = new String[UI_LANG_IDS.length];
        entries[0] = t.uiLanguageAuto;
        for (int i = 0; i < UI_LANG_NAMES.length; i++) entries[i + 1] = UI_LANG_NAMES[i];
        new AlertDialog.Builder(this)
                .setTitle(LANGUAGE_ENTRY)
                .setSingleChoiceItems(entries, checked, (dialog, which) -> {
                    if (which < 0 || which >= UI_LANG_IDS.length) return;
                    prefs().edit().putString(KEY_UI_LANGUAGE, UI_LANG_IDS[which]).apply();
                    dialog.dismiss();
                    recreate();
                })
                .setNegativeButton(t.cancel, null)
                .show();
    }

    // ---------------------------------------------------------- in-game language

    private String language() {
        return prefs().getString(KEY_LANGUAGE, "ja");
    }

    private int languageIndex() {
        String id = language();
        for (int i = 0; i < LANGUAGE_IDS.length; i++) {
            if (LANGUAGE_IDS[i].equals(id)) return i;
        }
        return 0;
    }

    private void setLanguage(String id) {
        prefs().edit().putString(KEY_LANGUAGE, id).apply();
    }

    private String labelForInGameLanguage() {
        return t.inGameCard + ": " + t.inGameOptions[languageIndex()];
    }

    private void showInGameLanguageDialog() {
        String[] options = new String[LANGUAGE_IDS.length];
        System.arraycopy(t.inGameOptions, 0, options, 0, LANGUAGE_IDS.length);
        new AlertDialog.Builder(this)
                .setTitle(t.inGameTitle)
                .setSingleChoiceItems(options, languageIndex(), (dialog, which) -> {
                    setLanguage(LANGUAGE_IDS[which]);
                    inGameLanguage.setText(labelForInGameLanguage());
                    refresh();
                    dialog.dismiss();
                })
                .setNegativeButton(t.cancel, null)
                .show();
    }

    // ------------------------------------------------------------------ settings

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private boolean isLeftHanded() {
        return prefs().getBoolean(KEY_LEFT_HANDED, false);
    }

    private void setLeftHanded(boolean left) {
        prefs().edit().putBoolean(KEY_LEFT_HANDED, left).apply();
    }

    private String labelForHandedness() {
        String side = isLeftHanded() ? t.handedLeft : t.handedRight;
        String esc = isLeftHanded() ? t.handedRight : t.handedLeft;
        return String.format(t.handedCard, side, esc, side);
    }

    private boolean isCheatMove() {
        return prefs().getBoolean(KEY_CHEAT_MOVE, false);
    }

    private void setCheatMove(boolean on) {
        prefs().edit().putBoolean(KEY_CHEAT_MOVE, on).apply();
    }

    private String labelForCheatMove() {
        return String.format(t.cheatCard, isCheatMove() ? t.cheatOn : t.cheatOff);
    }

    // ------------------------------------------------------------------ launch

    private void onPlay() {
        List<String> todo = missingBundled();
        if (!todo.isEmpty()) {
            extractThenPlay(todo);
            return;
        }
        File dir = dataDir();
        if (dir == null) {
            refresh();
            return;
        }
        String name = LANGUAGE_FILES[languageIndex()];
        if (!new File(dir, name).isFile()) {
            status.setText(String.format(t.statusMissing, name));
            status.setTextColor(0xFFFF9E64);
            detail.setText(String.format(t.missingHint, t.inGameOptions[languageIndex()], name, dir.getAbsolutePath()));
            progress.setText("");
            return;
        }
        startGame();
    }

    private void startGame() {
        startActivity(new Intent(this, GameActivity.class));
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        lp.topMargin = dp(8);
        b.setLayoutParams(lp);
        return b;
    }

    // ------------------------------------------------------- bundled assets

    private File extractDir() {
        File ext = getExternalFilesDir(null);
        File base = (ext != null) ? ext : getFilesDir();
        File dir = new File(base, "th10");
        if (!dir.isDirectory()) dir.mkdirs();
        return dir;
    }

    private boolean isBundled(String name) {
        try (AssetFileDescriptor fd = getAssets().openFd(name)) {
            return fd != null;
        } catch (IOException e) {
            return false;
        }
    }

    private long bundledLength(String name) {
        try (AssetFileDescriptor fd = getAssets().openFd(name)) {
            return (fd != null) ? fd.getLength() : -1;
        } catch (IOException e) {
            return -1;
        }
    }

    /** Bundled files that are not unpacked yet (or are a different size). */
    private List<String> missingBundled() {
        File dir = extractDir();
        List<String> todo = new ArrayList<>();
        for (String name : BUNDLED) {
            if (!isBundled(name)) continue;
            File out = new File(dir, name);
            long length = bundledLength(name);
            if (out.isFile() && (length < 0 ? true : out.length() == length)) continue;
            todo.add(name);
        }
        return todo;
    }

    private void extractThenPlay(final List<String> todo) {
        play.setEnabled(false);
        progress.setText(t.progressPreparing);
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    for (String name : todo) unpack(name);
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            progress.setText(t.progressReady);
                            play.setEnabled(true);
                            refresh();
                            startGame();
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            progress.setText(String.format(t.progressFailed, e.getMessage()));
                            play.setEnabled(true);
                        }
                    });
                }
            }
        }, "th10-unpack").start();
    }

    private void unpack(final String name) throws IOException {
        File dir = extractDir();
        File out = new File(dir, name);
        final long total = bundledLength(name);
        File tmp = new File(dir, name + ".part");
        long done = 0;
        try (InputStream in = getAssets().open(name);
             FileOutputStream os = new FileOutputStream(tmp)) {
            byte[] buffer = new byte[1 << 20];
            int read;
            while ((read = in.read(buffer)) > 0) {
                os.write(buffer, 0, read);
                done += read;
                if (total > 0 && done % (16L << 20) < (1L << 20)) {
                    final int percent = (int) (done * 100 / total);
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            progress.setText(String.format(t.progressPercent, name, percent));
                        }
                    });
                }
            }
            os.getFD().sync();
        }
        if (!tmp.renameTo(out)) {
            //noinspection ResultOfMethodCallIgnored
            out.delete();
            if (!tmp.renameTo(out)) throw new IOException("rename failed for " + name);
        }
    }

    // ------------------------------------------------------------ data status

    private File dataDir() {
        for (File dir : candidateDirs()) {
            if (new File(dir, "th10.dat").isFile()) return dir;
        }
        return null;
    }

    private File[] candidateDirs() {
        File pub = new File(Environment.getExternalStorageDirectory(), "Download/th10");
        File ext = getExternalFilesDir(null);
        File extDir = ext != null ? new File(ext, "th10") : pub;
        return new File[]{pub, extDir, new File(getFilesDir(), "th10")};
    }

    private boolean allFiles() {
        return Build.VERSION.SDK_INT < 30 || Environment.isExternalStorageManager();
    }

    private File saveDir() {
        File ext = getExternalFilesDir(null);
        return new File(ext != null ? ext : getFilesDir(), "th10-save");
    }

    private void refresh() {
        play.setText(t.play);
        handed.setText(labelForHandedness());
        cheat.setText(labelForCheatMove());
        inGameLanguage.setText(labelForInGameLanguage());
        uiLanguage.setText(labelForUiLanguage());

        File dir = dataDir();
        StringBuilder sb = new StringBuilder();
        if (dir == null) {
            status.setText(t.statusNoData);
            status.setTextColor(0xFFFF9E64);
            sb.append(t.searchedLabel).append('\n');
            for (File d : candidateDirs()) sb.append("  ").append(d.getAbsolutePath()).append('\n');
            if (!missingBundled().isEmpty()) sb.append(t.bundledHint);
            detail.setText(sb.toString());
            progress.setText("");
            return;
        }
        status.setText(t.statusFound);
        status.setTextColor(0xFF7CD98B);
        sb.append(t.dataDirLabel).append(dir.getAbsolutePath()).append('\n');
        File bgm = new File(dir, "thbgm.dat");
        sb.append(t.bgmLabel).append(bgm.isFile() ? t.bgmYes : t.bgmNo).append('\n');
        File font = new File(dir, "msgothic.ttc");
        sb.append(t.fontLabel).append(font.isFile() ? t.fontYes : t.fontNo).append('\n');
        String languageFile = LANGUAGE_FILES[languageIndex()];
        File languageDat = new File(dir, languageFile);
        sb.append(t.langLabel).append(t.inGameOptions[languageIndex()])
          .append(languageIndex() == 0 ? " (th10.dat)" : " (th10.dat + " + languageFile + ")")
          .append(languageIndex() == 0 || languageDat.isFile() ? "" : t.packMissing).append('\n');
        sb.append(t.saveLabel).append(saveDir().getAbsolutePath());
        detail.setText(sb.toString());
        if (missingBundled().isEmpty()) progress.setText("");
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
