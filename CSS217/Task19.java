import java.util.*;

interface SmsGateway {
    void sendMessage(String recipient, String text);
}

class CarrierSmsGateway implements SmsGateway {
    public void sendMessage(String recipient, String text) {
        System.out.println("[Carrier] Sent to " + recipient + ": " + text);
    }
}

class RateLimitProxy implements SmsGateway {
    private SmsGateway gateway;
    private int maxRequests;
    private long windowMillis;
    private String clientKey;
    private Map<String, Deque<Long>> history = new HashMap<>();

    public RateLimitProxy(SmsGateway gateway, String clientKey, int maxRequests, long windowMillis) {
        this.gateway = gateway;
        this.clientKey = clientKey;
        this.maxRequests = maxRequests;
        this.windowMillis = windowMillis;
    }

    public void sendMessage(String recipient, String text) {
        long now = System.currentTimeMillis();
        Deque<Long> times = history.computeIfAbsent(clientKey, k -> new ArrayDeque<>());

        while (!times.isEmpty() && now - times.peekFirst() > windowMillis) {
            times.pollFirst();
        }

        if (times.size() >= maxRequests) {
            System.out.println("[RateLimit] Rejected for " + clientKey + ": quota exceeded");
            return;
        }

        times.addLast(now);
        gateway.sendMessage(recipient, text);
    }
}

public class Task19 {
    public static void main(String[] args) {
        SmsGateway sms = new RateLimitProxy(new CarrierSmsGateway(), "client_A", 2, 5000);
        sms.sendMessage("+77001112233", "Code 1");
        sms.sendMessage("+77001112233", "Code 2");
        sms.sendMessage("+77001112233", "Code 3");
    }
}