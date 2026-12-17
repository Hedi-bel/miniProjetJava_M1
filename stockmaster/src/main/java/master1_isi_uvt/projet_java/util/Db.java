package master1_isi_uvt.projet_java.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public final class Db {

    private static final String PROPS_FILE = "/db.properties";

    private Db() {
    }

    public static Connection getConnection() throws Exception {
        Properties props = new Properties();
        try (InputStream in = Db.class.getResourceAsStream(PROPS_FILE)) {
            if (in == null) {
                throw new IllegalStateException(
                        "Missing " + PROPS_FILE + ". Copy db.properties.example to src/main/resources/db.properties and set values.");
            }
            props.load(in);
        }

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        if (url == null || url.isBlank()) {
            throw new IllegalStateException("db.url is missing in " + PROPS_FILE);
        }
        if (user == null) {
            user = "";
        }
        if (password == null) {
            password = "";
        }

        return DriverManager.getConnection(url, user, password);
    }
}
