package tw.nekomimi.nekogram.settings;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.TextCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Cells.TextSettingsCell;
import org.telegram.ui.ThemeActivity;

import tw.nekomimi.nekogram.NekoConfig;
import tw.nekomimi.nekogram.helpers.MahmadThemeHelper;

public class MahmadThemeBuilderActivity extends BaseNekoSettingsActivity {

    private int headerRow;
    private int baseRow;
    private int accentRow;
    private int gradientRow;
    private int fontRow;
    private int applyRow;
    private int themesRow;
    private int infoRow;

    private final int[] accentNames = new int[]{
            R.string.MahmadThemeAccentRoyal,
            R.string.MahmadThemeAccentRose,
            R.string.MahmadThemeAccentEmerald,
            R.string.MahmadThemeAccentAmber,
            R.string.MahmadThemeAccentViolet,
            R.string.MahmadThemeAccentCyan
    };

    @Override
    protected void updateRows() {
        super.updateRows();
        headerRow = addRow("header");
        baseRow = addRow("base");
        accentRow = addRow("accent");
        gradientRow = addRow("gradient");
        fontRow = addRow("font");
        applyRow = addRow("apply");
        themesRow = addRow("themes");
        infoRow = addRow("info");
    }

    @Override
    protected void onItemClick(View view, int position, float x, float y) {
        if (position == baseRow) {
            showBaseDialog();
        } else if (position == accentRow) {
            showAccentDialog();
        } else if (position == gradientRow) {
            boolean value = !NekoConfig.mahmadThemeGradient.Bool();
            NekoConfig.mahmadThemeGradient.setConfigBool(value);
            ((TextCheckCell) view).setChecked(value);
            applyThemeAndNotify();
        } else if (position == fontRow) {
            boolean value = !NekoConfig.mahmadPersianFont.Bool();
            NekoConfig.mahmadPersianFont.setConfigBool(value);
            ((TextCheckCell) view).setChecked(value);
            showRestartBulletin();
        } else if (position == applyRow) {
            applyThemeAndNotify();
        } else if (position == themesRow) {
            presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
        }
    }

    private void showBaseDialog() {
        Activity parent = getParentActivity();
        if (parent == null) return;
        String[] items = new String[]{
                LocaleController.getString(R.string.MahmadThemeBaseLight),
                LocaleController.getString(R.string.MahmadThemeBaseDark)
        };
        int checked = NekoConfig.mahmadThemeBase.Int() == MahmadThemeHelper.BASE_DARK ? 1 : 0;
        AlertDialog.Builder builder = new AlertDialog.Builder(parent);
        builder.setTitle(LocaleController.getString(R.string.MahmadThemeBase));
        builder.setSingleChoiceItems(items, checked, (dialog, which) -> {
            NekoConfig.mahmadThemeBase.setConfigInt(which == 1 ? MahmadThemeHelper.BASE_DARK : MahmadThemeHelper.BASE_LIGHT);
            dialog.dismiss();
            refreshRows();
            applyThemeAndNotify();
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        builder.show();
    }

    private void showAccentDialog() {
        Activity parent = getParentActivity();
        if (parent == null) return;
        String[] items = new String[accentNames.length];
        for (int i = 0; i < accentNames.length; i++) {
            items[i] = LocaleController.getString(accentNames[i]);
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(parent);
        builder.setTitle(LocaleController.getString(R.string.MahmadThemeAccent));
        builder.setSingleChoiceItems(items, NekoConfig.mahmadThemeAccent.Int(), (dialog, which) -> {
            NekoConfig.mahmadThemeAccent.setConfigInt(which);
            dialog.dismiss();
            refreshRows();
            applyThemeAndNotify();
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        builder.show();
    }

    private void refreshRows() {
        if (listAdapter != null) {
            listAdapter.notifyDataSetChanged();
        }
    }

    private void applyThemeAndNotify() {
        Context context = getParentActivity();
        if (context == null) context = ApplicationLoader.applicationContext;
        if (context != null) {
            MahmadThemeHelper.applyCustomTheme(context,
                    NekoConfig.mahmadThemeBase.Int(),
                    NekoConfig.mahmadThemeAccent.Int(),
                    NekoConfig.mahmadThemeGradient.Bool());
            Toast.makeText(context, LocaleController.getString(R.string.MahmadThemeApplied), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected String getActionBarTitle() {
        return LocaleController.getString(R.string.MahmadThemeBuilder);
    }

    @Override
    protected String getKey() {
        return "themeBuilder";
    }

    @Override
    protected BaseListAdapter createAdapter(Context context) {
        return new ListAdapter(context);
    }

    private class ListAdapter extends BaseListAdapter {
        ListAdapter(Context context) {
            super(context);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position, boolean partial, boolean divider) {
            switch (holder.getItemViewType()) {
                case TYPE_HEADER: {
                    HeaderCell headerCell = (HeaderCell) holder.itemView;
                    headerCell.setText(LocaleController.getString(R.string.MahmadThemeBuilderTitle));
                    break;
                }
                case TYPE_SETTINGS: {
                    TextSettingsCell cell = (TextSettingsCell) holder.itemView;
                    if (position == baseRow) {
                        String value = LocaleController.getString(NekoConfig.mahmadThemeBase.Int() == MahmadThemeHelper.BASE_DARK
                                ? R.string.MahmadThemeBaseDark : R.string.MahmadThemeBaseLight);
                        cell.setTextAndValue(LocaleController.getString(R.string.MahmadThemeBase), value, divider);
                    } else if (position == accentRow) {
                        int index = NekoConfig.mahmadThemeAccent.Int();
                        if (index < 0 || index >= accentNames.length) index = 0;
                        cell.setTextAndValue(LocaleController.getString(R.string.MahmadThemeAccent), LocaleController.getString(accentNames[index]), divider);
                    }
                    break;
                }
                case TYPE_CHECK: {
                    TextCheckCell cell = (TextCheckCell) holder.itemView;
                    if (position == gradientRow) {
                        cell.setTextAndCheck(LocaleController.getString(R.string.MahmadThemeGradient), NekoConfig.mahmadThemeGradient.Bool(), divider);
                    } else if (position == fontRow) {
                        cell.setTextAndCheck(LocaleController.getString(R.string.MahmadPersianFont), NekoConfig.mahmadPersianFont.Bool(), divider);
                    }
                    break;
                }
                case TYPE_TEXT: {
                    TextCell cell = (TextCell) holder.itemView;
                    if (position == applyRow) {
                        cell.setTextAndIcon(LocaleController.getString(R.string.MahmadThemeApply), R.drawable.msg_theme, divider);
                    } else if (position == themesRow) {
                        cell.setTextAndIcon(LocaleController.getString(R.string.MahmadThemeOpenThemes), R.drawable.msg_theme, divider);
                    }
                    break;
                }
                case TYPE_INFO_PRIVACY: {
                    TextInfoPrivacyCell cell = (TextInfoPrivacyCell) holder.itemView;
                    String info = LocaleController.getString(R.string.MahmadThemeBuilderInfo);
                    if (NekoConfig.mahmadPersianFont.Bool()) {
                        info += "\n\n" + LocaleController.getString(R.string.MahmadPersianFontInfo);
                    }
                    cell.setText(info);
                    break;
                }
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (position == headerRow) return TYPE_HEADER;
            if (position == baseRow || position == accentRow) return TYPE_SETTINGS;
            if (position == gradientRow || position == fontRow) return TYPE_CHECK;
            if (position == applyRow || position == themesRow) return TYPE_TEXT;
            return TYPE_INFO_PRIVACY;
        }
    }
}
