package tw.nekomimi.nekogram.settings;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import org.json.JSONException;
import org.json.JSONObject;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Cells.CheckBoxCell;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.TextCell;
import org.telegram.ui.Cells.TextSettingsCell;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.DocumentSelectActivity;
import org.telegram.ui.ThemeActivity;
import tw.nekomimi.nekogram.settings.cell.MahmadQuickPanelCell;

import java.io.File;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import kotlin.Unit;
import kotlin.text.StringsKt;
import tw.nekomimi.nekogram.DatacenterActivity;
import tw.nekomimi.nekogram.NekoConfig;
import tw.nekomimi.nekogram.helpers.AppRestartHelper;
import tw.nekomimi.nekogram.helpers.CloudSettingsHelper;
import tw.nekomimi.nekogram.helpers.PasscodeHelper;
import tw.nekomimi.nekogram.ui.BottomBuilder;
import tw.nekomimi.nekogram.utils.AlertUtil;
import tw.nekomimi.nekogram.utils.EnvUtil;
import tw.nekomimi.nekogram.utils.FileUtil;
import tw.nekomimi.nekogram.utils.GsonUtil;
import tw.nekomimi.nekogram.utils.ShareUtil;
import xyz.nextalone.nagram.NkmrConfig;
import xyz.nextalone.nagram.helper.BackupFileHelper;
import xyz.nextalone.nagram.network.NetworkLogActivity;

public class NekoSettingsActivity extends BaseNekoSettingsActivity {

    private static final Set<String> EXCLUDED_NKMR_CONFIG_KEYS = new HashSet<>(Arrays.asList(
            "ExtendedFeatureUnlockedToken",
            "ShowHiddenFeature"
    ));

    private int quickPanelRow;
    private int categoriesRow;
    private int generalRow;
    private int accountRow;
    private int chatRow;
    private int lookRow;
    private int themeBuilderRow;
    private int mediaToolsRow;
    private int passcodeRow;
    private int experimentRow;
    private int debugRow;
    private int categories2Row;

    private int aboutRow;
    private int sourceCodeRow;
    private int datacenterRow;
    private int networkLogRow;
    private int about2Row;

    private int settingsRow;
    private int importSettingsRow;
    private int exportSettingsRow;
    private int resetSettingsRow;
    private int settings2Row;

