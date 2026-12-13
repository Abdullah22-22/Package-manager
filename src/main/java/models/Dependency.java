package models;
import java.util.Date;

public class Dependency {
    private final long id;
    private final long version_id;
    private final long depends_on_version_id;
    private final Date created_at;

    public Dependency(long id, long version_id, long depends_on_version_id, Date created_at) {
        this.id = id;
        this.version_id = version_id;
        this.depends_on_version_id = depends_on_version_id;
        this.created_at = created_at;
    }

    public long getId() { return id; }
    public long getVersionId() { return version_id; }
    public long getDependsOnVersionId() { return depends_on_version_id; }
    public Date getCreatedAt() { return created_at; }
}
