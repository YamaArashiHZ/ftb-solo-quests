package yamaarashi.soloquests.migration;

import dev.ftb.mods.ftblibrary.snbt.SNBTCompoundTag;

public class MergeRules {
    private MergeRules() {
    }

    // 合并两个 long map（进度取最大 / 时间戳取最早），返回合并结果，不修改入参
    public static SNBTCompoundTag mergeLongMap(SNBTCompoundTag member, SNBTCompoundTag party, String key, boolean takeMax) {
        SNBTCompoundTag result = member.contains(key)
                ? (SNBTCompoundTag) member.getCompound(key).copy()
                : new SNBTCompoundTag();
        SNBTCompoundTag partyMap = party.getCompound(key);
        for (String k : partyMap.getAllKeys()) {
            long partyVal = partyMap.getLong(k);
            if (!result.contains(k) || (takeMax ? partyVal > result.getLong(k) : partyVal < result.getLong(k))) {
                result.putLong(k, partyVal);
            }
        }
        return result;
    }

    // claimed_rewards：只保留 key 以 memberKey 开头的条目
    public static SNBTCompoundTag filterClaims(SNBTCompoundTag source, String memberKey) {
        SNBTCompoundTag result = new SNBTCompoundTag();
        SNBTCompoundTag claims = source.getCompound("claimed_rewards");
        for (String key : claims.getAllKeys()) {
            if (key.startsWith(memberKey)) {
                result.putLong(key, claims.getLong(key));
            }
        }
        return result;
    }

    // player_data：只保留 key 等于 memberKey 的条目
    public static SNBTCompoundTag filterPlayerData(SNBTCompoundTag source, String memberKey) {
        SNBTCompoundTag result = new SNBTCompoundTag();
        SNBTCompoundTag data = source.getCompound("player_data");
        for (String key : data.getAllKeys()) {
            if (key.equals(memberKey)) {
                result.put(key, data.get(key));
            }
        }
        return result;
    }
}
