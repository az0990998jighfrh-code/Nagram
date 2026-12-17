package org.telegram.ui;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.Build;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;

public class LauncherIconController {
    public static void tryFixLauncherIconIfNeeded() {
        for (LauncherIcon icon : LauncherIcon.values()) {
            if (isEnabled(icon)) {
                return;
            }
        }

        setIcon(LauncherIcon.DEFAULT);
    }

    public static boolean isEnabled(LauncherIcon icon) {
        Context ctx = ApplicationLoader.applicationContext;
        int i = ctx.getPackageManager().getComponentEnabledSetting(icon.getComponentName(ctx));
        return i == PackageManager.COMPONENT_ENABLED_STATE_ENABLED || i == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && icon == LauncherIcon.DEFAULT;
    }

    public static void setIcon(LauncherIcon icon) {
        Context ctx = ApplicationLoader.applicationContext;
        PackageManager pm = ctx.getPackageManager();
        for (LauncherIcon i : LauncherIcon.values()) {
            pm.setComponentEnabledSetting(i.getComponentName(ctx), i == icon ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED :
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
        }
        applySplashTheme(icon);
    }

    private static final String SPLASH_THEME_VERSION_KEY = "splashThemeAppliedVersion";

    public static LauncherIcon getCurrentIcon() {
        for (LauncherIcon icon : LauncherIcon.values()) {
            if (isEnabled(icon)) {
                return icon;
            }
        }
        return LauncherIcon.DEFAULT;
    }

    /**
     * The system persists the splash theme by name, so it only needs to be re-applied
     * after install or update (theme names may change between builds).
     */
    public static void applySplashThemeIfNeeded(LaunchActivity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        SharedPreferences preferences = MessagesController.getGlobalMainSettings();
        if (preferences.getInt(SPLASH_THEME_VERSION_KEY, 0) == BuildVars.BUILD_VERSION) return;
        if (setSplashTheme(activity, getCurrentIcon())) {
            preferences.edit().putInt(SPLASH_THEME_VERSION_KEY, BuildVars.BUILD_VERSION).apply();
        }
    }

    private static void applySplashTheme(LauncherIcon icon) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        SharedPreferences preferences = MessagesController.getGlobalMainSettings();
        if (setSplashTheme(LaunchActivity.instance, icon)) {
            preferences.edit().putInt(SPLASH_THEME_VERSION_KEY, BuildVars.BUILD_VERSION).apply();
        } else {
            // Retry from LaunchActivity on next start.
            preferences.edit().remove(SPLASH_THEME_VERSION_KEY).apply();
        }
    }

    private static boolean setSplashTheme(LaunchActivity activity, LauncherIcon icon) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || activity == null) return false;
        try {
            activity.getSplashScreen().setSplashScreenTheme(icon.splashTheme);
            return true;
        } catch (Exception e) {
            FileLog.e(e);
            return false;
        }
    }

    public enum LauncherIcon {
        // Exclusive Mahmad Paydar icon collection.
        DEFAULT("DefaultIcon", R.drawable.mp_icon_gold_bg, R.drawable.mp_icon_gold_fg, R.string.AppIconMahmadGold, Resources.ID_NULL),
        ROSE("MahmadRoseIcon", R.drawable.mp_icon_rose_bg, R.drawable.mp_icon_rose_fg, R.string.AppIconMahmadRose, Resources.ID_NULL),
        NEBULA("MahmadNebulaIcon", R.drawable.mp_icon_nebula_bg, R.drawable.mp_icon_nebula_fg, R.string.AppIconMahmadNebula, Resources.ID_NULL),
        BLACK_GLASS("MahmadBlackGlassIcon", R.drawable.mp_icon_glass_bg, R.drawable.mp_icon_glass_fg, R.string.AppIconMahmadBlackGlass, Resources.ID_NULL);

        public final String key;
        public final int background;
        public final int foreground;
        public final int title;
        public final boolean premium;
        public final int splashTheme;

        private ComponentName componentName;

        public ComponentName getComponentName(Context ctx) {
            if (componentName == null) {
                componentName = new ComponentName(ctx.getPackageName(), "org.telegram.messenger." + key);
            }
            return componentName;
        }

        LauncherIcon(String key, int background, int foreground, int title, int splashTheme) {
            this(key, background, foreground, title, false, splashTheme);
        }

        LauncherIcon(String key, int background, int foreground, int title, boolean premium, int splashTheme) {
            this.key = key;
            this.background = background;
            this.foreground = foreground;
            this.title = title;
            this.premium = premium;
            this.splashTheme = splashTheme;
        }
    }
}
