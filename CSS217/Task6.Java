import java.util.*;

class HttpRequest {
    String url;
    Map<String, String> headers = new HashMap<>();

    public HttpRequest(String url) {
        this.url = url;
    }
}

interface HttpClient {
    String execute(HttpRequest request);
}

class CoreHttpClient implements HttpClient {
    private int attempts = 0;

    public String execute(HttpRequest request) {
        attempts++;
        System.out.println("Calling " + request.url + " | Headers: " + request.headers);
        if (attempts < 3) {
            throw new RuntimeException("503 Service Unavailable");
        }
        return "200 OK";
    }
}

class BearerAuthDecorator implements HttpClient {
    private HttpClient next;
    private String token;

    public BearerAuthDecorator(HttpClient next, String token) {
        this.next = next;
        this.token = token;
    }

    public String execute(HttpRequest request) {
        request.headers.put("Authorization", "Bearer " + token);
        return next.execute(request);
    }
}

class RequestMetricsDecorator implements HttpClient {
    private HttpClient next;

    public RequestMetricsDecorator(HttpClient next) {
        this.next = next;
    }

    public String execute(HttpRequest request) {
        long start = System.currentTimeMillis();
        try {
            return next.execute(request);
        } finally {
            long time = System.currentTimeMillis() - start;
            System.out.println("[Metrics] Attempt took " + time + " ms");
        }
    }
}

class RetryBackoffDecorator implements HttpClient {
    private HttpClient next;
    private int maxRetries;

    public RetryBackoffDecorator(HttpClient next, int maxRetries) {
        this.next = next;
        this.maxRetries = maxRetries;
    }

    public String execute(HttpRequest request) {
        int delay = 100;
        for (int i = 1; i <= maxRetries; i++) {
            try {
                return next.execute(request);
            } catch (RuntimeException e) {
                System.out.println("Attempt " + i + " failed: " + e.getMessage());
                if (i == maxRetries) throw e;
                try { Thread.sleep(delay); } catch (InterruptedException ignored) {}
                delay *= 2;
            }
        }
        throw new IllegalStateException("Unreachable");
    }
}

public class Task06 {
    public static void main(String[] args) {
        
        HttpClient client = new RetryBackoffDecorator(
                new RequestMetricsDecorator(
                        new BearerAuthDecorator(new CoreHttpClient(), "my-secret-jwt")
                ), 3
        );

        String response = client.execute(new HttpRequest("https://api.example.com/orders"));
        System.out.println("Result: " + response);
    }
}