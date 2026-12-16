package xyz.nextalone.nagram.helper;

import java.util.Locale;

public class BackupFileHelper {

    public static final String STICKERS_SUFFIX = ".mahmadpaydar-stickers.json";
    public static final String SETTINGS_SUFFIX = ".mahmadpaydar-settings.json";

    public static boolean isStickersFile(String name) {
        return endsWith(name, STICKERS_SUFFIX);
    }

    public static boolean isSettingsFile(String name) {
        return endsWith(name, SETTINGS_SUFFIX);
    }

    private static boolean endsWith(String name, String suffix) {
        return name != null && name.toLowerCase(Locale.ROOT).endsWith(suffix);
    }
}
