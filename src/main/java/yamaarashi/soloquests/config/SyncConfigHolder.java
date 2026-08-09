package yamaarashi.soloquests.config;

// 平台无关注入点：各平台入口启动时 set() 自己的实现（1.21.1 迁移时替换为 @ExpectPlatform）
public final class SyncConfigHolder {
    private static SyncConfig instance = () -> true; // 默认与配置默认值一致

    private SyncConfigHolder() {
    }

    public static void set(SyncConfig config) {
        instance = config;
    }

    public static SyncConfig get() {
        return instance;
    }
}
