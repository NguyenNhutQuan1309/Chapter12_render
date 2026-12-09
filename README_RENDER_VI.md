# SQLGateway_Render_OneClick

Bản đơn giản nhất để deploy **một dịch vụ duy nhất trên Render**.

## Có gì trong bản này?

- Java 17 + Maven + Tomcat 10.1 + JSP/Servlet.
- Dockerfile multi-stage: Render tự build WAR và chạy Tomcat.
- H2 embedded database chạy ngay trong container, không cần MySQL, TiDB, PostgreSQL hay dịch vụ database ngoài.
- Tomcat JNDI + DBCP2 Connection Pool; lớp `data.ConnectionPool` lấy và trả connection.
- Khi ứng dụng khởi động, `DatabaseInitializer` tự tạo bảng `Users` và thêm 3 bản ghi mẫu nếu bảng đang rỗng.
- Không cần nhập Environment Variables, không cần chạy file SQL bằng MySQL Workbench.

## Đưa lên Render

### 1. Đưa source lên GitHub

Render Web Service tạo từ source repository. Giải nén ZIP, tạo một repository GitHub rỗng, rồi mở Terminal tại thư mục chứa `Dockerfile` và `pom.xml`:

```bash
git init
git branch -M main
git add .
git commit -m "Deploy SQLGateway to Render"
git remote add origin https://github.com/USERNAME/SQLGateway_Render_OneClick.git
git push -u origin main
```

Thay `USERNAME` bằng tên tài khoản GitHub của bạn.

### 2. Tạo Web Service

1. Mở https://dashboard.render.com/.
2. Chọn **New → Web Service**.
3. Kết nối GitHub và chọn repository vừa push.
4. Chọn branch `main`.
5. Chọn Runtime **Docker**.
6. Chọn Instance Type **Free**.
7. Để **Root Directory** trống.
8. Không nhập Build Command, Start Command hoặc Environment Variables.
9. Chọn **Deploy Web Service**.

Dockerfile đã cấu hình Tomcat lắng nghe trên `0.0.0.0:10000`, là cổng mặc định của Render Web Service.

### 3. Kiểm tra ứng dụng

Khi deploy báo Live, mở URL `https://<ten-service>.onrender.com/` và chạy câu SQL mặc định:

```sql
SELECT * FROM Users;
```

Bạn sẽ thấy ba bản ghi John Smith, Andrea Steelman và Joel Murach.

## Database hoạt động thế nào?

Ứng dụng sử dụng H2 **in-memory** với tên `murach`, chạy bên trong cùng Tomcat container. Database và bảng `Users` được tạo tự động lúc ứng dụng khởi động. Vì vậy không cần tạo cluster, nhập host, username/password hay chạy SQL trên một nền tảng khác.

**Giới hạn quan trọng:** Render Free không có Persistent Disk và filesystem của dịch vụ Free là ephemeral. H2 in-memory cũng mất toàn bộ dữ liệu khi JVM/container dừng. Mỗi lần Render spin down, restart hoặc deploy lại, ứng dụng tạo lại database và ba bản ghi mẫu. Các lệnh INSERT/UPDATE/DELETE bạn thực hiện chỉ tồn tại trong phiên chạy hiện tại. Không dùng cách này để lưu dữ liệu thật hoặc demo cần giữ dữ liệu lâu dài.

## Cấu trúc chính

```text
SQLGateway_Render_OneClick/
├── Dockerfile
├── pom.xml
├── README_RENDER_VI.md
└── src/main/
    ├── java/
    │   ├── data/ConnectionPool.java
    │   └── murach/sql/
    │       ├── DatabaseInitializer.java
    │       ├── SQLUtil.java
    │       └── SqlGatewayServlet.java
    └── webapp/
        ├── index.jsp
        ├── META-INF/context.xml
        └── WEB-INF/web.xml
```

## Kiểm tra build trên máy (không bắt buộc)

Nếu đã cài Maven và JDK 17:

```bash
mvn clean package
```

Render sẽ tự chạy quá trình build Docker; bạn không bắt buộc build WAR ở máy cá nhân.

## Cảnh báo bảo mật

Đây là SQL Gateway cho mục đích học tập. Người truy cập website có thể nhập câu SQL và thay đổi bảng demo. Chỉ dùng dữ liệu giả; không dùng nguyên trạng ứng dụng này cho production.
