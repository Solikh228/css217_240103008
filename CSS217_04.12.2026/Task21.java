import java.util.*;

interface ConfigDataset {
    String getValue(String key);
    void setValue(String key, String val);
}

class HeavyConfigStore implements ConfigDataset {
    private Map<String, String> data;

    public HeavyConfigStore(Map<String, String> initialData) {
        this.data = new HashMap<>(initialData);
    }

    public HeavyConfigStore deepCopy() {
        System.out.println("[HeavyConfigStore] Cloning dataset in memory");
        return new HeavyConfigStore(this.data);
    }

    public String getValue(String key) {
        return data.get(key);
    }

    public void setValue(String key, String val) {
        data.put(key, val);
    }
}

class CopyOnWriteProxy implements ConfigDataset {
    private HeavyConfigStore store;
    private boolean isCopied = false;

    public CopyOnWriteProxy(HeavyConfigStore sharedStore) {
        this.store = sharedStore;
    }

    public String getValue(String key) {
        return store.getValue(key);
    }

    public void setValue(String key, String val) {
        if (!isCopied) {
            store = store.deepCopy();
            isCopied = true;
        }
        store.setValue(key, val);
    }
}

public class Task21 {
    public static void main(String[] args) {
        HeavyConfigStore shared = new HeavyConfigStore(Map.of("theme", "dark", "timeout", "30"));

        ConfigDataset proxy1 = new CopyOnWriteProxy(shared);
        ConfigDataset proxy2 = new CopyOnWriteProxy(shared);

        System.out.println("Proxy1 theme: " + proxy1.getValue("theme"));
        System.out.println("Proxy2 theme: " + proxy2.getValue("theme"));

        proxy2.setValue("theme", "light");

        System.out.println("Proxy1 theme after proxy2 edit: " + proxy1.getValue("theme"));
        System.out.println("Proxy2 theme after proxy2 edit: " + proxy2.getValue("theme"));
    }
}