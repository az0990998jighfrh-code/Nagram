package tw.nekomimi.nekogram.settings;

import android.content.Context;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.FileLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.CacheControlActivity;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.TextCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Cells.TextSettingsCell;

import xyz.nextalone.nagram.NaConfig;

public class MahmadMediaToolsActivity extends BaseNekoSettingsActivity {

    private int headerRow;
    private int keepDeletedMediaRow;
    private int keepDeletedStoriesRow;
    private int cacheRow;
    private int clearRecentRow;
    private int infoRow;

    @Override
    protected void updateRows() {
        super.updateRows();
        headerRow = addRow("header");
        keepDeletedMediaRow = addRow("keepDeletedMedia");
        keepDeletedStoriesRow = addRow("keepDeletedStories");
        cacheRow = addRow("cache");
        clearRecentRow = addRow("clearRecent");
        infoRow = addRow("info");
    }

    @Override
    protected void onItemClick(View view, int position, float x, float y) {
        if (position == keepDeletedMediaRow) {
            boolean value = !NaConfig.INSTANCE.getKeepDeletedMedia().Bool();
            NaConfig.INSTANCE.getKeepDeletedMedia().setConfigBool(value);
            ((TextCheckCell) view).setChecked(value);
        } else if (position == keepDeletedStoriesRow) {
            boolean value = !NaConfig.INSTANCE.getKeepDeletedStories().Bool();
            NaConfig.INSTANCE.getKeepDeletedStories().setConfigBool(value);
            ((TextCheckCell) view).setChecked(value);
        } else if (position == cacheRow) {
            presentFragment(new CacheControlActivity());
        } else if (position == clearRecentRow) {
            FileLoader.getInstance(UserConfig.selectedAccount).clearRecentDownloadedFiles();
            Toast.makeText(getParentActivity(), LocaleController.getString(R.string.MahmadMediaCleared), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected String getActionBarTitle() {
        return LocaleController.getString(R.string.MahmadMediaTools);
    }

    @Override
    protected String getKey() {
        return "mediaTools";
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
                    ((HeaderCell) holder.itemView).setText(LocaleController.getString(R.string.MahmadMediaToolsTitle));
                    break;
                }
                case TYPE_CHECK: {
                    TextCheckCell cell = (TextCheckCell) holder.itemView;
                    if (position == keepDeletedMediaRow) {
                        cell.setTextAndCheck(LocaleController.getString(R.string.KeepDeletedMedia), NaConfig.INSTANCE.getKeepDeletedMedia().Bool(), divider);
                    } else if (position == keepDeletedStoriesRow) {
                        cell.setTextAndCheck(LocaleController.getString(R.string.KeepDeletedStories), NaConfig.INSTANCE.getKeepDeletedStories().Bool(), divider);
                    }
                    break;
                }
                case TYPE_SETTINGS: {
                    TextSettingsCell cell = (TextSettingsCell) holder.itemView;
                    if (position == cacheRow) {
                        cell.setTextAndValue(LocaleController.getString(R.string.MahmadMediaCache), "", divider);
                    }
                    break;
                }
                case TYPE_TEXT: {
                    TextCell cell = (TextCell) holder.itemView;
                    if (position == clearRecentRow) {
                        cell.setTextAndIcon(LocaleController.getString(R.string.MahmadMediaClearRecent), R.drawable.msg_delete, divider);
                    }
                    break;
                }
                case TYPE_INFO_PRIVACY: {
                    ((TextInfoPrivacyCell) holder.itemView).setText(LocaleController.getString(R.string.MahmadMediaToolsInfo));
                    break;
                }
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (position == headerRow) return TYPE_HEADER;
            if (position == keepDeletedMediaRow || position == keepDeletedStoriesRow) return TYPE_CHECK;
            if (position == cacheRow) return TYPE_SETTINGS;
            if (position == clearRecentRow) return TYPE_TEXT;
            return TYPE_INFO_PRIVACY;
        }
    }
}
