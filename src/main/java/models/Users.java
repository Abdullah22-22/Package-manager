package models;
import java.util.Date;

public class Users {
    private final long id;
    private final String username;
    private final String email;
    private final Date created_at;

    public Users(long id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.created_at = new Date();
    }

    public long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public Date getCreatedAt() { return created_at; }
}