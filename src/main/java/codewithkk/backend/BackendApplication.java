package codewithkk.backend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackendApplication {

    private static final Logger log = LoggerFactory.getLogger(BackendApplication.class);

    public static void main(String[] args) {
        validateDatabaseUrl();
        SpringApplication.run(BackendApplication.class, args);
    }

    /**
     * Fails fast with an actionable message when MYSQL_URL was pasted in
     * Railway's native form ({@code mysql://...}) instead of a JDBC URL.
     * Without this the only symptom is an opaque driver error — or a crash loop
     * — in the deploy log. The URL is never logged, because it contains the DB
     * password.
     */
    private static void validateDatabaseUrl() {
        String url = System.getenv("MYSQL_URL");
        if (url == null || url.isBlank()) {
            return;
        }
        if (!url.startsWith("jdbc:")) {
            String scheme = url.contains("://")
                    ? url.substring(0, url.indexOf("://")) + "://"
                    : "unknown";
            log.error("Invalid MYSQL_URL: expected a jdbc:mysql:// URL, got scheme {}", scheme);
            throw new IllegalStateException(
                    "MYSQL_URL must be a JDBC URL (jdbc:mysql://...). Got scheme '" + scheme
                            + "'. Railway's MYSQL_URL is not a JDBC URL — build the "
                            + "jdbc:mysql:// form from MYSQLHOST/MYSQLPORT/MYSQLDATABASE "
                            + "and put the credentials in SPRING_DATASOURCE_USERNAME / "
                            + "SPRING_DATASOURCE_PASSWORD.");
        }
    }
}
