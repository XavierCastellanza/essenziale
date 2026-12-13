package org.essenziale.runtime;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Organizes the existing native settings without replacing their behavior. */
public final class SettingsHome {
    private static final String TAG = "EssenzialeSettings";
    private static final String ROOT_TAG = "essenziale_clean_settings_v47";
    private static final String MAIN = "org.chromium.chrome.browser.settings.MainSettings";
    private static final String[] GROUPS = {
        "Personalizzazione", "Navigazione", "Privacy e protezione", "Password e dati personali",
        "File", "Estensioni e informazioni", "Altre impostazioni"
    };
    private static final WeakHashMap<Activity, Home> HOMES = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> DOWNLOAD_ROWS = new WeakHashMap<>();

    private SettingsHome() {}

    static void forget(Activity activity) { HOMES.remove(activity); }

    static boolean isMain(Activity activity) {
        try {
            View decor = activity.getWindow().getDecorView();
            return SettingsExtras.isMainSettingsPage(decor, activity.getResources().getDisplayMetrics().density)
                    && mainFragment(activity) != null;
        }
        catch (Throwable ignored) { return false; }
    }

    private static Object mainFragment(Activity activity) throws Exception {
        Object current = call(activity, "B");
        if (current != null && MAIN.equals(current.getClass().getName())) return current;
        Object columns = field(activity, "s0");
        if (columns == null) return null;
        Object main = field(columns, "v0");
        if (main != null && MAIN.equals(main.getClass().getName())) return main;
        int headerId = activity.getResources().getIdentifier("preferences_header", "id", activity.getPackageName());
        Object manager = call(columns, "T0");
        for (Class<?> type = manager.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Method method = type.getDeclaredMethod("F", int.class);
                method.setAccessible(true);
                Object header = method.invoke(manager, headerId);
                return header != null && MAIN.equals(header.getClass().getName()) ? header : null;
            } catch (NoSuchMethodException ignored) {}
        }
        return null;
    }

    static void enhanceDownloads(final Activity activity) {
        try {
            Object current = call(activity, "B");
            if (current == null || !current.getClass().getName().contains("DownloadSettings")) return;
            Object root = field(current, "Y");
            if (root instanceof View) enhanceDownloadRows((View) root, activity);
        } catch (Throwable ignored) {}
    }

    private static void enhanceDownloadRows(View view, final Activity activity) {
        if (view instanceof TextView) {
            String text = string(((TextView) view).getText());
            if (text.equalsIgnoreCase("Percorso di download") || text.equalsIgnoreCase("Download location")
                    || text.equalsIgnoreCase("Cartella di download")) {
                View row = view;
                boolean nativeRow = false;
                while (row.getParent() instanceof View) {
                    View parent = (View) row.getParent();
                    if (parent.getClass().getName().endsWith("RecyclerView")) { nativeRow = true; break; }
                    row = parent;
                }
                if (!nativeRow) return;
                Object saved = activity.getSharedPreferences(activity.getPackageName() + "_preferences", 0)
                        .getString(SettingsExtras.DOWNLOAD_FOLDER_PATH_KEY, null);
                View summaryView = row.findViewById(android.R.id.summary);
                if (saved != null && summaryView instanceof TextView) {
                    TextView summary = (TextView) summaryView;
                    String label = activity.getSharedPreferences(activity.getPackageName() + "_preferences", 0)
                            .getString(SettingsExtras.DOWNLOAD_FOLDER_LABEL_KEY, "Download");
                    String value = label + "\n" + saved;
                    if (!value.contentEquals(summary.getText())) summary.setText(value);
                }
                if (!DOWNLOAD_ROWS.containsKey(row)) {
                    row.setEnabled(true); row.setClickable(true); row.setFocusable(true);
                    row.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View clicked) {
                            try { SettingsExtras.launchDownloadFolderPicker(activity); }
                            catch (Throwable error) { failed(activity, error); }
                        }
                    });
                    DOWNLOAD_ROWS.put(row, true);
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) enhanceDownloadRows(group.getChildAt(i), activity);
        }
    }

    static boolean refresh(Activity activity) {
        if (!isMain(activity)) return false;
        Home home = HOMES.get(activity);
        if (home == null || activity.getWindow().getDecorView().findViewWithTag(ROOT_TAG) != home.root) return false;
        home.update();
        return true;
    }

    static void install(Activity activity, View recycler) {
        if (!isMain(activity) || refresh(activity)) return;
        try {
            ViewGroup parent = (ViewGroup) recycler.getParent();
            if (parent == null) return;
            Object fragment = mainFragment(activity);
            List<Entry> entries = collect(fragment);
            if (entries.isEmpty()) return;
            int index = parent.indexOfChild(recycler);
            ViewGroup.LayoutParams params = recycler.getLayoutParams();
            Home home = new Home(activity, fragment, entries);
            parent.removeViewAt(index);
            recycler.setVisibility(View.GONE);
            home.root.addView(recycler, new LinearLayout.LayoutParams(1, 1));
            parent.addView(home.root, index, params);
            parent.setTag(SettingsExtras.TAG_WRAPPED);
            HOMES.put(activity, home);
            Log.i(TAG, "Organized native preferences: " + entries.size());
        } catch (Throwable error) {
            Log.w(TAG, "Could not organize settings", error);
        }
    }

    private static List<Entry> collect(Object fragment) throws Exception {
        Object screen = call(fragment, "Z1");
        ArrayList<Entry> entries = new ArrayList<>();
        collectGroup(screen, entries, new HashSet<String>());
        return entries;
    }

    private static void collectGroup(Object group, List<Entry> entries, Set<String> seen) throws Exception {
        Object value;
        try { value = field(group, "i0"); } catch (NoSuchFieldException ignored) { return; }
        if (!(value instanceof List)) return;
        for (Object preference : new ArrayList<Object>((List<?>) value)) {
            if (Boolean.FALSE.equals(field(preference, "P"))) continue;
            String type = preference.getClass().getName();
            if (type.contains("PreferenceCategory") || type.contains("PreferenceScreen")) {
                collectGroup(preference, entries, seen);
                continue;
            }
            if (Boolean.FALSE.equals(field(preference, "I"))) continue;
            String key = string(field(preference, "D"));
            String title = italian(string(field(preference, "z")));
            if (title.isEmpty() || !seen.add(key.isEmpty() ? title : key)) continue;
            if (key.equals("search_engine") || key.equals("sign_in") || key.equals("settings_promo_card")) continue;
            Entry entry = new Entry(key, title, summary(preference), groupFor(key, title), iconFor(key, title));
            if (key.equals("appearance")) entry.subtitle = "Tema e personalizzazione del browser";
            if (entry.group == 4) entry.subtitle = "Cartella: " + activityFolder(preference);
            entry.preference = preference;
            entry.rank = rankFor(key);
            entry.enabled = Boolean.TRUE.equals(call(preference, "t"));
            entries.add(entry);
        }
    }

    private static String summary(Object preference) {
        try { return italian(string(call(preference, "s"))); }
        catch (Throwable ignored) { return ""; }
    }

    private static String italian(String text) {
        String translation = SettingsExtras.ITALIAN_SETTINGS.get(text.toLowerCase(Locale.ROOT));
        return translation == null ? text : translation;
    }

    private static String label(Entry entry) {
        String key = entry.key;
        if (key.equals("passwords")) return "Password";
        if (key.equals("autofill_payment_methods")) return "Metodi di pagamento";
        if (key.equals("autofill_addresses")) return "Indirizzi e compilazione automatica";
        if (key.equals("appearance")) return "Tema e interfaccia";
        if (entry.group == 4) return "Download";
        if (key.equals("homepage")) return "Pagina iniziale";
        if (key.equals("tabs")) return "Schede";
        if (key.equals("address_bar")) return "Barra degli indirizzi";
        String lower = entry.title.toLowerCase(Locale.ROOT);
        if (lower.contains("adblock plus")) return "Adblock Plus";
        if (lower.contains("adblock classico") || lower.contains("legacy adblock")) return "Adblock classico";
        return entry.title;
    }

    private static int groupFor(String key, String title) {
        String text = (key + " " + title).toLowerCase(Locale.ROOT);
        if (has(text, "appearance", "theme", "homepage", "address_bar", "tabs", "aspetto", "tema")) return 0;
        if (has(text, "password", "autofill", "payment", "addresses", "indirizzi", "pagamento")) return 3;
        if (has(text, "download")) return 4;
        if (has(text, "privacy", "security", "safe", "safety", "adblock", "cookie", "content_settings", "site_settings", "notification", "sicurezza", "impostazioni dei siti", "notifiche")) return 2;
        if (has(text, "default_browser", "language", "accessib", "browser predefinito", "lingue", "link")) return 1;
        if (has(text, "about", "developer", "help", "feedback", "information", "informazioni", "svilupp", "guida")) return 5;
        return 6;
    }

    private static int rankFor(String key) {
        String[] order = {"appearance", "address_bar", "homepage", "tabs", "default_browser", "languages", "accessibility", "privacy", "safety_hub", "content_settings", "notifications", "passwords", "autofill_payment_methods", "autofill_addresses", "downloads", "about_chrome", "developer"};
        if (key.equals("appearance")) return 0;
        for (int i = 0; i < order.length; i++) if (key.equals(order[i])) return i + 10;
        return 80;
    }

    private static int iconFor(String key, String title) {
        String text = (key + " " + title).toLowerCase(Locale.ROOT);
        if (has(text, "password")) return 4;
        if (has(text, "download")) return 5;
        if (has(text, "homepage", "pagina iniziale")) return 2;
        if (has(text, "privacy", "safe", "adblock", "security", "sicurezza")) return 3;
        if (has(text, "language", "lingue", "default_browser")) return 6;
        if (has(text, "about", "informazioni")) return 8;
        if (has(text, "payment", "pagamento")) return 9;
        if (has(text, "notification", "notifiche")) return 10;
        if (has(text, "tabs", "schede")) return 11;
        return 7;
    }

    private static boolean has(String text, String... words) {
        for (String word : words) if (text.contains(word)) return true;
        return false;
    }

    private static void openTheme(Activity activity) {
        try {
            Bundle args = new Bundle();
            args.putInt("theme_settings_entry", 0);
            Intent intent = new Intent();
            intent.setClassName(activity.getPackageName(), "org.chromium.chrome.browser.settings.SettingsActivity");
            intent.putExtra("show_fragment", "org.chromium.chrome.browser.night_mode.settings.ThemeSettingsFragment");
            intent.putExtra("show_fragment_args", args);
            activity.startActivity(intent);
        } catch (Throwable error) { failed(activity, error); }
    }

    private static String themeLabel() {
        try {
            Method method = Class.forName("iu8").getDeclaredMethod("a");
            method.setAccessible(true);
            int value = ((Number) method.invoke(null)).intValue();
            return value == 1 ? "Chiaro" : value == 2 ? "Scuro" : "Come il sistema";
        } catch (Throwable ignored) { return "Sistema, chiaro o scuro"; }
    }

    private static void failed(Activity activity, Throwable error) {
        Log.w(TAG, "Could not open setting", error);
        Toast.makeText(activity, "Impossibile aprire questa impostazione", Toast.LENGTH_SHORT).show();
    }

    private static Object field(Object target, String name) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try { Field field = type.getDeclaredField(name); field.setAccessible(true); return field.get(target); }
            catch (NoSuchFieldException ignored) {}
        }
        throw new NoSuchFieldException(name);
    }

    private static Object call(Object target, String name) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try { Method method = type.getDeclaredMethod(name); method.setAccessible(true); return method.invoke(target); }
            catch (NoSuchMethodException ignored) {}
        }
        throw new NoSuchMethodException(name);
    }

    private static String string(Object value) { return value == null ? "" : value.toString().trim(); }

    private static String activityFolder(Object preference) {
        try {
            android.content.Context context = (android.content.Context) field(preference, "r");
            return context.getSharedPreferences(context.getPackageName() + "_preferences", 0)
                    .getString(SettingsExtras.DOWNLOAD_FOLDER_LABEL_KEY, "Download");
        } catch (Throwable ignored) { return "Download"; }
    }

    private static final class Entry {
        final String key, title;
        String subtitle;
        final int group, icon;
        int rank;
        boolean enabled = true;
        Object preference;
        Runnable action;
        Entry(String key, String title, String subtitle, int group, int icon) {
            this.key = key; this.title = title; this.subtitle = subtitle; this.group = group; this.icon = icon;
        }
    }

    private static final class Home {
        final Activity activity;
        final Object fragment;
        final LinearLayout root, content;
        final ScrollView scroll;
        final float density;
        String signature = "";
        int textColor, secondaryColor, surfaceColor, lineColor, accentColor, backgroundColor;
        boolean rendering;

        Home(Activity activity, Object fragment, List<Entry> entries) {
            this.activity = activity; this.fragment = fragment;
            density = activity.getResources().getDisplayMetrics().density;
            root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setTag(ROOT_TAG);
            scroll = new ScrollView(activity);
            scroll.setFillViewport(true);
            scroll.setClipToPadding(false);
            scroll.setVerticalScrollBarEnabled(false);
            content = new LinearLayout(activity);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(16), dp(2), dp(16), dp(28));
            scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
            root.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
            render(entries);
        }

        int dp(float value) { return Math.round(density * value); }

        void update() {
            if (rendering) return;
            try {
                if (mainFragment(activity) != fragment) return;
                List<Entry> entries = collect(fragment);
                String next = signature(entries);
                if (!signature.equals(next)) render(entries);
            } catch (Throwable error) { Log.w(TAG, "Settings refresh failed", error); }
        }

        String folder() {
            return activity.getSharedPreferences(activity.getPackageName() + "_preferences", 0)
                    .getString(SettingsExtras.DOWNLOAD_FOLDER_LABEL_KEY, "Download");
        }

        String signature(List<Entry> entries) {
            StringBuilder result = new StringBuilder(themeLabel()).append('|').append(folder());
            for (Entry entry : entries) result.append('|').append(entry.key).append(':').append(entry.title).append(':').append(entry.subtitle).append(':').append(entry.enabled);
            return result.toString();
        }

        void palette() {
            boolean dark = (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            backgroundColor = Color.parseColor(dark ? "#111619" : "#EAF0F3");
            surfaceColor = Color.parseColor(dark ? "#1C2429" : "#FFFFFF");
            textColor = Color.parseColor(dark ? "#E6EDF1" : "#202B31");
            secondaryColor = Color.parseColor(dark ? "#A4B3BE" : "#63747F");
            lineColor = Color.parseColor(dark ? "#2B363E" : "#EBF0F3");
            accentColor = Color.parseColor(dark ? "#A8D4EF" : "#2C617E");
        }

        void render(List<Entry> nativeEntries) {
            rendering = true;
            try {
                int position = scroll.getScrollY();
                palette();
                root.setBackgroundColor(backgroundColor);
                content.removeAllViews();
                ArrayList<Entry> entries = new ArrayList<>(nativeEntries);
                Entry home = new Entry("essenziale_new_tab", "Nuova scheda", "Siti preferiti e personalizzazione", 0, 2);
                home.rank = 1; home.action = new Runnable() { @Override public void run() { SettingsExtras.open(activity, SettingsExtras.CUSTOMIZE_NTP_ID); } };
                entries.add(home);
                Entry extensions = new Entry("essenziale_extensions", "Estensioni", "Gestisci le estensioni installate", 5, 12);
                extensions.rank = 0; extensions.action = new Runnable() { @Override public void run() { SettingsExtras.open(activity, SettingsExtras.EXTENSIONS_MENU_ID); } };
                entries.add(extensions);
                Collections.sort(entries, new Comparator<Entry>() {
                    @Override public int compare(Entry left, Entry right) {
                        return left.group != right.group ? left.group - right.group : left.rank - right.rank;
                    }
                });
                for (int group = 0; group < GROUPS.length; group++) {
                    ArrayList<Entry> items = new ArrayList<>();
                    for (Entry entry : entries) if (entry.group == group) items.add(entry);
                    if (items.isEmpty()) continue;
                    TextView heading = text(GROUPS[group], 12, accentColor, true);
                    heading.setPadding(dp(8), dp(group == 0 ? 8 : 20), dp(8), dp(9));
                    content.addView(heading, new LinearLayout.LayoutParams(-1, -2));
                    LinearLayout card = new LinearLayout(activity);
                    card.setOrientation(LinearLayout.VERTICAL);
                    GradientDrawable background = new GradientDrawable();
                    background.setColor(surfaceColor); background.setCornerRadius(dp(18));
                    card.setBackground(background); card.setClipToOutline(true);
                    for (int i = 0; i < items.size(); i++) {
                        if (i > 0) {
                            View divider = new View(activity); divider.setBackgroundColor(lineColor);
                            LinearLayout.LayoutParams line = new LinearLayout.LayoutParams(-1, 1);
                            line.leftMargin = dp(56); line.rightMargin = dp(16); card.addView(divider, line);
                        }
                        card.addView(row(items.get(i)), new LinearLayout.LayoutParams(-1, -2));
                    }
                    content.addView(card, new LinearLayout.LayoutParams(-1, -2));
                }
                signature = signature(nativeEntries);
                final int restore = position;
                scroll.post(new Runnable() { @Override public void run() { scroll.scrollTo(0, restore); } });
            } finally { rendering = false; }
        }

        TextView text(String value, float size, int color, boolean medium) {
            TextView view = new TextView(activity);
            view.setText(value); view.setTextSize(size); view.setTextColor(color);
            view.setFontFeatureSettings("kern");
            view.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
            view.setIncludeFontPadding(false);
            return view;
        }

        View row(final Entry entry) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(15), dp(14), dp(15)); row.setMinimumHeight(dp(62));
            row.setBackground(new RippleDrawable(ColorStateList.valueOf(Color.argb(28, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))), null, null));
            row.setClickable(true); row.setFocusable(true); row.setEnabled(entry.enabled);
            if (!entry.enabled) row.setAlpha(0.45f);
            ImageView icon = new ImageView(activity); icon.setImageDrawable(new Glyph(entry.icon, accentColor));
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(22), dp(22));
            iconParams.rightMargin = dp(16); row.addView(icon, iconParams);
            LinearLayout labels = new LinearLayout(activity); labels.setOrientation(LinearLayout.VERTICAL);
            TextView title = text(label(entry), 16, textColor, false);
            title.setMaxLines(2); title.setEllipsize(TextUtils.TruncateAt.END);
            labels.addView(title, new LinearLayout.LayoutParams(-1, -2));
            if (!entry.subtitle.isEmpty() && !entry.subtitle.equalsIgnoreCase(label(entry))) {
                TextView subtitle = text(entry.subtitle, 12, secondaryColor, false);
                subtitle.setMaxLines(2); subtitle.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(-1, -2);
                subtitleParams.topMargin = dp(5); labels.addView(subtitle, subtitleParams);
            }
            row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));
            ImageView arrow = new ImageView(activity); arrow.setImageDrawable(new Glyph(0, secondaryColor));
            arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams arrowParams = new LinearLayout.LayoutParams(dp(16), dp(16));
            arrowParams.leftMargin = dp(12); row.addView(arrow, arrowParams);
            row.setContentDescription(label(entry) + (entry.subtitle.isEmpty() ? "" : ", " + entry.subtitle));
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    try {
                        if (entry.action != null) entry.action.run();
                        else if (entry.preference != null) call(entry.preference, "J");
                    } catch (Throwable error) { failed(activity, error); }
                }
            });
            return row;
        }
    }

    private static final class Glyph extends Drawable {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final int type;
        Glyph(int type, int color) { this.type = type; paint.setColor(color); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(1.7f); paint.setStrokeCap(Paint.Cap.ROUND); paint.setStrokeJoin(Paint.Join.ROUND); }
        @Override public void draw(Canvas canvas) {
            canvas.save(); canvas.translate(getBounds().left, getBounds().top); canvas.scale(getBounds().width()/24f, getBounds().height()/24f);
            Path p = new Path();
            switch (type) {
                case 0: p.moveTo(9,5); p.lineTo(16,12); p.lineTo(9,19); break;
                case 1: p.moveTo(17,3); p.cubicTo(5,1,1,16,10,20); p.cubicTo(15,23,21,19,21,14); p.cubicTo(12,17,9,7,17,3); p.close(); break;
                case 2: p.moveTo(3,11); p.lineTo(12,3); p.lineTo(21,11); p.moveTo(5,10); p.lineTo(5,21); p.lineTo(10,21); p.lineTo(10,15); p.lineTo(14,15); p.lineTo(14,21); p.lineTo(19,21); p.lineTo(19,10); break;
                case 3: p.moveTo(12,2); p.lineTo(21,6); p.lineTo(20,14); p.quadTo(18,20,12,23); p.quadTo(6,20,4,14); p.lineTo(3,6); p.close(); p.moveTo(8,12); p.lineTo(11,15); p.lineTo(16,9); break;
                case 4: canvas.drawCircle(8,8,4.5f,paint); p.moveTo(11,11); p.lineTo(21,21); p.moveTo(16,16); p.lineTo(19,13); p.moveTo(18,18); p.lineTo(21,15); break;
                case 5: p.moveTo(12,3); p.lineTo(12,16); p.moveTo(7,11); p.lineTo(12,16); p.lineTo(17,11); p.moveTo(3,17); p.lineTo(3,21); p.lineTo(21,21); p.lineTo(21,17); break;
                case 6: canvas.drawCircle(12,12,9,paint); canvas.drawOval(8,3,16,21,paint); p.moveTo(3,12); p.lineTo(21,12); break;
                case 8: canvas.drawCircle(12,12,9,paint); p.moveTo(12,11); p.lineTo(12,17); p.moveTo(12,7); p.lineTo(12,7.2f); break;
                case 9: canvas.drawRoundRect(3,5,21,19,3,3,paint); p.moveTo(3,10); p.lineTo(21,10); p.moveTo(6,15); p.lineTo(10,15); break;
                case 10: p.moveTo(5,17); p.lineTo(7,14); p.lineTo(7,9); p.cubicTo(7,2,17,2,17,9); p.lineTo(17,14); p.lineTo(19,17); p.close(); p.moveTo(10,21); p.lineTo(14,21); break;
                case 11: canvas.drawRoundRect(6,3,21,18,2,2,paint); p.moveTo(3,7); p.lineTo(3,21); p.lineTo(17,21); break;
                case 12: p.moveTo(3,9); p.lineTo(8,9); p.cubicTo(5,2,15,2,12,9); p.lineTo(21,9); p.lineTo(21,14); p.cubicTo(14,11,14,21,21,18); p.lineTo(21,22); p.lineTo(3,22); p.close(); break;
                default: p.moveTo(3,6); p.lineTo(21,6); p.moveTo(3,12); p.lineTo(21,12); p.moveTo(3,18); p.lineTo(21,18); canvas.drawCircle(8,6,2,paint); canvas.drawCircle(16,12,2,paint); canvas.drawCircle(10,18,2,paint); break;
            }
            canvas.drawPath(p,paint); canvas.restore();
        }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
