import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.*;

interface DataSource {
    void writeData(String payload);
    String readData();
}

class FileDataSource implements DataSource {
    private String storage = ""; 

    public void writeData(String payload) {
        this.storage = payload;
    }

    public String readData() {
        return this.storage;
    }
}

abstract class DataSourceDecorator implements DataSource {
    protected DataSource wrappee;

    public DataSourceDecorator(DataSource source) {
        this.wrappee = source;
    }

    public void writeData(String payload) { wrappee.writeData(payload); }
    public String readData() { return wrappee.readData(); }
}

class EncryptionDecorator extends DataSourceDecorator {
    public EncryptionDecorator(DataSource source) { super(source); }

    public void writeData(String payload) {
        String encoded = Base64.getEncoder().encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        super.writeData(encoded);
    }

    public String readData() {
        String data = super.readData();
        return new String(Base64.getDecoder().decode(data), StandardCharsets.UTF_8);
    }
}

class CompressionDecorator extends DataSourceDecorator {
    public CompressionDecorator(DataSource source) { super(source); }

    public void writeData(String payload) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            try (GZIPOutputStream gzip = new GZIPOutputStream(bos)) {
                gzip.write(payload.getBytes(StandardCharsets.UTF_8));
            }
            super.writeData(Base64.getEncoder().encodeToString(bos.toByteArray()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String readData() {
        try {
            byte[] compressed = Base64.getDecoder().decode(super.readData());
            try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
                return new String(gzip.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

public class Task03 {
    public static void main(String[] args) {
        String original = "Secret payload data 12345";
        DataSource source = new CompressionDecorator(new EncryptionDecorator(new FileDataSource()));

        source.writeData(original);
        String restored = source.readData();

        System.out.println("Original: " + original);
        System.out.println("Restored: " + restored);
        System.out.println("Match: " + original.equals(restored));
    }
}