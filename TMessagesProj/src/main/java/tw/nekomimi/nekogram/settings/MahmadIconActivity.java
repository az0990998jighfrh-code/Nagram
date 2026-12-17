package tw.nekomimi.nekogram.settings;

import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;

public class MahmadIconActivity extends BaseNekoSettingsActivity {

    private int headerRow;
    private int iconsRow;
    private int infoRow;

    @Override
    protected void updateRows() {
        super.updateRows();
        headerRow = addRow("header");
        iconsRow = addRow("icons");
        infoRow = addRow("info");
    }

    @Override
    protected void onItemClick(View view, int position, float x, float y) {
    }

    @Override
    protected String getActionBarTitle() {
        return LocaleController.getString(R.string.MahmadIcons);
    }

    @Override
    protected String getKey() {
        return "icons";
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
                case TYPE_HEADER:
                    ((HeaderCell) holder.itemView).setText(LocaleController.getString(R.string.MahmadLookTitle));
                    break;
                case TYPE_INFO_PRIVACY:
                    ((TextInfoPrivacyCell) holder.itemView).setText(LocaleController.getString(R.string.MahmadIconsInfo));
                    break;
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (position == headerRow) {
                return TYPE_HEADER;
            } else if (position == iconsRow) {
                return TYPE_ICON_SELECTOR;
            }
            return TYPE_INFO_PRIVACY;
        }
    }
}
