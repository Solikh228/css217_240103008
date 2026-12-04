import java.util.*;

class DomainEntity {
    String id;
    String name;
    List<String> tags;

    public DomainEntity(String id, String name, List<String> tags) {
        this.id = id;
        this.name = name;
        this.tags = tags;
    }

    public String toString() {
        return "Entity{id='" + id + "', name='" + name + "', tags=" + tags + "}";
    }
}

interface RepositoryQueryInterface {
    List<DomainEntity> find(Map<String, String> filters, int limit, int offset);
}

class NoSqlDocumentDriver {
    public List> queryDocuments(String mongoLikeQuery, String cursor, int pageSize) {
        System.out.println("[NoSQL] Running query: " + mongoLikeQuery + " | cursor=" + cursor + " | size=" + pageSize);

        Map<String, Object> doc = new HashMap<>();
        doc.put("_id", "doc_101");
        doc.put("name", "Sensor-X");
        doc.put("nestedTags", List.of(List.of("iot", "v2"), List.of("active")));
        return List.of(doc);
    }
}

class NoSqlQueryAdapter implements RepositoryQueryInterface {
    private NoSqlDocumentDriver driver;

    public NoSqlQueryAdapter(NoSqlDocumentDriver driver) {
        this.driver = driver;
    }

    @SuppressWarnings("unchecked")
    public List<DomainEntity> find(Map<String, String> filters, int limit, int offset) {
        StringBuilder query = new StringBuilder("{ ");
        filters.forEach((k, v) -> query.append("\"").append(k).append("\": \"").append(v).append("\", "));
        query.append("}");

        String cursor = "offset_" + offset;
        List> rawDocs = driver.queryDocuments(query.toString(), cursor, limit);

        List<DomainEntity> result = new ArrayList<>();
        for (Map<String, Object> doc : rawDocs) {
            List<String> flatTags = new ArrayList<>();
            List<List<String>> nested = (List<List<String>>) doc.get("nestedTags");
            if (nested != null) {
                for (List<String> group : nested) {
                    flatTags.addAll(group);
                }
            }
            result.add(new DomainEntity((String) doc.get("_id"), (String) doc.get("name"), flatTags));
        }
        return result;
    }
}

public class Task14 {
    public static void main(String[] args) {
        RepositoryQueryInterface repo = new NoSqlQueryAdapter(new NoSqlDocumentDriver());
        List<DomainEntity> entities = repo.find(Map.of("status", "active"), 10, 0);
        entities.forEach(System.out::println);
    }
}