    @Override
    public View createView(Context context) {
        View fragmentView = super.createView(context);

        var syncItem = simpleActionBar.createMenu().addItem(0, R.drawable.cloud_sync);
        syncItem.setContentDescription(LocaleController.getString(R.string.CloudConfig));
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == 0) {
                    CloudSettingsHelper.getInstance().showDialog(NekoSettingsActivity.this);
                }
            }
        });

        return fragmentView;
    }

    @Override
    protected void onItemClick(View view, int position, float x, float y) {
        if (position == generalRow) {
            presentFragment(new NekoGeneralSettingsActivity());
        } else if (position == accountRow) {
            presentFragment(new NekoAccountSettingsActivity());
        } else if (position == chatRow) {
            presentFragment(new NekoChatSettingsActivity());
        } else if (position == lookRow) {
            presentFragment(new MahmadIconActivity());
        } else if (position == themeBuilderRow) {
            presentFragment(new MahmadThemeBuilderActivity());
        } else if (position == mediaToolsRow) {
            presentFragment(new MahmadMediaToolsActivity());
        } else if (position == passcodeRow) {
            presentFragment(new NekoPasscodeSettingsActivity());
        } else if (position == experimentRow) {
            presentFragment(new NekoExperimentalSettingsActivity());
        } else if (position == debugRow) {
            presentFragment(new NekoDebugSettingsActivity());
        } else if (position == sourceCodeRow) {
            Browser.openUrl(getParentActivity(), "https://github.com/az0990998jighfrh-code/MahmadPaydar");
        } else if (position == datacenterRow) {
            presentFragment(new DatacenterActivity(0));
        } else if (position == networkLogRow) {
            presentFragment(new NetworkLogActivity());
        }  else if (position == importSettingsRow) {
            DocumentSelectActivity activity = getDocumentSelectActivity(getParentActivity());
            presentFragment(activity);
        } else if (position == resetSettingsRow) {
            AlertUtil.showConfirm(getParentActivity(),
                    LocaleController.getString(R.string.ResetSettingsAlert),
                    R.drawable.msg_reset,
                    LocaleController.getString(R.string.Reset),
                    true,
                    () -> {
                        ApplicationLoader.applicationContext.getSharedPreferences("nekocloud", Activity.MODE_PRIVATE).edit().clear().commit();
                        ApplicationLoader.applicationContext.getSharedPreferences("nekox_config", Activity.MODE_PRIVATE).edit().clear().commit();
                        NkmrConfig.clear();
                        AppRestartHelper.triggerRebirth();
                    });
        } else if (position == exportSettingsRow) {
            backupSettings();
        }
    }

    @Override
    protected BaseListAdapter createAdapter(Context context) {
        return new ListAdapter(context);
    }

    @Override
    protected String getActionBarTitle() {
        return LocaleController.getString(R.string.N_Config);
    }

    @Override
    protected String getKey() {
        return "about";
    }

    @Override
    protected void updateRows() {
        super.updateRows();

        quickPanelRow = addRow("quickPanel");
        categoriesRow = addRow("categories");
        generalRow = addRow("general");
        accountRow = addRow("account");
        chatRow = addRow("chat");
        lookRow = addRow("look");
        themeBuilderRow = addRow("themeBuilder");
        mediaToolsRow = addRow("mediaTools");
        if (!PasscodeHelper.isSettingsHidden()) {
            passcodeRow = addRow("passcode");
        } else {
            passcodeRow = -1;
        }
        experimentRow = addRow("experiment");
        debugRow = addRow("debug");
        categories2Row = addRow();

        aboutRow = addRow("about");
        sourceCodeRow = addRow("sourceCode");
        datacenterRow = addRow("datacenter");
        networkLogRow = addRow("networkLog");
        about2Row = addRow();

        settingsRow = addRow("settings");
        importSettingsRow = addRow("importSettings");
        exportSettingsRow = addRow("exportSettings");
        resetSettingsRow = addRow("resetSettings");
        settings2Row = addRow();
    }

    private class ListAdapter extends BaseListAdapter {

        public ListAdapter(Context context) {
            super(context);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position, boolean partial, boolean divider) {
            switch (holder.getItemViewType()) {
                case TYPE_SETTINGS: {
                    TextSettingsCell textCell = (TextSettingsCell) holder.itemView;
                    if (position == sourceCodeRow) {
                        textCell.setText(LocaleController.getString(R.string.SourceCode), divider);
                    } else if (position == datacenterRow) {
                        textCell.setText(LocaleController.getString(R.string.DatacenterStatus), divider);
                    } else if (position == networkLogRow) {
                        textCell.setText(LocaleController.getString(R.string.NetworkLog), divider);
                    } else if (position == importSettingsRow) {
                        textCell.setText(LocaleController.getString(R.string.ImportSettings), divider);
                    } else if (position == exportSettingsRow) {
                        textCell.setText(LocaleController.getString(R.string.BackupSettings), divider);
                    } else if (position == resetSettingsRow) {
                        textCell.setText(LocaleController.getString(R.string.ResetSettings), divider);
                    }
                    break;
                }
                case TYPE_HEADER: {
                    HeaderCell headerCell = (HeaderCell) holder.itemView;
                    if (position == categoriesRow) {
                        headerCell.setText(LocaleController.getString(R.string.Categories));
                    } else if (position == aboutRow) {
                        headerCell.setText(LocaleController.getString(R.string.About));
                    } else if (position == settingsRow) {
                        headerCell.setText(LocaleController.getString(R.string.N_Config));
                    }
                    break;
                }
                case TYPE_QUICK_PANEL: {
                    MahmadQuickPanelCell quickPanelCell = (MahmadQuickPanelCell) holder.itemView;
                    quickPanelCell.setListener(new MahmadQuickPanelCell.Listener() {
                        @Override
                        public void onOpenThemes() {
                            presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                        }

                        @Override
                        public void onOpenIcons() {
                            presentFragment(new MahmadIconActivity());
                        }

                        @Override
                        public void onOpenSavedMessages() {
                            presentFragment(ChatActivity.of(UserConfig.getInstance(currentAccount).getClientUserId()));
                        }

                        @Override
                        public void onOpenPasscode() {
                            presentFragment(new NekoPasscodeSettingsActivity());
                        }

                        @Override
                        public void onCustomize() {
                            showQuickPanelCustomizer();
                        }
                    });
                    quickPanelCell.updateStates();
                    break;
                }
                case TYPE_TEXT: {
                    TextCell textCell = (TextCell) holder.itemView;
                    if (position == generalRow) {
                        textCell.setTextAndIcon(LocaleController.getString(R.string.General), ContextCompat.getDrawable(mContext, R.drawable.mp_ic_general), divider);
                    } else if (position == accountRow) {
                        textCell.setTextAndIcon(LocaleController.getString(R.string.Account), ContextCompat.getDrawable(mContext, R.drawable.mp_ic_account), divider);
                    } else if (position == chatRow) {
                        textCell.setTextAndIcon(LocaleController.getString(R.string.Chat), ContextCompat.getDrawable(mContext, R.drawable.mp_ic_chat), divider);
                    } else if (position == lookRow) {
                        textCell.setTextAndIcon(LocaleController.getString(R.string.MahmadLookRow), ContextCompat.getDrawable(mContext, R.drawable.mp_ic_look), divider);
                    } else if (position == themeBuilderRow) {
                        textCell.setTextAndIcon(LocaleController.getString(R.string.MahmadThemeBuilder), ContextCompat.getDrawable(mContext, R.drawable.mp_ic_theme), divider);
                    } else if (position == mediaToolsRow) {
                        textCell.setTextAndIcon(LocaleController.getString(R.string.MahmadMediaRow), ContextCompat.getDrawable(mContext, R.drawable.mp_ic_media), divider);
                    } else if (position == passcodeRow) {
                        textCell.setTextAndIcon(LocaleController.getString(R.string.PasscodeNeko), ContextCompat.getDrawable(mContext, R.drawable.mp_ic_passcode), divider);
                    } else if (position == experimentRow) {
                        textCell.setTextAndIcon(LocaleController.getString(R.string.Experiment), ContextCompat.getDrawable(mContext, R.drawable.mp_ic_lab), divider);
                    } else if (position == debugRow) {
                        textCell.setTextAndIcon(LocaleController.getString(R.string.DebugMenu), ContextCompat.getDrawable(mContext, R.drawable.mp_ic_debug), divider);
                    }
                    break;
                }
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (position == quickPanelRow) {
                return TYPE_QUICK_PANEL;
            } else if (position == categories2Row || position == about2Row || position == settings2Row) {
                return TYPE_SHADOW;
            } else if (position == categoriesRow || position == aboutRow || position == settingsRow) {
                return TYPE_HEADER;
            } else if (position > categoriesRow && position < categories2Row) {
                return TYPE_TEXT;
            } else if (position >= sourceCodeRow && position < about2Row) {
                return TYPE_SETTINGS;
            } else if (position >= importSettingsRow && position < settings2Row) {
                return TYPE_SETTINGS;
            }
            return TYPE_SETTINGS;
        }
    }

    private void showQuickPanelCustomizer() {
        Activity parentActivity = getParentActivity();
        if (parentActivity == null) {
            return;
        }
        final String[] ids = new String[]{"antiDelete", "ghost", "themes", "icons", "saved", "passcode"};
        final int[] labelRes = new int[]{
                R.string.QuickAntiDelete,
                R.string.QuickGhost,
                R.string.QuickThemes,
                R.string.QuickIcons,
                R.string.QuickSaved,
                R.string.QuickLock
        };
        final String[] labels = new String[ids.length];
        final boolean[] checked = new boolean[ids.length];
        String current = NekoConfig.quickPanelActions.String();
        if (current == null) current = "";
        for (int i = 0; i < ids.length; i++) {
            labels[i] = LocaleController.getString(labelRes[i]);
            for (String token : current.split(",")) {
                if (ids[i].equals(token.trim())) {
                    checked[i] = true;
                    break;
                }
            }
        }
        LinearLayout choices = new LinearLayout(parentActivity);
        choices.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < ids.length; i++) {
            final int index = i;
            CheckBoxCell cell = new CheckBoxCell(parentActivity, CheckBoxCell.TYPE_CHECK_BOX_DEFAULT);
            cell.setText(labels[i], "", checked[i], i < ids.length - 1);
            cell.setOnClickListener(v -> {
                checked[index] = !checked[index];
                cell.setChecked(checked[index], true);
            });
            choices.addView(cell, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(parentActivity);
        builder.setTitle(LocaleController.getString(R.string.QuickCustomizeTitle));
        builder.setView(choices);
        builder.setPositiveButton(LocaleController.getString(R.string.Save), (dialog, which) -> {
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < ids.length; i++) {
                if (!checked[i]) continue;
                if (result.length() > 0) result.append(',');
                result.append(ids[i]);
            }
            if (result.length() == 0) {
                Toast.makeText(parentActivity, LocaleController.getString(R.string.QuickPanelMinOne), Toast.LENGTH_SHORT).show();
                return;
            }
            NekoConfig.quickPanelActions.setConfigString(result.toString());
            if (listAdapter != null) {
                listAdapter.notifyDataSetChanged();
            }
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        builder.show();
    }

    private void backupSettings() {
        Activity parentActivity = getParentActivity();
        if (parentActivity == null) {
            return;
        }
        BottomBuilder builder = new BottomBuilder(parentActivity);
        builder.addTitle(LocaleController.getString(R.string.BackupSettings), true);

        CheckBoxCell backupThemeCell = builder.addCheckBoxItem(
                LocaleController.getString(R.string.BackupThemeData),
                true,
                "",
                null
        );

        builder.addCancelButton();
        builder.addOkButton((it) -> {
            exportSettings(backupThemeCell.isChecked());
            return Unit.INSTANCE;
        });

        builder.show();
    }

    private void exportSettings(boolean backupThemeData) {
        try {
            DateFormat formatter = DateFormat.getDateTimeInstance();
            File cacheFile = new File(EnvUtil.getShareCachePath(), formatter.format(new Date()) + BackupFileHelper.SETTINGS_SUFFIX);
            FileUtil.writeUtf8String(backupSettingsJson(4, backupThemeData), cacheFile);
            ShareUtil.shareFile(getParentActivity(), cacheFile);
        } catch (JSONException e) {
            AlertUtil.showSimpleAlert(getParentActivity(), e);
        }
    }

    public static String backupSettingsJson() throws JSONException {
        return backupSettingsJson(4, true);
    }

    public static String backupSettingsJson(int indentSpaces) throws JSONException {
        return backupSettingsJson(indentSpaces, true);
    }

    public static String backupSettingsJson(int indentSpaces, boolean backupThemeData) throws JSONException {

        JSONObject configJson = new JSONObject();

        ArrayList<String> userconfig = new ArrayList<>();
        userconfig.add("saveIncomingPhotos");
        userconfig.add("passcodeHash");
        userconfig.add("passcodeType");
        userconfig.add("passcodeHash");
        userconfig.add("autoLockIn");
        userconfig.add("useFingerprint");
        spToJSON("userconfing", configJson, userconfig::contains);

        ArrayList<String> mainconfig = new ArrayList<>();
        mainconfig.add("saveToGallery");
        mainconfig.add("autoplayGifs");
        mainconfig.add("autoplayVideo");
        mainconfig.add("mapPreviewType");
        mainconfig.add("raiseToSpeak");
        mainconfig.add("customTabs");
        mainconfig.add("directShare");
        mainconfig.add("shuffleMusic");
        mainconfig.add("playOrderReversed");
        mainconfig.add("inappCamera");
        mainconfig.add("repeatMode");
        mainconfig.add("fontSize");
        mainconfig.add("bubbleRadius");
        mainconfig.add("ivFontSize");
        mainconfig.add("allowBigEmoji");
        mainconfig.add("streamMedia");
        mainconfig.add("saveStreamMedia");
        mainconfig.add("smoothKeyboard");
        mainconfig.add("pauseMusicOnRecord");
        mainconfig.add("streamAllVideo");
        mainconfig.add("streamMkv");
        mainconfig.add("suggestStickers");
        mainconfig.add("sortContactsByName");
        mainconfig.add("sortFilesByName");
        mainconfig.add("noSoundHintShowed");
        mainconfig.add("directShareHash");
        mainconfig.add("useThreeLinesLayout");
        mainconfig.add("archiveHidden");
        mainconfig.add("distanceSystemType");
        mainconfig.add("loopStickers");
        mainconfig.add("keepMedia");
        mainconfig.add("noStatusBar");
        mainconfig.add("lastKeepMediaCheckTime");
        mainconfig.add("searchMessagesAsListHintShows");
        mainconfig.add("searchMessagesAsListUsed");
        mainconfig.add("stickersReorderingHintUsed");
        mainconfig.add("textSelectionHintShows");
        mainconfig.add("scheduledOrNoSoundHintShows");
        mainconfig.add("lockRecordAudioVideoHint");
        mainconfig.add("disableVoiceAudioEffects");
        mainconfig.add("chatSwipeAction");

        if (backupThemeData) {
            mainconfig.add("theme");
            mainconfig.add("selectedAutoNightType");
            mainconfig.add("autoNightScheduleByLocation");
            mainconfig.add("autoNightBrighnessThreshold");
            mainconfig.add("autoNightDayStartTime");
            mainconfig.add("autoNightDayEndTime");
            mainconfig.add("autoNightSunriseTime");
            mainconfig.add("autoNightCityName");
            mainconfig.add("autoNightSunsetTime");
            mainconfig.add("autoNightLocationLatitude3");
            mainconfig.add("autoNightLocationLongitude3");
            mainconfig.add("autoNightLastSunCheckDay");
        }

        mainconfig.add("lang_code");

        spToJSON("mainconfig", configJson, mainconfig::contains);
        if (backupThemeData) {
            spToJSON("themeconfig", configJson, null);
        }

        spToJSON("nkmrcfg", configJson, key -> shouldTransferPreference("nkmrcfg", key));
        spToJSON("nekodialogconfig", configJson, null);

        return indentSpaces > 0 ? configJson.toString(indentSpaces) : configJson.toString();
    }

    private static void spToJSON(String sp, JSONObject object, Function<String, Boolean> filter) throws JSONException {
        SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences(sp, Activity.MODE_PRIVATE);
        JSONObject jsonConfig = new JSONObject();
        for (Map.Entry<String, ?> entry : preferences.getAll().entrySet()) {
            String key = entry.getKey();
            if (filter != null && !filter.apply(key)) continue;
            if (entry.getValue() instanceof Long) {
                key = key + "_long";
            } else if (entry.getValue() instanceof Float) {
                key = key + "_float";
            }
            jsonConfig.put(key, entry.getValue());
        }
        object.put(sp, jsonConfig);
    }

    private static boolean shouldTransferPreference(String preferencesName, String key) {
        return !"nkmrcfg".equals(preferencesName) || !EXCLUDED_NKMR_CONFIG_KEYS.contains(key);
    }

    private DocumentSelectActivity getDocumentSelectActivity(Activity parent) {
        DocumentSelectActivity fragment = new DocumentSelectActivity(false);
        fragment.setMaxSelectedFiles(1);
        fragment.setAllowPhoto(false);
        fragment.setDelegate(new DocumentSelectActivity.DocumentSelectActivityDelegate() {
            @Override
            public void didSelectFiles(DocumentSelectActivity activity, ArrayList<String> files, String caption, boolean notify, int scheduleDate) {
                activity.finishFragment();
                importSettings(parent, new File(files.get(0)));
            }

            @Override
            public void didSelectPhotos(ArrayList<SendMessagesHelper.SendingMediaInfo> photos, boolean notify, int scheduleDate) {
            }

            @Override
            public void startDocumentSelectActivity() {
            }
        });
        return fragment;
    }

    public static void importSettings(Context context, File settingsFile) {

        AlertUtil.showConfirm(context,
                LocaleController.getString(R.string.ImportSettingsAlert),
                R.drawable.baseline_security_24,
                LocaleController.getString(R.string.Import),
                true,
                () -> importSettingsConfirmed(context, settingsFile));

    }

    public static void importSettingsConfirmed(Context context, File settingsFile) {

        try {
            JsonObject configJson = GsonUtil.toJsonObject(FileUtil.readUtf8String(settingsFile));
            importSettings(configJson);

            AlertDialog restart = new AlertDialog(context, 0);
            restart.setTitle(LocaleController.getString(R.string.NekoX));
            restart.setMessage(LocaleController.getString(R.string.RestartAppToTakeEffect));
            restart.setPositiveButton(LocaleController.getString(R.string.OK), (__, ___) -> AppRestartHelper.triggerRebirth());
            restart.show();
        } catch (Exception e) {
            AlertUtil.showSimpleAlert(context, e);
        }

    }

    public static void importSettings(JsonObject configJson) throws JSONException {
        for (Map.Entry<String, JsonElement> element : configJson.entrySet()) {
            String preferencesName = element.getKey();
            SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences(preferencesName, Activity.MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();
            for (Map.Entry<String, JsonElement> config : ((JsonObject) element.getValue()).entrySet()) {
                String key = config.getKey();
                String preferenceKey = key;
                if (preferenceKey.endsWith("_long")) {
                    preferenceKey = StringsKt.substringBeforeLast(preferenceKey, "_long", preferenceKey);
                } else if (preferenceKey.endsWith("_float")) {
                    preferenceKey = StringsKt.substringBeforeLast(preferenceKey, "_float", preferenceKey);
                }
                if (!shouldTransferPreference(preferencesName, preferenceKey)) {
                    continue;
                }
                JsonPrimitive value = (JsonPrimitive) config.getValue();
                if (value.isBoolean()) {
                    editor.putBoolean(key, value.getAsBoolean());
                } else if (value.isNumber()) {
                    boolean isLong = false;
                    boolean isFloat = false;
                    if (key.endsWith("_long")) {
                        key = StringsKt.substringBeforeLast(key, "_long", key);
                        isLong = true;
                    } else if (key.endsWith("_float")) {
                        key = StringsKt.substringBeforeLast(key, "_float", key);
                        isFloat = true;
                    }
                    if (isLong) {
                        editor.putLong(key, value.getAsLong());
                    } else if (isFloat) {
                        editor.putFloat(key, value.getAsFloat());
                    } else {
                        editor.putInt(key, value.getAsInt());
                    }
                } else {
                    editor.putString(key, value.getAsString());
                }
            }
            editor.commit();
        }
        NkmrConfig.compact();
    }
}
