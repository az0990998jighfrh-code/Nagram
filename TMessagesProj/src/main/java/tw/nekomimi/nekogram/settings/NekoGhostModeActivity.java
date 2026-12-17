/*
 * This is the source code of AyuGram for Android.
 *
 * We do not and cannot prevent the use of our code,
 * but be respectful and credit the original author.
 *
 * Copyright @Radolyn, 2023
 */

package tw.nekomimi.nekogram.settings;

import android.content.Context;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.*;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.*;

import java.util.Locale;

import tw.nekomimi.nekogram.NekoConfig;
import tw.nekomimi.nekogram.utils.AyuGhostUtils;

public class NekoGhostModeActivity extends BaseNekoSettingsActivity {
    // title
    private int GhostHeaderRow;
    private int GhostModeTitleRow;

    private int sendReadMessagePacketsRow;
    private int sendOnlinePacketsRow;
    private int sendUploadProgressRow;
    private int sendReadStoryPacketsRow;
    private int sendOfflineAfterOnlineRow;
    private int markReadAfterSendRow;
    private int privacyLockRow;

    private int ghostPresetsHeaderRow;
    private int ghostPresetLightRow;
    private int ghostPresetSilentRow;
    private int ghostPresetFullRow;
    private int ghostPresetInfoRow;

    private int ghostDividerRow;
    private int DrawerHeaderRow;
    private int showGhostToggleInDrawerRow;
    private boolean ghostModeMenuExpanded;

    @Override
    protected void updateRows() {
        super.updateRows();

        GhostHeaderRow = addRow();
        GhostModeTitleRow = addRow();
        if (ghostModeMenuExpanded) {
            sendReadMessagePacketsRow = addRow();
            sendOnlinePacketsRow = addRow();
            sendUploadProgressRow = addRow();
            sendReadStoryPacketsRow = addRow();
            sendOfflineAfterOnlineRow = addRow();
        } else {
            sendReadMessagePacketsRow = -1;
            sendOnlinePacketsRow = -1;
            sendUploadProgressRow = -1;
            sendReadStoryPacketsRow = -1;
            sendOfflineAfterOnlineRow = -1;
        }
        markReadAfterSendRow = addRow();
        privacyLockRow = addRow();
        ghostPresetsHeaderRow = addRow();
        ghostPresetLightRow = addRow();
        ghostPresetSilentRow = addRow();
        ghostPresetFullRow = addRow();
        ghostPresetInfoRow = addRow();
        ghostDividerRow = addRow();
        DrawerHeaderRow = addRow();
        showGhostToggleInDrawerRow = addRow();
    }

    @Override
    public boolean onFragmentCreate() {
        // todo: register `MESSAGES_DELETED_NOTIFICATION` on all notification centers, not only on the current account
        super.onFragmentCreate();
        return true;
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
    }

    private void updateGhostViews() {
        var isActive = NekoConfig.isGhostModeActive();

        notifyRow(GhostModeTitleRow, PARTIAL);
        notifyRow(sendReadMessagePacketsRow, !isActive);
        notifyRow(sendOnlinePacketsRow, !isActive);
        notifyRow(sendUploadProgressRow, !isActive);
        notifyRow(sendReadStoryPacketsRow, !isActive);
        notifyRow(sendOfflineAfterOnlineRow, isActive);
        notifyRow(ghostPresetLightRow);
        notifyRow(ghostPresetSilentRow);
        notifyRow(ghostPresetFullRow);

        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
    }

    private void notifyRow(int row) {
        if (row >= 0) {
            listAdapter.notifyItemChanged(row);
        }
    }

    private void notifyRow(int row, Object payload) {
        if (row >= 0) {
            listAdapter.notifyItemChanged(row, payload);
        }
    }


