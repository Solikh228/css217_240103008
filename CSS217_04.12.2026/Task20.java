class AvailabilityResponse {
    String itemId;
    boolean inStock;
    int quantity;

    public AvailabilityResponse(String itemId, boolean inStock, int quantity) {
        this.itemId = itemId;
        this.inStock = inStock;
        this.quantity = quantity;
    }

    public String toString() {
        return "Item=" + itemId + ", inStock=" + inStock + ", qty=" + quantity;
    }
}

interface InventoryLookup {
    AvailabilityResponse checkAvailability(String itemId);
}

class SimulatedSocketTransport {
    private int callCount = 0;

    public String send(String payload) {
        callCount++;
        if (callCount == 1) throw new RuntimeException("Socket timeout");
        String itemId = payload.split("=")[1];
        return itemId + ";true;14";
    }
}

class RemoteInventoryProxy implements InventoryLookup {
    private SimulatedSocketTransport transport;
    private int maxRetries;

    public RemoteInventoryProxy(SimulatedSocketTransport transport, int maxRetries) {
        this.transport = transport;
        this.maxRetries = maxRetries;
    }

    public AvailabilityResponse checkAvailability(String itemId) {
        String requestPayload = "CHECK_ITEM=" + itemId;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                String rawResponse = transport.send(requestPayload);
                String[] parts = rawResponse.split(";");
                return new AvailabilityResponse(
                        parts[0],
                        Boolean.parseBoolean(parts[1]),
                        Integer.parseInt(parts[2])
                );
            } catch (RuntimeException e) {
                System.out.println("Attempt " + attempt + " failed: " + e.getMessage());
                if (attempt == maxRetries) throw e;
            }
        }
        throw new IllegalStateException("Unreachable");
    }
}

public class Task20 {
    public static void main(String[] args) {
        InventoryLookup lookup = new RemoteInventoryProxy(new SimulatedSocketTransport(), 3);
        System.out.println(lookup.checkAvailability("ITEM-404"));
    }
}