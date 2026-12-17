package tw.nekomimi.nekogram.helpers;

import android.content.Context;

import org.telegram.messenger.FileLog;
import org.telegram.ui.ActionBar.Theme;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.HashMap;

public final class MahmadThemeHelper {

    public static final int BASE_LIGHT = 0;
    public static final int BASE_DARK = 1;
    public static final int ACCENT_COUNT = 6;

    private MahmadThemeHelper() {
    }

    public static int getAccentColor(int base, int accent) {
        if (base == BASE_DARK) {
            int[] colors = {0xFF4257D6, 0xFFD6427E, 0xFF1E9E6A, 0xFFD98B1E, 0xFF8A42D6, 0xFF1E9EB8};
            return colors[clampAccent(accent)];
        }
        int[] colors = {0xFF4257D6, 0xFFD6427E, 0xFF1E9E6A, 0xFFD98B1E, 0xFF8A42D6, 0xFF1E9EB8};
        return colors[clampAccent(accent)];
    }

    public static int getAccentLight(int base, int accent) {
        if (base == BASE_DARK) {
            int[] colors = {0xFF6F8AFF, 0xFFFF8BB8, 0xFF5AD9A0, 0xFFFFD070, 0xFFC29BFF, 0xFF64DCF0};
            return colors[clampAccent(accent)];
        }
        int[] colors = {0xFF4F6BFF, 0xFFFF75AC, 0xFF3FD18F, 0xFFF0BE55, 0xFFB07CFF, 0xFF4FD1E8};
        return colors[clampAccent(accent)];
    }

    public static int getAccentDark(int base, int accent) {
        if (base == BASE_DARK) {
            int[] colors = {0xFF2E44B8, 0xFFA82A5E, 0xFF147A50, 0xFFA86312, 0xFF6A2BA8, 0xFF14788E};
            return colors[clampAccent(accent)];
        }
        int[] colors = {0xFF2E44B8, 0xFFA82A5E, 0xFF147A50, 0xFFA86312, 0xFF6A2BA8, 0xFF14788E};
        return colors[clampAccent(accent)];
    }

    private static int clampAccent(int accent) {
        if (accent < 0 || accent >= ACCENT_COUNT) return 0;
        return accent;
    }

