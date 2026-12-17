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

import tw.nekomimi.nekogram.NekoConfig;
import xyz.nextalone.nagram.NaConfig;

public class MahmadQuickPanelCell extends FrameLayout {

    public interface Listener {
        void onOpenThemes();
        void onOpenIcons();
    }

    private final QuickButton antiDeleteButton;
    private final QuickButton ghostButton;
    private final QuickButton themeButton;
    private final QuickButton iconsButton;
    private Listener listener;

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

        TextView title = new TextView(context);
        title.setText(LocaleController.getString(R.string.MahmadQuickAccess));
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        title.setTypeface(AndroidUtilities.bold());
        title.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        panel.addView(title, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView subtitle = new TextView(context);
        subtitle.setText(LocaleController.getString(R.string.MahmadQuickAccessSubtitle));
        subtitle.setTextColor(0xCCFFFFFF);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        subtitle.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        LinearLayout.LayoutParams subtitleLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subtitleLp.topMargin = AndroidUtilities.dp(2);
        panel.addView(subtitle, subtitleLp);

        LinearLayout buttonsRow = new LinearLayout(context);
        buttonsRow.setOrientation(LinearLayout.HORIZONTAL);
        buttonsRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = AndroidUtilities.dp(13);
        panel.addView(buttonsRow, rowLp);

        antiDeleteButton = new QuickButton(context, R.drawable.msg_delete, 0xFFE4485F, 0xFFFF7A8C,
                LocaleController.getString(R.string.QuickAntiDelete));
        antiDeleteButton.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            boolean value = !NaConfig.INSTANCE.getKeepDeletedMessages().Bool();
            NaConfig.INSTANCE.getKeepDeletedMessages().setConfigBool(value);
            updateStates();
        });
        buttonsRow.addView(antiDeleteButton, weightedParams());

        ghostButton = new QuickButton(context, R.drawable.msg_secret, 0xFF6A3DF0, 0xFFA07CFF,
                LocaleController.getString(R.string.QuickGhost));
        ghostButton.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            NekoConfig.toggleGhostMode();
            NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
            updateStates();
        });
        buttonsRow.addView(ghostButton, weightedParams());

        themeButton = new QuickButton(context, R.drawable.msg_theme, 0xFFE03C86, 0xFFFF75AC,
                LocaleController.getString(R.string.QuickThemes));
        themeButton.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (listener != null) listener.onOpenThemes();
        });
        buttonsRow.addView(themeButton, weightedParams());

        iconsButton = new QuickButton(context, R.drawable.msg_premium_icons, 0xFFB07816, 0xFFF0BE55,
                LocaleController.getString(R.string.QuickIcons));
        iconsButton.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            if (listener != null) listener.onOpenIcons();
        });
        buttonsRow.addView(iconsButton, weightedParams());

        updateStates();
    }

    private LinearLayout.LayoutParams weightedParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(AndroidUtilities.dp(3), 0, AndroidUtilities.dp(3), 0);
        return lp;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void updateStates() {
        antiDeleteButton.setState(NaConfig.INSTANCE.getKeepDeletedMessages().Bool(),
                LocaleController.getString(NaConfig.INSTANCE.getKeepDeletedMessages().Bool() ? R.string.QuickOn : R.string.QuickOff));
        boolean ghost = NekoConfig.isGhostModeActive();
        ghostButton.setState(ghost, LocaleController.getString(ghost ? R.string.QuickActive : R.string.QuickInactive));
        themeButton.setState(true, LocaleController.getString(R.string.QuickChange));
        iconsButton.setState(true, LocaleController.getString(R.string.QuickChange));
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
