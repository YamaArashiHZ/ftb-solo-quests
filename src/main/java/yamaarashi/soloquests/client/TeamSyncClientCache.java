package yamaarashi.soloquests.client;

import java.util.HashSet;
import java.util.Set;

public class TeamSyncClientCache {
    private static final Set<Long> TEAM_COMPLETED = new HashSet<>();
    private static boolean inParty = false;
    private static boolean syncEnabled = false;

    public static void update(Set<Long> completed, boolean party, boolean enabled) {
        TEAM_COMPLETED.clear();
        TEAM_COMPLETED.addAll(completed);
        inParty = party;
        syncEnabled = enabled;
    }

    public static void updateSingle(long questId, boolean completed) {
        if (completed) {
            TEAM_COMPLETED.add(questId);
        } else {
            TEAM_COMPLETED.remove(questId);
        }
    }

    public static void reset() {
        TEAM_COMPLETED.clear();
        inParty = false;
        syncEnabled = false;
    }

    public static boolean isTeamCompleted(long questId) {
        return TEAM_COMPLETED.contains(questId);
    }

    public static boolean isInParty() {
        return inParty;
    }

    public static boolean isSyncEnabled() {
        return syncEnabled;
    }
}
