<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>SQL Gateway - Murach</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css" type="text/css">
</head>
<body>
<c:if test="${sqlStatement == null}">
    <c:set var="sqlStatement" value="SELECT * FROM Users" />
</c:if>

<h1>The SQL Gateway</h1>
<p>Nhập câu lệnh SQL và nhấn nút Execute để thực thi.</p>
<p><small>Database demo Users được tự tạo khi ứng dụng khởi động. Đây là H2 in-memory; dữ liệu sẽ được tạo lại sau khi ứng dụng restart.</small></p>

<form action="${pageContext.request.contextPath}/sqlGateway" method="post">
    <label for="sqlStatement"><b>SQL statement:</b></label><br>
    <textarea id="sqlStatement" name="sqlStatement" cols="70" rows="8"><c:out value="${sqlStatement}"/></textarea><br>
    <input type="submit" value="Execute">
</form>

<h2>SQL result:</h2>
<div class="result">${sqlResult}</div>
</body>
</html>
