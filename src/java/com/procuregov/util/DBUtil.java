package com.procuregov.util;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.tomcat.dbcp.dbcp2.BasicDataSource;

/**
 * DBUtil — Database connection utility using Apache Commons DBCP2 connection pool.
 * Uses programmatic pool configuration (no JNDI required) which works reliably
 * with XAMPP Tomcat 8.5 + JDK 11 + NetBeans 25.
 *
 * This satisfies the exam requirement for connection pooling without the JNDI
 * configuration issues that cause "Resolve Data Sources" dialogs in NetBeans.
 *
 * To change database settings update the constants below.
 *
 * @author Mosito Qhasho (2333952)
 */
public class DBUtil {

    private static final Logger LOGGER = Logger.getLogger(DBUtil.class.getName());

    // ===== Database Configuration =====
    private static final String DB_HOST     = "localhost";
    private static final String DB_PORT     = "3306";
    private static final String DB_NAME     = "MositoQhasho2333952";
    private static final String DB_USER     = "root";
    private static final String DB_PASSWORD = "";   // XAMPP default: no password
    // ==================================

    private static final String DB_URL =
        "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
        + "?useSSL=false&serverTimezone=Africa/Johannesburg"
        + "&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=UTF-8";

    private static final BasicDataSource dataSource;

    static {
        dataSource = new BasicDataSource();
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        dataSource.setUrl(DB_URL);
        dataSource.setUsername(DB_USER);
        dataSource.setPassword(DB_PASSWORD);

        // Pool settings
        dataSource.setInitialSize(2);
        dataSource.setMinIdle(2);
        dataSource.setMaxIdle(10);
        dataSource.setMaxTotal(20);
        dataSource.setMaxWaitMillis(30000);

        // Validation
        dataSource.setValidationQuery("SELECT 1");
        dataSource.setTestOnBorrow(true);
        dataSource.setTestWhileIdle(true);

        // Clean up abandoned connections
        dataSource.setRemoveAbandonedOnBorrow(true);
        dataSource.setRemoveAbandonedTimeout(60);
        dataSource.setLogAbandoned(true);

        LOGGER.info("DBCP2 connection pool initialised for: " + DB_NAME);
    }

    private DBUtil() {}

    /**
     * Returns a pooled Connection from the DBCP2 connection pool.
     *
     * @return a pooled {@link Connection}
     * @throws SQLException if a connection cannot be obtained
     */
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * Returns a Connection to the pool quietly.
     *
     * @param conn the Connection to close (may be null)
     */
    public static void close(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Failed to close connection", e);
            }
        }
    }
}
