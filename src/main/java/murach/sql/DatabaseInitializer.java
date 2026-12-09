package murach.sql;

import data.ConnectionPool;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Khởi tạo database demo khi ứng dụng khởi động.
 * Không cần MySQL, file SQL riêng hoặc dịch vụ database bên ngoài.
 */
public class DatabaseInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = null;

        try {
            connection = pool.getConnection();

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS Users ("
                                + "UserID INTEGER AUTO_INCREMENT PRIMARY KEY, "
                                + "FirstName VARCHAR(50) NOT NULL, "
                                + "LastName VARCHAR(50) NOT NULL, "
                                + "EmailAddress VARCHAR(120) NOT NULL"
                                + ")"
                );
            }

            if (isUsersTableEmpty(connection)) {
                insertSampleUsers(connection);
            }

            context.log("SQL Gateway database is ready. Table Users is available.");
        } catch (SQLException | IllegalStateException e) {
            context.log("Cannot initialize the SQL Gateway database.", e);
            throw new RuntimeException("Database initialization failed.", e);
        } finally {
            pool.freeConnection(connection);
        }
    }

    private boolean isUsersTableEmpty(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM Users")) {
            return resultSet.next() && resultSet.getInt(1) == 0;
        }
    }

    private void insertSampleUsers(Connection connection) throws SQLException {
        String sql = "INSERT INTO Users (FirstName, LastName, EmailAddress) VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            addUser(statement, "John", "Smith", "jsmith@gmail.com");
            addUser(statement, "Andrea", "Steelman", "andrea@murach.com");
            addUser(statement, "Joel", "Murach", "joelmurach@yahoo.com");
            statement.executeBatch();
        }
    }

    private void addUser(PreparedStatement statement,
                         String firstName,
                         String lastName,
                         String emailAddress) throws SQLException {
        statement.setString(1, firstName);
        statement.setString(2, lastName);
        statement.setString(3, emailAddress);
        statement.addBatch();
    }
}
