package murach.sql;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

public class SQLUtil {

    public static String getHtmlTable(ResultSet results) throws SQLException {
        StringBuilder htmlTable = new StringBuilder();
        ResultSetMetaData metaData = results.getMetaData();
        int columnCount = metaData.getColumnCount();

        htmlTable.append("<table>");

        // Tạo dòng tiêu đề của bảng kết quả.
        htmlTable.append("<tr>");
        for (int i = 1; i <= columnCount; i++) {
            htmlTable.append("<th>")
                    .append(metaData.getColumnLabel(i))
                    .append("</th>");
        }
        htmlTable.append("</tr>");

        // Đọc từng dòng dữ liệu và đưa vào bảng HTML.
        while (results.next()) {
            htmlTable.append("<tr>");
            for (int i = 1; i <= columnCount; i++) {
                String value = results.getString(i);
                htmlTable.append("<td>")
                        .append(value == null ? "" : escapeHtml(value))
                        .append("</td>");
            }
            htmlTable.append("</tr>");
        }

        htmlTable.append("</table>");
        return htmlTable.toString();
    }

    // Tránh dữ liệu trong database làm hỏng cấu trúc HTML hiển thị.
    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
