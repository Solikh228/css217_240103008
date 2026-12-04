import java.time.Instant;

interface DatabaseChannel {
    void execute(String statement);
    void release();
}

class PhysicalDbConnection implements DatabaseChannel {
    private boolean open = true;

    public void execute(String statement) {
        if (!open) throw new IllegalStateException("Connection is closed");
        System.out.println("[DB] Executing: " + statement);
    }

    public void release() {
        open = false;
        System.out.println("[DB] Physical connection closed");
    }
}

class SmartConnectionProxy implements DatabaseChannel {
    private PhysicalDbConnection connection;
    private int refCount;

    public SmartConnectionProxy(PhysicalDbConnection connection, int initialRefs) {
        this.connection = connection;
        this.refCount = initialRefs;
    }

    public void execute(String statement) {
        System.out.println("[Log " + Instant.now() + "] " + statement);
        connection.execute(statement);
    }

    public void release() {
        refCount--;
        System.out.println("[Proxy] Active references: " + refCount);
        if (refCount <= 0) {
            connection.release();
        }
    }
}

public class Task18 {
    public static void main(String[] args) {
        SmartConnectionProxy proxy = new SmartConnectionProxy(new PhysicalDbConnection(), 2);
        proxy.execute("SELECT * FROM users");
        proxy.release();
        proxy.execute("UPDATE users SET active = 1");
        proxy.release();
    }
}