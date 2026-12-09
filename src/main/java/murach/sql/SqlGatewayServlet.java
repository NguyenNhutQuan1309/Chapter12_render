package murach.sql;

import data.ConnectionPool;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class SqlGatewayServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String sqlStatement = request.getParameter("sqlStatement");
        String sqlResult = "";
        Connection connection = null;

        try {
            // Lấy một connection từ connection pool của Tomcat.
            ConnectionPool pool = ConnectionPool.getInstance();
            connection = pool.getConnection();

            if (connection == null) {
                throw new SQLException("Could not obtain a database connection from the pool.");
            }

            sqlStatement = sqlStatement == null ? "" : sqlStatement.trim();
            if (sqlStatement.length() >= 6) {
                try (Statement statement = connection.createStatement()) {
                    String sqlType = sqlStatement.substring(0, 6);

                    if (sqlType.equalsIgnoreCase("select")) {
                        try (ResultSet resultSet = statement.executeQuery(sqlStatement)) {
                            sqlResult = SQLUtil.getHtmlTable(resultSet);
                        }
                    } else {
                        int affectedRows = statement.executeUpdate(sqlStatement);
                        if (affectedRows == 0) {
                            sqlResult = "<p>The statement executed successfully.</p>";
                        } else {
                            sqlResult = "<p>The statement executed successfully.<br>"
                                    + affectedRows + " row(s) affected.</p>";
                        }
                    }
                }
            } else {
                sqlResult = "<p>Please enter a valid SQL statement.</p>";
            }
        } catch (SQLException | IllegalStateException e) {
            sqlResult = "<p>Error executing the SQL statement: <br>"
                    + e.getMessage() + "</p>";
        } finally {
            // Luôn trả connection về pool, kể cả khi câu SQL phát sinh lỗi.
            if (connection != null) {
                ConnectionPool.getInstance().freeConnection(connection);
            }
        }

        HttpSession session = request.getSession();
        session.setAttribute("sqlResult", sqlResult);
        session.setAttribute("sqlStatement", sqlStatement);

        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }
}
