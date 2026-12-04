import java.util.*;

interface ModernInventoryService {
    void updateStock(String sku, int quantity);
    int getStock(String sku);
}

interface LegacyErpSystem {
    void writeRecord(String fixedWidthRecord);
    String readRecord(String sku);
}

class TwoWayInventoryAdapter implements ModernInventoryService, LegacyErpSystem {
    private Map<String, Integer> modernDb = new HashMap<>();
    private Map<String, String> legacyDb = new HashMap<>();
    private boolean syncing = false;

    public void updateStock(String sku, int quantity) {
        modernDb.put(sku, quantity);
        if (!syncing) {
            syncing = true;
            String record = String.format("%-6s%04d", sku, quantity);
            writeRecord(record);
            syncing = false;
        }
    }

    public int getStock(String sku) {
        return modernDb.getOrDefault(sku, 0);
    }

    public void writeRecord(String fixedWidthRecord) {
        String sku = fixedWidthRecord.substring(0, 6).trim();
        int qty = Integer.parseInt(fixedWidthRecord.substring(6, 10).trim());
        legacyDb.put(sku, fixedWidthRecord);

        if (!syncing) {
            syncing = true;
            updateStock(sku, qty);
            syncing = false;
        }
    }

    public String readRecord(String sku) {
        return legacyDb.getOrDefault(sku, String.format("%-6s0000", sku));
    }
}

public class Task13 {
    public static void main(String[] args) {
        TwoWayInventoryAdapter adapter = new TwoWayInventoryAdapter();

        adapter.updateStock("SKU12", 42);
        System.out.println("Legacy record: [" + adapter.readRecord("SKU12") + "]");

        adapter.writeRecord("SKU99 0105");
        System.out.println("Modern stock for SKU99: " + adapter.getStock("SKU99"));
    }
}