    @Override
    protected void onItemClick(View view, int position, float x, float y) {
        if (position == GhostModeTitleRow) {
            ghostModeMenuExpanded ^= true;
            updateRows();
            listAdapter.notifyItemChanged(GhostModeTitleRow, PARTIAL);
            if (ghostModeMenuExpanded) {
                listAdapter.notifyItemRangeInserted(GhostModeTitleRow + 1, 5);
            } else {
                listAdapter.notifyItemRangeRemoved(GhostModeTitleRow + 1, 5);
            }
        } else if (position == sendReadMessagePacketsRow) {
            NekoConfig.putBoolean("sendReadMessagePackets", NekoConfig.sendReadMessagePackets ^= true);
            ((CheckBoxCell) view).setChecked(NekoConfig.sendReadMessagePackets, true);
            AyuGhostUtils.setAllowReadPacket(false, -1);
            updateGhostViews();
        } else if (position == sendOnlinePacketsRow) {
            NekoConfig.putBoolean("sendOnlinePackets", NekoConfig.sendOnlinePackets ^= true);
            ((CheckBoxCell) view).setChecked(NekoConfig.sendOnlinePackets, true);
            updateGhostViews();
        } else if (position == sendUploadProgressRow) {
            NekoConfig.putBoolean("sendUploadProgress", NekoConfig.sendUploadProgress ^= true);
            ((CheckBoxCell) view).setChecked(NekoConfig.sendUploadProgress, true);
            updateGhostViews();
        } else if (position == sendReadStoryPacketsRow) {
            NekoConfig.putBoolean("sendReadStoryPackets", NekoConfig.sendReadStoryPackets ^= true);
            ((CheckBoxCell) view).setChecked(NekoConfig.sendReadStoryPackets, true);
            updateGhostViews();
        } else if (position == sendOfflineAfterOnlineRow) {
            NekoConfig.putBoolean("sendOfflineAfterOnline", NekoConfig.sendOfflineAfterOnline ^= true);
            ((CheckBoxCell) view).setChecked(NekoConfig.sendOfflineAfterOnline, true);
            updateGhostViews();
        } else if (position == markReadAfterSendRow) {
            NekoConfig.putBoolean("markReadAfterSend", NekoConfig.markReadAfterSend ^= true);
            ((TextCheckCell) view).setChecked(NekoConfig.markReadAfterSend);
            AyuGhostUtils.setAllowReadPacket(false, -1);
        } else if (position == privacyLockRow) {
            showPrivacyLockDialog();
        } else if (position == ghostPresetLightRow) {
            applyGhostPreset(NekoConfig.GHOST_PRESET_LIGHT, R.string.GhostPresetLight);
        } else if (position == ghostPresetSilentRow) {
            applyGhostPreset(NekoConfig.GHOST_PRESET_SILENT, R.string.GhostPresetSilent);
        } else if (position == ghostPresetFullRow) {
            applyGhostPreset(NekoConfig.GHOST_PRESET_FULL, R.string.GhostPresetFull);
        } else if (position == showGhostToggleInDrawerRow) {
            NekoConfig.putBoolean("showGhostToggleInDrawer", NekoConfig.showGhostToggleInDrawer ^= true);
            ((TextCheckCell) view).setChecked(NekoConfig.showGhostToggleInDrawer);

            NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
        }
    }

    private void applyGhostPreset(int preset, int titleRes) {
        NekoConfig.applyGhostPreset(preset);
        updateGhostViews();
        Toast.makeText(getParentActivity(), LocaleController.getString(R.string.GhostPresetApplied) + ": " + LocaleController.getString(titleRes), Toast.LENGTH_SHORT).show();
    }

