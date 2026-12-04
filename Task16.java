import java.util.*;

interface DocumentRepository {
    String readDoc(String docId);
    void deleteDoc(String docId);
}

class ConfidentialVault implements DocumentRepository {
    private Map<String, String> docs = new HashMap<>(Map.of("doc1", "Top Secret Report"));

    public String readDoc(String docId) {
        return docs.getOrDefault(docId, "Not found");
    }

    public void deleteDoc(String docId) {
        docs.remove(docId);
        System.out.println("Deleted " + docId);
    }
}

class RoleAccessProxy implements DocumentRepository {
    private ConfidentialVault vault;
    private String role;

    public RoleAccessProxy(ConfidentialVault vault, String role) {
        this.vault = vault;
        this.role = role;
    }

    public String readDoc(String docId) {
        return vault.readDoc(docId);
    }

    public void deleteDoc(String docId) {
        if (!"Admin".equalsIgnoreCase(role)) {
            throw new SecurityException("Access denied for role: " + role);
        }
        vault.deleteDoc(docId);
    }
}

public class Task16 {
    public static void main(String[] args) {
        ConfidentialVault vault = new ConfidentialVault();
        DocumentRepository viewer = new RoleAccessProxy(vault, "Viewer");
        DocumentRepository admin = new RoleAccessProxy(vault, "Admin");

        System.out.println("Viewer reads: " + viewer.readDoc("doc1"));
        try {
            viewer.deleteDoc("doc1");
        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
        admin.deleteDoc("doc1");
    }
}