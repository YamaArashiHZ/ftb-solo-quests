package yamaarashi.soloquests.client;

import java.util.HashSet;
import java.util.Set;

public class TeamSyncClientCache {
    private static final Set<Long> TEAM_COMPLETED = new HashSet<>();
    private static boolean inParty = false;

    public static void update(Set<Long> completed, boolean party) {
        TEAM_COMPLETED.clear();
        TEAM_COMPLETED.addAll(completed);
        inParty = party;
    }

    public static boolean isTeamCompleted(long questId) {
        return TEAM_COMPLETED.contains(questId);
    }

    public static boolean isInParty() {
        return inParty;
    }
}