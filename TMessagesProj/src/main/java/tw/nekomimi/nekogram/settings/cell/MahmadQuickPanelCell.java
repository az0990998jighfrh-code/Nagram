package tw.nekomimi.nekogram.settings.cell;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.ActionBar.Theme;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import tw.nekomimi.nekogram.NekoConfig;
import xyz.nextalone.nagram.NaConfig;

public class MahmadQuickPanelCell extends FrameLayout {

    public interface Listener {
        void onOpenThemes();
        void onOpenIcons();
        void onOpenSavedMessages();
        void onOpenPasscode();
        void onCustomize();
    }

    private static final String DEFAULT_ACTIONS = "antiDelete,ghost,themes,icons";
    private static final String[] ALL_ACTIONS = new String[]{
            "antiDelete", "ghost", "themes", "icons", "saved", "passcode"
    };

    private final LinearLayout buttonsContainer;
    private final Map<String, QuickButton> buttons = new LinkedHashMap<>();
    private Listener listener;
    private String lastActions;

    public MahmadQuickPanelCell(Context context) {
        super(context);
        setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(12), AndroidUtilities.dp(12), AndroidUtilities.dp(4));

        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(14), AndroidUtilities.dp(16), AndroidUtilities.dp(13));

        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF1B1036, 0xFF35145F, 0xFF6B2BB8}
        );
        background.setCornerRadius(AndroidUtilities.dp(22));
        background.setStroke(AndroidUtilities.dp(1), 0x33FFFFFF);
        panel.setBackground(background);
        addView(panel, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        LinearLayout headerRow = new LinearLayout(context);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        panel.addView(headerRow, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(context);
        title.setText(LocaleController.getString(R.string.MahmadQuickAccess));
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        title.setTypeface(AndroidUtilities.bold());
        title.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        headerRow.addView(title, titleLp);

        TextView customize = new TextView(context);
        customize.setText(LocaleController.getString(R.string.QuickCustomize));
        customize.setTextColor(0xCCFFFFFF);
        customize.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        customize.setTypeface(AndroidUtilities.bold());
        customize.setGravity(Gravity.CENTER);
        customize.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(5), AndroidUtilities.dp(10), AndroidUtilities.dp(5));
        customize.setBackground(Theme.createSimpleSelectorRoundRectDrawable(AndroidUtilities.dp(11), 0x22FFFFFF, 0x44FFFFFF));
        customize.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (listener != null) listener.onCustomize();
        });
        headerRow.addView(customize, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView subtitle = new TextView(context);
        subtitle.setText(LocaleController.getString(R.string.MahmadQuickAccessSubtitle));
        subtitle.setTextColor(0xCCFFFFFF);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        subtitle.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        LinearLayout.LayoutParams subtitleLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subtitleLp.topMargin = AndroidUtilities.dp(2);
        panel.addView(subtitle, subtitleLp);

        buttonsContainer = new LinearLayout(context);
        buttonsContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = AndroidUtilities.dp(11);
        panel.addView(buttonsContainer, rowLp);

        updateStates();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    private static String sanitizeActions(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return DEFAULT_ACTIONS;
        }
        StringBuilder result = new StringBuilder();
        for (String action : raw.split(",")) {
            String value = action.trim();
            if (value.isEmpty()) continue;
            boolean valid = false;
            for (String allowed : ALL_ACTIONS) {
                if (allowed.equals(value)) {
                    valid = true;
                    break;
                }
            }
            if (!valid) continue;
            if (result.indexOf(value) >= 0) continue;
            if (result.length() > 0) result.append(',');
            result.append(value);
        }
        return result.length() == 0 ? DEFAULT_ACTIONS : result.toString();
    }

    private static String getLabel(String action) {
        switch (action) {
            case "antiDelete":
                return LocaleController.getString(R.string.QuickAntiDelete);
            case "ghost":
                return LocaleController.getString(R.string.QuickGhost);
            case "themes":
                return LocaleController.getString(R.string.QuickThemes);
            case "icons":
                return LocaleController.getString(R.string.QuickIcons);
            case "saved":
                return LocaleController.getString(R.string.QuickSaved);
            case "passcode":
                return LocaleController.getString(R.string.QuickLock);
            default:
                return "";
        }
    }

    private static int getIcon(String action) {
        switch (action) {
            case "antiDelete":
                return R.drawable.msg_delete;
            case "ghost":
                return R.drawable.msg_secret;
            case "themes":
                return R.drawable.msg_theme;
            case "icons":
                return R.drawable.msg_premium_icons;
            case "saved":
                return R.drawable.menu_saved;
            case "passcode":
                return R.drawable.mp_ic_passcode;
            default:
                return R.drawable.msg_theme;
        }
    }

    private static int getColorStart(String action) {
        switch (action) {
            case "antiDelete":
                return 0xFFE4485F;
            case "ghost":
                return 0xFF6A3DF0;
            case "themes":
                return 0xFFE03C86;
            case "icons":
                return 0xFFB07816;
            case "saved":
                return 0xFF1478C9;
            case "passcode":
                return 0xFF138A5B;
            default:
                return 0xFF6B2BB8;
        }
    }

    private static int getColorEnd(String action) {
        switch (action) {
            case "antiDelete":
                return 0xFFFF7A8C;
            case "ghost":
                return 0xFFA07CFF;
            case "themes":
                return 0xFFFF75AC;
            case "icons":
                return 0xFFF0BE55;
            case "saved":
                return 0xFF55C1FF;
            case "passcode":
                return 0xFF52D99A;
            default:
                return 0xFFB07CFF;
        }
    }

    private void rebuildButtons(String actions) {
        buttonsContainer.removeAllViews();
        buttons.clear();
        List<String> list = new ArrayList<>();
        for (String action : actions.split(",")) {
            if (!action.isEmpty()) list.add(action);
        }
        int columns = list.size() > 4 ? 3 : Math.max(1, list.size());
        LinearLayout row = null;
        for (int i = 0; i < list.size(); i++) {
            if (i % columns == 0) {
                row = new LinearLayout(getContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                if (i > 0) rowLp.topMargin = AndroidUtilities.dp(4);
                buttonsContainer.addView(row, rowLp);
            }
            String action = list.get(i);
            QuickButton button = new QuickButton(getContext(), getIcon(action), getColorStart(action), getColorEnd(action), getLabel(action));
            button.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                onActionClick(action);
            });
            buttons.put(action, button);
            row.addView(button, weightedParams());
        }
        lastActions = actions;
    }

    private LinearLayout.LayoutParams weightedParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(AndroidUtilities.dp(3), 0, AndroidUtilities.dp(3), 0);
        return lp;
    }

    private void onActionClick(String action) {
        switch (action) {
            case "antiDelete": {
                boolean value = !NaConfig.INSTANCE.getKeepDeletedMessages().Bool();
                NaConfig.INSTANCE.getKeepDeletedMessages().setConfigBool(value);
                updateStates();
                break;
            }
            case "ghost": {
                NekoConfig.toggleGhostMode();
                NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
                updateStates();
                break;
            }
            case "themes":
                if (listener != null) listener.onOpenThemes();
                break;
            case "icons":
                if (listener != null) listener.onOpenIcons();
                break;
            case "saved":
                if (listener != null) listener.onOpenSavedMessages();
                break;
            case "passcode":
                if (listener != null) listener.onOpenPasscode();
                break;
        }
    }

    public void updateStates() {
        String actions = sanitizeActions(NekoConfig.quickPanelActions.String());
        if (!actions.equals(lastActions)) {
            rebuildButtons(actions);
        }
        for (Map.Entry<String, QuickButton> entry : buttons.entrySet()) {
            String action = entry.getKey();
            QuickButton button = entry.getValue();
            if ("antiDelete".equals(action)) {
                boolean enabled = NaConfig.INSTANCE.getKeepDeletedMessages().Bool();
                button.setState(enabled, LocaleController.getString(enabled ? R.string.QuickOn : R.string.QuickOff));
            } else if ("ghost".equals(action)) {
                boolean active = NekoConfig.isGhostModeActive();
                button.setState(active, LocaleController.getString(active ? R.string.QuickActive : R.string.QuickInactive));
            } else {
                button.setState(true, LocaleController.getString(R.string.QuickOpen));
            }
        }
    }

    private static class QuickButton extends LinearLayout {
        private final ImageView iconView;
        private final TextView stateView;
        private final int colorStart;
        private final int colorEnd;

        QuickButton(Context context, int iconRes, int colorStart, int colorEnd, String label) {
            super(context);
            this.colorStart = colorStart;
            this.colorEnd = colorEnd;
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER_HORIZONTAL);
            setPadding(AndroidUtilities.dp(2), AndroidUtilities.dp(6), AndroidUtilities.dp(2), AndroidUtilities.dp(6));
            setBackground(Theme.createSimpleSelectorRoundRectDrawable(AndroidUtilities.dp(16), Color.TRANSPARENT, 0x26FFFFFF));

            FrameLayout iconBg = new FrameLayout(context);
            GradientDrawable circle = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{colorStart, colorEnd});
            circle.setShape(GradientDrawable.OVAL);
            iconBg.setBackground(circle);

            iconView = new ImageView(context);
            iconView.setImageResource(iconRes);
            iconView.setColorFilter(Color.WHITE);
            iconView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            iconBg.addView(iconView, new FrameLayout.LayoutParams(AndroidUtilities.dp(23), AndroidUtilities.dp(23), Gravity.CENTER));
            addView(iconBg, new LinearLayout.LayoutParams(AndroidUtilities.dp(42), AndroidUtilities.dp(42)));

            TextView titleView = new TextView(context);
            titleView.setText(label);
            titleView.setTextColor(Color.WHITE);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
            titleView.setTypeface(AndroidUtilities.bold());
            titleView.setSingleLine(true);
            titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
            titleView.setGravity(Gravity.CENTER_HORIZONTAL);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            titleLp.topMargin = AndroidUtilities.dp(6);
            addView(titleView, titleLp);

            stateView = new TextView(context);
            stateView.setTextColor(0xCCFFFFFF);
            stateView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
            stateView.setSingleLine(true);
            stateView.setGravity(Gravity.CENTER_HORIZONTAL);
            addView(stateView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        }

        void setState(boolean active, String state) {
            stateView.setText(state);
            iconView.setAlpha(active ? 1f : 0.62f);
            stateView.setAlpha(active ? 0.95f : 0.65f);
            setAlpha(active ? 1f : 0.86f);
        }
    }
}
