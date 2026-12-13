package models;
import java.util.Date;

public class Version {
    private final long id;
    private final long package_id;
    private final double version_number;
    private final Date release_date;
    
    public Version(long id, long package_id, double version_number, Date release_date) {
        this.id = id;
        this.package_id = package_id;
        this.version_number = version_number;
        this.release_date = release_date;
    }

    public long getId() { return id; }
    public long getPackageId() { return package_id; }
    public double getVersionNumber() { return version_number; }
    public Date getReleaseDate() { return release_date; }
}
