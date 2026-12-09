package data;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Lớp quản lý DataSource do Tomcat cấu hình trong META-INF/context.xml.
 * close() trên connection lấy từ pool sẽ trả connection về pool, không
 * nhất thiết đóng kết nối vật lý tới MySQL.
 */
public class ConnectionPool {

    private static ConnectionPool pool;
    private final DataSource dataSource;

    private ConnectionPool() {
        try {
            InitialContext initialContext = new InitialContext();
            dataSource = (DataSource) initialContext.lookup(
                    "java:comp/env/jdbc/murach");
        } catch (NamingException e) {
            throw new IllegalStateException(
                    "Cannot find JNDI DataSource jdbc/murach. Check META-INF/context.xml.", e);
        }
    }

    public static synchronized ConnectionPool getInstance() {
        if (pool == null) {
            pool = new ConnectionPool();
        }
        return pool;
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void freeConnection(Connection connection) {
        if (connection != null) {
            try {
                // Với connection lấy từ DataSource pool, close() trả nó về pool.
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
