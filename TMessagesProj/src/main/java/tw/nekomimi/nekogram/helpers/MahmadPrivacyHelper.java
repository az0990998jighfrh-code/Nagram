package tw.nekomimi.nekogram.helpers;

import android.util.SparseArray;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;

import tw.nekomimi.nekogram.NekoConfig;

/**
 * Server-side privacy lock for Mahmad Paydar.
 *
 * Replaces the Last Seen & Online privacy rules with a single DisallowAll rule.
 * This removes every exception (including AllowPremium) and guarantees that
 * Telegram Premium users cannot see the account's online or last seen state.
 */
public final class MahmadPrivacyHelper {

    private static final long ENFORCE_INTERVAL_MS = 30 * 60 * 1000L;
    private static final SparseArray<Long> lastEnforced = new SparseArray<>();

    private MahmadPrivacyHelper() {
    }

    public static void enforceGhostPrivacy(int account, boolean force) {
        if (!NekoConfig.ghostPrivacyLock.Bool()) {
            return;
        }
        if (account < 0 || account >= UserConfig.MAX_ACCOUNT_COUNT) {
            return;
        }
        if (!UserConfig.getInstance(account).isClientActivated()) {
            return;
        }

        long now = System.currentTimeMillis();
        Long last = lastEnforced.get(account);
        if (!force && last != null && now - last < ENFORCE_INTERVAL_MS) {
            return;
        }
        lastEnforced.put(account, now);

        TL_account.setPrivacy req = new TL_account.setPrivacy();
        req.key = new TLRPC.TL_inputPrivacyKeyStatusTimestamp();
        req.rules.add(new TLRPC.TL_inputPrivacyValueDisallowAll());

        ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null && response instanceof TL_account.privacyRules) {
                TL_account.privacyRules privacyRules = (TL_account.privacyRules) response;
                MessagesController.getInstance(account).putUsers(privacyRules.users, false);
                MessagesController.getInstance(account).putChats(privacyRules.chats, false);
                ContactsController.getInstance(account).setPrivacyRules(privacyRules.rules, ContactsController.PRIVACY_RULES_TYPE_LASTSEEN);
                NotificationCenter.getInstance(account).postNotificationName(NotificationCenter.privacyRulesUpdated);
                lastEnforced.put(account, System.currentTimeMillis());
                if (force) {
                    Toast.makeText(ApplicationLoader.applicationContext, LocaleController.getString(R.string.GhostPrivacyLockDone), Toast.LENGTH_SHORT).show();
                }
            } else if (force) {
                Toast.makeText(ApplicationLoader.applicationContext, LocaleController.getString(R.string.GhostPrivacyLockFailed), Toast.LENGTH_SHORT).show();
            }
            if (error != null) {
                lastEnforced.remove(account);
            }
        }), ConnectionsManager.RequestFlagFailOnServerErrors);
    }
}
