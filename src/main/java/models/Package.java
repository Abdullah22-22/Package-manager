package models;

public class Package {
    private final long id;
    private final long repository_id;
    private final String name;
    private final String description;

    public Package(long id, long repository_id, String name, String description) {
        this.id = id;
        this.repository_id = repository_id;
        this.name = name;
        this.description = description;
    }

    public long getId() { return id; }
    public long getRepositoryId() { return repository_id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
}