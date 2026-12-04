import java.util.regex.*;

interface JsonAnalyticsConsumer {
    void consumeJson(String jsonPayload);
}

class ConsoleAnalyticsConsumer implements JsonAnalyticsConsumer {
    public void consumeJson(String jsonPayload) {
        System.out.println("Analytics received JSON: " + jsonPayload);
    }
}

class XmlStockTicker {
    public String getLatestXml() {
        return "<quote><symbol>AAPL</symbol><price>189.40</price></quote>";
    }
}

class XmlFeedAdapter {
    private XmlStockTicker ticker;
    private JsonAnalyticsConsumer consumer;

    public XmlFeedAdapter(XmlStockTicker ticker, JsonAnalyticsConsumer consumer) {
        this.ticker = ticker;
        this.consumer = consumer;
    }

    public void processFeed() {
        String xml = ticker.getLatestXml();
        String symbol = extractTag(xml, "symbol", "UNKNOWN");
        String price = extractTag(xml, "price", "0.0");
        String volume = extractTag(xml, "volume", "0");

        String json = String.format(
            "{\"symbol\":\"%s\",\"price\":%s,\"volume\":%s}",
            symbol, price, volume
        );
        consumer.consumeJson(json);
    }

    private String extractTag(String xml, String tag, String defaultVal) {
        Matcher m = Pattern.compile("<" + tag + ">(.*?)</" + tag + ">").matcher(xml);
        return m.find() ? m.group(1) : defaultVal;
    }
}

public class Task11 {
    public static void main(String[] args) {
        XmlFeedAdapter adapter = new XmlFeedAdapter(new XmlStockTicker(), new ConsoleAnalyticsConsumer());
        adapter.processFeed();
    }
}