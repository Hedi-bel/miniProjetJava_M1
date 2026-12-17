package master1_isi_uvt.projet_java.util;

import java.sql.Connection;

public final class DbTest {

    private DbTest() {
    }

    public static void main(String[] args) {
        try (Connection conn = Db.getConnection()) {
            System.out.println("DB connection OK: " + !conn.isClosed());
        } catch (Exception e) {
            System.err.println("DB connection FAILED: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
