package models;
import java.util.Date;

public class Installation {
    private final long id;
    private final long user_id;
    private final long version_id;
    private final Date installed_at;

    public Installation(long id, long user_id, long version_id, Date installed_at) {
        this.id = id;
        this.user_id = user_id;
        this.version_id = version_id;
        this.installed_at = installed_at;
    }

    public long getId() { return id; }
    public long getUserId() { return user_id; }
    public long getVersionId() { return version_id; }
    public Date getInstalledAt() { return installed_at; }
}