    private void showPrivacyLockDialog() {
        if (getParentActivity() == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.GhostPrivacyLock));
        builder.setMessage(LocaleController.getString(R.string.GhostPrivacyLockAbout));
        builder.setPositiveButton(LocaleController.getString(R.string.GhostPrivacyLockEnable), (dialog, which) -> applyServerPrivacyLock());
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        builder.show();
    }

    private void applyServerPrivacyLock() {
        TL_account.setPrivacy req = new TL_account.setPrivacy();
        req.key = new TLRPC.TL_inputPrivacyKeyStatusTimestamp();
        req.rules.add(new TLRPC.TL_inputPrivacyValueDisallowAll());
        ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (getParentActivity() == null) {
                return;
            }
            if (error == null && response instanceof TL_account.privacyRules) {
                TL_account.privacyRules privacyRules = (TL_account.privacyRules) response;
                MessagesController.getInstance(currentAccount).putUsers(privacyRules.users, false);
                MessagesController.getInstance(currentAccount).putChats(privacyRules.chats, false);
                ContactsController.getInstance(currentAccount).setPrivacyRules(privacyRules.rules, ContactsController.PRIVACY_RULES_TYPE_LASTSEEN);
                Toast.makeText(getParentActivity(), LocaleController.getString(R.string.GhostPrivacyLockDone), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getParentActivity(), LocaleController.getString(R.string.GhostPrivacyLockFailed), Toast.LENGTH_SHORT).show();
            }
        }), ConnectionsManager.RequestFlagFailOnServerErrors);
    }

    @Override
    protected String getActionBarTitle() {
        return LocaleController.getString(R.string.GhostMode);
    }

    @Override
    protected BaseListAdapter createAdapter(Context context) {
        return new ListAdapter(context);
    }

    private int getGhostModeSelectedCount() {
        int count = 0;
        if (!NekoConfig.sendReadMessagePackets) count++;
        if (!NekoConfig.sendOnlinePackets) count++;
        if (!NekoConfig.sendUploadProgress) count++;
        if (!NekoConfig.sendReadStoryPackets) count++;
        if (NekoConfig.sendOfflineAfterOnline) count++;
        return count;
    }

    private class ListAdapter extends BaseListAdapter {

        public ListAdapter(Context context) {
            super(context);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position, boolean payload, boolean divider) {
            switch (holder.getItemViewType()) {
                case TYPE_SHADOW:
                    holder.itemView.setBackground(Theme.getThemedDrawable(mContext, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
                    break;
                case TYPE_HEADER:
                    HeaderCell headerCell = (HeaderCell) holder.itemView;
                    if (position == GhostHeaderRow) {
                        headerCell.setText(LocaleController.getString(R.string.GhostElements));
                    }
                    if (position == DrawerHeaderRow) {
                        headerCell.setText(LocaleController.getString(R.string.DrawerElements));
                    }
                    if (position == ghostPresetsHeaderRow) {
                        headerCell.setText(LocaleController.getString(R.string.GhostPresets));
                    }
                    break;
                case TYPE_SETTINGS:
                    TextSettingsCell textSettingsCell = (TextSettingsCell) holder.itemView;
                    if (position == ghostPresetLightRow) {
                        textSettingsCell.setTextAndValue(LocaleController.getString(R.string.GhostPresetLight), LocaleController.getString(R.string.GhostPresetLightValue), divider);
                    } else if (position == ghostPresetSilentRow) {
                        textSettingsCell.setTextAndValue(LocaleController.getString(R.string.GhostPresetSilent), LocaleController.getString(R.string.GhostPresetSilentValue), divider);
                    } else if (position == ghostPresetFullRow) {
                        textSettingsCell.setTextAndValue(LocaleController.getString(R.string.GhostPresetFull), LocaleController.getString(R.string.GhostPresetFullValue), divider);
                    } else if (position == privacyLockRow) {
                        textSettingsCell.setTextAndValue(LocaleController.getString(R.string.GhostPrivacyLock), LocaleController.getString(R.string.GhostPrivacyLockValue), divider);
                    }
                    break;
                case TYPE_INFO_PRIVACY:
                    if (position == ghostPresetInfoRow) {
                        ((TextInfoPrivacyCell) holder.itemView).setText(LocaleController.getString(R.string.GhostPresetInfo));
                    }
                    break;
                case TYPE_CHECK:
                    TextCheckCell textCheckCell = (TextCheckCell) holder.itemView;
                    textCheckCell.setEnabled(true, null);
                    if (position == markReadAfterSendRow) {
                        textCheckCell.setTextAndCheck(LocaleController.getString(R.string.MarkReadAfterAction), NekoConfig.markReadAfterSend, divider);
                    } else if (position == showGhostToggleInDrawerRow) {
                        textCheckCell.setTextAndCheck(LocaleController.getString(R.string.GhostMode), NekoConfig.showGhostToggleInDrawer, divider);
                    }
                    break;
                case TYPE_CHECK2:
                    TextCheckCell2 textCheckCell2 = (TextCheckCell2) holder.itemView;
                    if (position == GhostModeTitleRow) {
                        int selectedCount = getGhostModeSelectedCount();
                        textCheckCell2.setTextAndCheck(LocaleController.getString(R.string.GhostMode), NekoConfig.isGhostModeActive(), divider, true);
                        textCheckCell2.setCollapseArrow(String.format(Locale.US, "%d/5", selectedCount), !ghostModeMenuExpanded, () -> {
                            NekoConfig.toggleGhostMode();
                            updateGhostViews();
                        });
                    }
                    textCheckCell2.getCheckBox().setColors(Theme.key_switchTrack, Theme.key_switchTrackChecked, Theme.key_windowBackgroundWhite, Theme.key_windowBackgroundWhite);
                    textCheckCell2.getCheckBox().setDrawIconType(0);
                    break;
                case TYPE_CHECKBOX2:
                    CheckBoxCell checkBoxCell = (CheckBoxCell) holder.itemView;
                    if (position == sendReadMessagePacketsRow) {
                        checkBoxCell.setText(LocaleController.getString(R.string.DontReadMessages), "", !NekoConfig.sendReadMessagePackets, divider, true);
                    } else if (position == sendOnlinePacketsRow) {
                        checkBoxCell.setText(LocaleController.getString(R.string.DontSendOnlinePackets), "", !NekoConfig.sendOnlinePackets, divider, true);
                    } else if (position == sendUploadProgressRow) {
                        checkBoxCell.setText(LocaleController.getString(R.string.DontSendUploadProgress), "", !NekoConfig.sendUploadProgress, divider, true);
                    } else if (position == sendReadStoryPacketsRow) {
                        checkBoxCell.setText(LocaleController.getString(R.string.DontReadStories), "", !NekoConfig.sendReadStoryPackets, divider, true);
                    } else if (position == sendOfflineAfterOnlineRow) {
                        checkBoxCell.setText(LocaleController.getString(R.string.SendOfflinePacketAfterOnline), "", NekoConfig.sendOfflineAfterOnline, divider, true);
                    }
                    checkBoxCell.setPad(1);
                    break;
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (position == ghostDividerRow) {
                return TYPE_SHADOW;
            }
            if (position == GhostHeaderRow || position == DrawerHeaderRow || position == ghostPresetsHeaderRow) {
                return TYPE_HEADER;
            }
            if (position == GhostModeTitleRow) {
                return TYPE_CHECK2;
            }
            if (position == ghostPresetLightRow || position == ghostPresetSilentRow || position == ghostPresetFullRow || position == privacyLockRow) {
                return TYPE_SETTINGS;
            }
            if (position == ghostPresetInfoRow) {
                return TYPE_INFO_PRIVACY;
            }
            if (position >= sendReadMessagePacketsRow && position <= sendOfflineAfterOnlineRow) {
                return TYPE_CHECKBOX2;
            }
            if (position == markReadAfterSendRow || position == showGhostToggleInDrawerRow) {
                return TYPE_CHECK;
            }
            return super.getItemViewType(position);
        }
    }
}
