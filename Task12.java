import java.util.*;

interface BlobStorage {
    void upload(String bucket, String key, byte[] bytes);
    byte[] download(String bucket, String key);
}

class LegacyFtpClient {
    private boolean connected = false;
    private Map<String, byte[]> files = new HashMap<>();

    public void connect(String host) {
        connected = true;
        System.out.println("[FTP] Connected to " + host);
    }

    public void disconnect() {
        connected = false;
        System.out.println("[FTP] Disconnected");
    }

    public void putFile(String fullPath, byte[] data) {
        if (!connected) throw new IllegalStateException("Not connected");
        files.put(fullPath, data);
        System.out.println("[FTP] Stored " + fullPath + " (" + data.length + " bytes)");
    }

    public byte[] getFile(String fullPath) {
        if (!connected) throw new IllegalStateException("Not connected");
        return files.getOrDefault(fullPath, new byte[0]);
    }
}

class FtpBlobStorageAdapter implements BlobStorage {
    private LegacyFtpClient ftp;
    private String host;

    public FtpBlobStorageAdapter(LegacyFtpClient ftp, String host) {
        this.ftp = ftp;
        this.host = host;
    }

    public void upload(String bucket, String key, byte[] bytes) {
        ftp.connect(host);
        try {
            ftp.putFile("/" + bucket + "/" + key, bytes);
        } finally {
            ftp.disconnect();
        }
    }

    public byte[] download(String bucket, String key) {
        ftp.connect(host);
        try {
            return ftp.getFile("/" + bucket + "/" + key);
        } finally {
            ftp.disconnect();
        }
    }
}

public class Task12 {
    public static void main(String[] args) {
        BlobStorage storage = new FtpBlobStorageAdapter(new LegacyFtpClient(), "ftp.company.local");
        storage.upload("invoices", "2026/inv01.txt", "Paid: $500".getBytes());

        byte[] data = storage.download("invoices", "2026/inv01.txt");
        System.out.println("Downloaded: " + new String(data));
    }
}