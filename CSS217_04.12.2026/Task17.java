import java.util.*;

interface ForecastService {
    String getForecast(String cityCode);
}

class RemoteWeatherApi implements ForecastService {
    public String getForecast(String cityCode) {
        System.out.println("[Remote API] Fetching forecast for " + cityCode);
        return cityCode + ": Sunny, 22C";
    }
}

class CachingForecastProxy implements ForecastService {
    private ForecastService remote;
    private long ttlMillis;
    private Map<String, String> cache = new HashMap<>();
    private Map<String, Long> timestamps = new HashMap<>();

    public CachingForecastProxy(ForecastService remote, long ttlMillis) {
        this.remote = remote;
        this.ttlMillis = ttlMillis;
    }

    public String getForecast(String cityCode) {
        long now = System.currentTimeMillis();
        if (cache.containsKey(cityCode) && (now - timestamps.get(cityCode)) < ttlMillis) {
            System.out.println("[Cache] Returning cached data for " + cityCode);
            return cache.get(cityCode);
        }
        String result = remote.getForecast(cityCode);
        cache.put(cityCode, result);
        timestamps.put(cityCode, now);
        return result;
    }
}

public class Task17 {
    public static void main(String[] args) throws InterruptedException {
        ForecastService service = new CachingForecastProxy(new RemoteWeatherApi(), 1000);
        System.out.println(service.getForecast("ALA"));
        System.out.println(service.getForecast("ALA"));
        Thread.sleep(1100);
        System.out.println(service.getForecast("ALA"));
    }
}