    private static HashMap<Integer, Integer> buildColorMap(int base, int accent, boolean gradient) {
        HashMap<Integer, Integer> map = new HashMap<>();
        if (base == BASE_DARK) {
            int[] header = {0xFF101426, 0xFF241018, 0xFF0D1F18, 0xFF241A0A, 0xFF1C102A, 0xFF0A1F26};
            int[] deepest = {0xFF070A12, 0xFF12070B, 0xFF060D0A, 0xFF100B05, 0xFF0B0612, 0xFF050D10};
            int[] background = {0xFF0B0E1A, 0xFF1A0C12, 0xFF0A1410, 0xFF1A1308, 0xFF120B1C, 0xFF08161B};
            int[] surface1 = {0xFF151B2E, 0xFF2A121D, 0xFF10261D, 0xFF2A1E0C, 0xFF221633, 0xFF0D262E};
            int[] surface2 = {0xFF1E2740, 0xFF3A1A2A, 0xFF18382B, 0xFF3A2A12, 0xFF302046, 0xFF123640};
            int[] surface3 = {0xFF2A3554, 0xFF4A2238, 0xFF224A3A, 0xFF4A3618, 0xFF3E2B5A, 0xFF194752};
            int[] outBubble = {0xFF1F3A8A, 0xFF8A1F4A, 0xFF0F5E3D, 0xFF7A4A0B, 0xFF4B1F8A, 0xFF0F5E78};
            int[] outDark = {0xFF182C6B, 0xFF6E173C, 0xFF0B4A30, 0xFF5E3806, 0xFF3A166E, 0xFF0B4A5E};
            int[] gradient1 = {0xFF2A4CC7, 0xFFB02A60, 0xFF1E7A52, 0xFFA86312, 0xFF6A2BA8, 0xFF14788E};
            int[] gradient2 = {0xFF4F6BFF, 0xFFFF75AC, 0xFF3FD18F, 0xFFF0BE55, 0xFFB07CFF, 0xFF4FD1E8};
            int[] gradient3 = {0xFFD9A441, 0xFFFFD1E1, 0xFFB6F0D2, 0xFFFFE2A8, 0xFFE2C8FF, 0xFFC8F5FF};
            int[] subtitle = {0xFFD8C08A, 0xFFF3B6C9, 0xFFA8DCC2, 0xFFF3D08A, 0xFFD3B6F3, 0xFFA8E4EE};
            int i = clampAccent(accent);
            int accentMain = getAccentColor(base, accent);
            int accentLight = getAccentLight(base, accent);
            int accentDark = getAccentDark(base, accent);
            int flatGradient = outBubble[i];
            map.put(0xFFF2C46D, accentLight);
            map.put(0xFFBDB29C, subtitle[i]);
            map.put(0xFF1A1816, surface1[i]);
            map.put(0xFF100E0C, header[i]);
            map.put(0xFF0B0907, background[i]);
            map.put(0xFF070605, deepest[i]);
            map.put(0xFF1C1813, surface2[i]);
            map.put(0xFF2A2620, surface2[i]);
            map.put(0xFF27211A, surface3[i]);
            map.put(0xFF3A3327, surface3[i]);
            map.put(0xFF2D2150, header[i]);
            map.put(0xFF05030C, deepest[i]);
            map.put(0xFF0A0518, deepest[i]);
            map.put(0xFF8A5A16, outBubble[i]);
            map.put(0xFFB07A22, gradient ? gradient1[i] : flatGradient);
            map.put(0xFFD9A441, gradient ? gradient2[i] : flatGradient);
            map.put(0xFFFF5FA2, gradient ? gradient3[i] : flatGradient);
            map.put(0xFF6E4710, outDark[i]);
            // Accent constants used by controls, links and selected states.
            map.put(0xFFE8D9B5, accentLight);
            map.put(0xFFE0A84A, accentMain);
            map.put(0xFFD9A441, gradient ? gradient2[i] : flatGradient);
            return map;
        }

        int[] header = {0xFF101B3A, 0xFF3A1024, 0xFF0D2F24, 0xFF3A2508, 0xFF25113A, 0xFF0A2C36};
        int[] subtitle = {0xFFD8C08A, 0xFFF3B6C9, 0xFFA8DCC2, 0xFFF3D08A, 0xFFD3B6F3, 0xFFA8E4EE};
        int[] bg = {0xFFFFFBF4, 0xFFFFF7FA, 0xFFF7FCF8, 0xFFFFFCF5, 0xFFFBF8FF, 0xFFF6FCFD};
        int[] bgGray = {0xFFF5EFE3, 0xFFF9EEEB, 0xFFE8F3EC, 0xFFF7EFE0, 0xFFF0EAF8, 0xFFE6F3F6};
        int[] wallpaper = {0xFFF7F1E6, 0xFFF7EAEA, 0xFFE7F2EA, 0xFFF5EBD8, 0xFFF1E9F7, 0xFFE4F1F4};
        int[] dialog = {0xFFFFFDF8, 0xFFFFFBFD, 0xFFFAFFFB, 0xFFFFFDF7, 0xFFFDFBFF, 0xFFFAFEFF};
        int[] inSelected = {0xFFF4EDDF, 0xFFF7E4EA, 0xFFDFF2E7, 0xFFF5E8CC, 0xFFEEE3F7, 0xFFDDF1F4};
        int[] outBubble = {0xFF1F3A8A, 0xFF8A1F4A, 0xFF0F5E3D, 0xFF7A4A0B, 0xFF4B1F8A, 0xFF0F5E78};
        int[] outDark = {0xFF182C6B, 0xFF6E173C, 0xFF0B4A30, 0xFF5E3806, 0xFF3A166E, 0xFF0B4A5E};
        int[] gradient1 = {0xFF2A4CC7, 0xFFB02A60, 0xFF1E7A52, 0xFFA86312, 0xFF6A2BA8, 0xFF14788E};
        int[] gradient2 = {0xFF4F6BFF, 0xFFFF75AC, 0xFF3FD18F, 0xFFF0BE55, 0xFFB07CFF, 0xFF4FD1E8};
        int[] gradient3 = {0xFFD9A441, 0xFFFFD1E1, 0xFFB6F0D2, 0xFFFFE2A8, 0xFFE2C8FF, 0xFFC8F5FF};
        int[] muted = {0xFFC5CDEB, 0xFFF3C5D5, 0xFFB9E3CC, 0xFFEAD1A2, 0xFFD7C2F0, 0xFFB5E2EA};
        int[] lightBg = {0xFFE3E8FF, 0xFFFFE4EE, 0xFFD9F5E5, 0xFFFFEBC5, 0xFFE9DBFF, 0xFFD9F6FB};
        int[] linkOut = {0xFFFFE3F3, 0xFFFFE3F3, 0xFFE3FFEF, 0xFFFFF3D9, 0xFFF3E3FF, 0xFFE3FBFF};
        int i = clampAccent(accent);
        int accentMain = getAccentColor(base, accent);
        int accentLight = getAccentLight(base, accent);
        int accentDark = getAccentDark(base, accent);
        int flatGradient = outBubble[i];
        map.put(0xFF4257D6, accentMain);
        map.put(0xFF2E44B8, accentDark);
        map.put(0xFF101B3A, header[i]);
        map.put(0xFFD8C08A, subtitle[i]);
        map.put(0xFF1F3A8A, outBubble[i]);
        map.put(0xFF2A4CC7, gradient ? gradient1[i] : flatGradient);
        map.put(0xFF4F6BFF, gradient ? gradient2[i] : flatGradient);
        map.put(0xFFD9A441, gradient ? gradient3[i] : flatGradient);
        map.put(0xFF182C6B, outDark[i]);
        map.put(0xFF1035A4, accentDark);
        map.put(0xFFFFE3F3, linkOut[i]);
        map.put(0x8023307F, 0x80000000 | (header[i] & 0xFFFFFF));
        map.put(0xFFC5CDEB, muted[i]);
        map.put(0xFFE3E8FF, lightBg[i]);
        map.put(0xFFF4EDDF, inSelected[i]);
        map.put(0xFFFFFBF4, bg[i]);
        map.put(0xFFF5EFE3, bgGray[i]);
        map.put(0xFFF7F1E6, wallpaper[i]);
        map.put(0xFFFFFDF8, dialog[i]);
        map.put(0xFF17203A, 0xFF17203A);
        // Some accent shades are repeated across secondary controls.
        map.put(0xFF3A4AAA, accentMain);
        map.put(0xFF241653, header[i]);
        return map;
    }

    public static void applyCustomTheme(Context context, int base, int accent, boolean gradient) {
        File cacheFile = null;
        try {
            String template = base == BASE_DARK ? "mahmadobsidian.attheme" : "mahmadroyal.attheme";
            HashMap<Integer, Integer> colorMap = buildColorMap(base, accent, gradient);
            cacheFile = new File(context.getCacheDir(), "mahmad_custom.attheme");
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(context.getAssets().open(template), "UTF-8"));
                 BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(cacheFile), "UTF-8"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    int eq = line.indexOf('=');
                    if (eq > 0) {
                        String value = line.substring(eq + 1).trim();
                        try {
                            int color = Integer.parseInt(value);
                            Integer replacement = colorMap.get(color);
                            if (replacement != null) {
                                line = line.substring(0, eq + 1) + replacement;
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    writer.write(line);
                    writer.newLine();
                }
            }
            Theme.applyThemeFile(cacheFile, "Mahmad Custom", null, false);
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }
}
