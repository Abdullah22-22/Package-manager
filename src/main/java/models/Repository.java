package models;

public class Repository {
    private final long id;
    private final long owner_id;
    private final String name;

    public Repository(long id, long owner_id, String name) {
        this.id = id;
        this.owner_id = owner_id;
        this.name = name;
    }

    public long getId() { return id; }
    public long getOwnerId() { return owner_id; }
    public String getName() { return name; }
}