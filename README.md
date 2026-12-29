# 🎓 Hệ thống Quản lý Sinh viên

> Bài tập lớn học phần **Công nghệ Java** — Ứng dụng desktop xây dựng bằng **Java Swing + JDBC + SQL Server**.

Ứng dụng giúp phòng giáo vụ quản lý **khoa, lớp, sinh viên, môn học, học kỳ và điểm**.

> **Trạng thái:** đã đủ các chức năng trong kế hoạch. Xem mục [Chức năng](#-chức-năng).

---

## 📑 Mục lục

1. [Công nghệ sử dụng](#-công-nghệ-sử-dụng)
2. [Cài đặt và chạy](#-cài-đặt-và-chạy)
3. [Tài khoản mẫu](#-tài-khoản-mẫu)
4. [Cấu trúc mã nguồn](#-cấu-trúc-mã-nguồn)
5. [Thiết kế cơ sở dữ liệu](#-thiết-kế-cơ-sở-dữ-liệu)
6. [Chức năng](#-chức-năng)
7. [Đối chiếu yêu cầu đề bài](#-đối-chiếu-yêu-cầu-đề-bài)
8. [Quy ước viết code](#-quy-ước-viết-code)
9. [Kế hoạch thực hiện](#-kế-hoạch-thực-hiện)
10. [Phân công nhóm](#-phân-công-nhóm)

---

## 🛠 Công nghệ sử dụng

| Thành phần          | Công nghệ                                   |
|---------------------|---------------------------------------------|
| Ngôn ngữ lập trình  | Java 17                                     |
| Giao diện           | Java Swing (+ FlatLaf để giao diện hiện đại) |
| Đọc, ghi Excel      | Apache POI |
| Biểu đồ             | JFreeChart |
| Phiếu điểm PDF      | OpenPDF, font Roboto nhúng sẵn |
| Cơ sở dữ liệu       | Microsoft SQL Server 2017+ (Express/Developer đều được) |
| Kết nối CSDL        | JDBC (`mssql-jdbc` 12.8)                    |
| Quản lý build       | Maven                                       |
| IDE                 | Tùy chọn (IntelliJ IDEA, NetBeans, Eclipse, VS Code) |

---

## 🚀 Cài đặt và chạy

### 1. Yêu cầu

- JDK 17 trở lên (`java -version`)
- SQL Server 2017 trở lên + SQL Server Management Studio (SSMS)
- Maven 3.6+ (hoặc dùng Maven có sẵn trong IDE)

### 2. Cấu hình SQL Server (làm một lần)

JDBC kết nối qua mạng TCP và đăng nhập bằng tài khoản SQL Server, nên cần:

1. **Bật đăng nhập SQL Server Authentication:** SSMS → chuột phải vào server → *Properties* → *Security* → chọn **SQL Server and Windows Authentication mode** → OK.
2. **Bật và đặt mật khẩu cho tài khoản `sa`:** *Security* → *Logins* → `sa` → đặt mật khẩu, tab *Status* chọn **Login: Enabled**.
3. **Bật TCP/IP:** mở *SQL Server Configuration Manager* → *SQL Server Network Configuration* → *Protocols for ...* → **TCP/IP: Enabled**. Trong *IP Addresses* → mục *IPAll*, đặt **TCP Port = 1433**.
4. **Khởi động lại dịch vụ** SQL Server (*SQL Server Services* → chuột phải → *Restart*).

### 3. Tạo cơ sở dữ liệu

Mở file [database/schema.sql](database/schema.sql) trong SSMS và nhấn **F5**, hoặc chạy bằng dòng lệnh:

```bash
sqlcmd -S localhost -U sa -P mat_khau -C -f 65001 -i database/schema.sql
```

File này tạo CSDL `student_manager`, 8 bảng, 2 view và dữ liệu mẫu.
⚠️ Chạy lại file sẽ **xóa và tạo lại** toàn bộ dữ liệu.

**Đã có CSDL từ trước** và muốn giữ dữ liệu thì không chạy lại `schema.sql`, mà chạy [database/upgrade_student_role.sql](database/upgrade_student_role.sql) để thêm quyền Sinh viên.

### 4. Cấu hình kết nối

Chép [db.properties.example](db.properties.example) thành `db.properties` trong thư mục gốc của project, rồi sửa mật khẩu:

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=student_manager;encrypt=true;trustServerCertificate=true;loginTimeout=5
db.user=sa
db.password=mat_khau_sa_cua_ban
```

`db.properties` nằm trong `.gitignore` nên mật khẩu không bị đưa lên GitHub. Mỗi người tự tạo file này trên máy mình.

Nếu dùng instance có tên như `SQLEXPRESS` mà không cố định cổng 1433, viết `localhost\\SQLEXPRESS` thay cho `localhost:1433` và bật dịch vụ *SQL Server Browser*.

### 5. Chạy chương trình

**Cách 1 – Trong IDE:** mở thư mục dự án như một Maven project, chạy lớp `com.studentmanager.Main`.

**Cách 2 – Dòng lệnh:**

```bash
mvn clean package          # build ra target/student-manager.jar
java -jar target/student-manager.jar
```

**Chạy file .jar trên máy khác:** chép `student-manager.jar` sang máy đó, đặt file `db.properties` **cùng thư mục** với file .jar. Đổi cấu hình không cần build lại.

### Lỗi kết nối thường gặp

| Thông báo | Cách xử lý |
|---|---|
| *Không kết nối được cơ sở dữ liệu* | SQL Server chưa chạy, chưa bật TCP/IP hoặc sai cổng → xem lại bước 2 |
| *Sai tài khoản hoặc mật khẩu SQL Server* | Chưa bật *SQL Server and Windows Authentication mode*, `sa` chưa được Enable, hoặc sai mật khẩu trong `db.properties` |
| *Chưa có CSDL* | Chưa chạy `database/schema.sql` |

> Muốn đăng nhập bằng Windows Authentication thay cho `sa`: thêm `;integratedSecurity=true` vào `db.url`, rồi chép file `mssql-jdbc_auth-12.8.1.x64.dll` (tải từ Maven Central hoặc gói driver của Microsoft) vào thư mục đang chạy chương trình hoặc `C:\Windows\System32`.

---

## 🔑 Tài khoản mẫu

| Tên đăng nhập | Mật khẩu   | Quyền          | Ghi chú                              |
|---------------|------------|----------------|--------------------------------------|
| `admin`       | `admin123` | Quản trị viên  | Toàn quyền                           |
| `user`        | `user123`  | Người dùng     | Không được xóa dữ liệu, không được sửa danh mục, không thấy màn hình Tài khoản và Nhật ký |
| `sv001`       | `sinhvien123` | Sinh viên   | Chỉ xem và tải bảng điểm của chính mình |

Mật khẩu được băm bằng **PBKDF2** với muối ngẫu nhiên, không lưu bản rõ.

---

## 📁 Cấu trúc mã nguồn

Tổ chức theo **mô hình phân lớp** (Model – DAO – View):

```
Student_Manager_Java/
├── pom.xml                         # Cấu hình Maven, thư viện, đóng gói .jar
├── db.properties.example           # Mẫu cấu hình kết nối, chép thành db.properties
├── database/
│   ├── schema.sql                  # Tạo CSDL + dữ liệu mẫu
│   └── upgrade_student_role.sql    # Nâng cấp CSDL cũ, giữ dữ liệu
└── src/
    ├── main/java/com/studentmanager/
    │   ├── Main.java               # Điểm khởi chạy
    │   ├── model/                  # Lớp dữ liệu, mỗi bảng một record
    │   ├── dao/                    # TOÀN BỘ câu lệnh SQL nằm ở đây
    │   │   ├── FacultyDAO.java     # ⭐ DAO mẫu đầy đủ thêm, sửa, xóa, tìm
    │   │   └── ...                 # Các DAO khác
    │   ├── view/                   # Giao diện Swing (KHÔNG chứa SQL)
    │   │   ├── LoginFrame.java     # Đăng nhập
    │   │   ├── MainFrame.java      # Cửa sổ chính: menu, các màn hình, thanh trạng thái
    │   │   ├── CrudPanel.java      # Khung chung của mọi màn hình quản lý
    │   │   ├── FacultyPanel.java   # ⭐ Màn hình mẫu đầy đủ
    │   │   ├── ActivityLogger.java # Ghi nhật ký sau mỗi thao tác thành công
    │   │   └── ...                 # Các màn hình khác
    │   └── util/                   # Kết nối, kiểm tra dữ liệu, thông báo, băm mật khẩu, ảnh, Excel, PDF, giao diện
    ├── main/resources/images/      # Icon SVG (Lucide, giấy phép ISC)
    └── test/java/                  # Kiểm thử các lớp trong util và model
```

**Luồng xử lý:** `View` (nhận thao tác người dùng, kiểm tra dữ liệu) → `DAO` (PreparedStatement) → `SQL Server`; kết quả trả về dưới dạng đối tượng `Model` rồi hiển thị lên `JTable`.

---

## 🗄 Thiết kế cơ sở dữ liệu

### Lược đồ quan hệ

```mermaid
erDiagram
    FACULTIES ||--o{ CLASSES : "có"
    CLASSES   ||--o{ STUDENTS : "gồm"
    STUDENTS  ||--o{ SCORES : "có"
    SUBJECTS  ||--o{ SCORES : "được chấm"
    SEMESTERS ||--o{ SCORES : "thuộc"
    USERS     ||--o{ ACTIVITY_LOGS : "thực hiện"
    STUDENTS  |o--o| USERS : "đăng nhập bằng"

    FACULTIES {
        varchar faculty_id PK
        nvarchar faculty_name UK
        varchar phone
    }

    CLASSES {
        varchar class_id PK
        nvarchar class_name
        smallint course_year
        varchar faculty_id FK
    }

    STUDENTS {
        varchar student_id PK
        nvarchar full_name
        nvarchar gender
        date date_of_birth
        varchar email UK
        varchar phone
        nvarchar address
        varchar status
        varbinary photo
        varchar class_id FK
    }

    SUBJECTS {
        varchar subject_id PK
        nvarchar subject_name UK
        tinyint credits
        tinyint attendance_weight
        tinyint midterm_weight
    }

    SEMESTERS {
        varchar semester_id PK
        nvarchar semester_name UK
        date start_date
        date end_date
    }

    SCORES {
        varchar student_id PK,FK
        varchar subject_id PK,FK
        varchar semester_id PK,FK
        decimal attendance_score
        decimal midterm_score
        decimal final_score
    }

    USERS {
        int user_id PK
        varchar username UK
        varchar password_hash
        nvarchar full_name
        varchar role
        bit is_active
        varchar student_id FK
    }

    ACTIVITY_LOGS {
        bigint log_id PK
        int user_id FK
        varchar action
        varchar table_name
        varchar record_id
        datetime2 created_at
    }
```

### Mô tả các bảng

| Bảng | Ý nghĩa | Khóa chính | Khóa ngoại |
|---|---|---|---|
| `faculties` | Khoa | `faculty_id` | — |
| `classes` | Lớp | `class_id` | `faculty_id` → `faculties` |
| `students` | Sinh viên | `student_id` | `class_id` → `classes` |
| `subjects` | Môn học | `subject_id` | — |
| `semesters` | Học kỳ | `semester_id` | — |
| `scores` | Điểm | `student_id`, `subject_id`, `semester_id` | `student_id` → `students`, `subject_id` → `subjects`, `semester_id` → `semesters` |
| `users` | Tài khoản | `user_id` | `student_id` → `students` (chỉ tài khoản sinh viên) |
| `activity_logs` | Nhật ký thao tác | `log_id` | `user_id` → `users` |

View `vw_score_details` tính điểm tổng kết và điểm chữ; `vw_semester_gpa` tính điểm trung bình học kỳ thang 4. Các giá trị này không lưu trong bảng.

**Ràng buộc chính:**
- Không xóa được khoa còn lớp, lớp còn sinh viên, môn hoặc học kỳ đã có điểm (`ON DELETE NO ACTION`).
- Xóa sinh viên thì xóa luôn điểm của sinh viên đó (`ON DELETE CASCADE`), còn tài khoản thì bỏ liên kết (`ON DELETE SET NULL`) và không đăng nhập được nữa.
- Mỗi sinh viên có nhiều nhất một tài khoản (*filtered unique index*), chỉ tài khoản quyền Sinh viên mới có `student_id`.
- `CHECK`: điểm trong khoảng 0–10, số tín chỉ 1–10, tổng hệ số chuyên cần và giữa kỳ dưới 100, ngày kết thúc học kỳ sau ngày bắt đầu, năm khóa ≥ 2000, giới tính và vai trò thuộc danh sách cho phép.
- Tên đăng nhập, tên khoa, tên môn và tên học kỳ là duy nhất (`UNIQUE`). Email sinh viên cũng duy nhất, nhưng dùng *filtered unique index* (`WHERE email IS NOT NULL`) để nhiều sinh viên có thể để trống email.
- Cột chứa tiếng Việt dùng kiểu `NVARCHAR`, CSDL dùng collation `Vietnamese_CI_AS`.

---

## ✅ Chức năng

Ký hiệu: ✅ xong.

| Mã | Chức năng | Loại | Người làm | Trạng thái |
|---|---|---|---|---|
| 1.1 | Đăng nhập, đăng xuất | Bắt buộc | Sơn | ✅ |
| 1.2 | Đổi mật khẩu | Mở rộng | Sơn | ✅ |
| 1.3 | Quản lý tài khoản, phân quyền | Mở rộng | Sơn | ✅ |
| 1.4 | Nhật ký thao tác | Mở rộng | Sơn | ✅ |
| 1.5 | Sao lưu, phục hồi CSDL | Mở rộng | Huy | ✅ |
| 2.1 | Quản lý khoa | Bắt buộc | Huy | ✅ |
| 2.2 | Quản lý lớp | Bắt buộc | Huy | ✅ |
| 2.3 | Xem sinh viên theo lớp | Bắt buộc | Huy | ✅ |
| 3.1 | Thêm, sửa, xóa sinh viên | Bắt buộc | Huy | ✅ |
| 3.2 | Tìm kiếm nhiều điều kiện | Bắt buộc | Huy | ✅ |
| 3.3 | Ảnh sinh viên | Mở rộng | Huy | ✅ |
| 3.4 | Nhập từ Excel | Mở rộng | Huy | ✅ |
| 3.5 | Xuất Excel | Mở rộng | Huy | ✅ |
| 4.1 | Quản lý môn học | Bắt buộc | Sơn | ✅ |
| 4.2 | Quản lý học kỳ | Bắt buộc | Sơn | ✅ |
| 5.1 | Nhập, sửa, xóa điểm | Bắt buộc | Sơn | ✅ |
| 5.2 | Tính điểm tổng kết, điểm chữ | Bắt buộc | Sơn | ✅ |
| 5.3 | Tìm và lọc điểm | Bắt buộc | Sơn | ✅ |
| 5.4 | In phiếu điểm PDF | Mở rộng | Sơn | ✅ |
| 6.1 | Số liệu tổng quan | Mở rộng | Huy | ✅ |
| 6.2 | Biểu đồ theo lớp, môn, học kỳ | Mở rộng | Huy | ✅ |
| 6.3 | Cảnh báo học tập | Mở rộng | Sơn | ✅ |

### Quy tắc nghiệp vụ

- **Phân quyền:** quản trị làm được mọi việc. Người dùng được thêm, sửa sinh viên và điểm, xem các danh mục, không được xóa. Sinh viên chỉ xem và tải bảng điểm của chính mình, không thấy màn hình nào khác.
- **Tài khoản:** không xóa mà chỉ khóa, vì nhật ký vẫn cần tên người thao tác. Quản trị không tự khóa và không tự bỏ quyền của mình được. Mật khẩu từ 6 đến 64 ký tự, không được toàn khoảng trắng. Tài khoản bị khóa hoặc đổi quyền khi đang mở chương trình thì ở lần tải hoặc lưu dữ liệu kế tiếp phải đăng nhập lại.
- **Nhật ký:** ghi đăng nhập, đăng xuất, thêm, sửa, xóa, nhập Excel, khóa và mở khóa tài khoản, đổi và đặt lại mật khẩu, sao lưu, phục hồi. Chỉ quản trị xem được, không ai sửa hay xóa được trong chương trình.
- **Học kỳ:** bắt đầu từ năm 2000 đến 5 năm tới, dài không quá 1 năm, không được trùng thời gian với học kỳ khác.
- **Nhập điểm** cho sinh viên đã tốt nghiệp, thôi học, hoặc cho học kỳ bắt đầu trước năm nhập học của lớp thì chương trình hỏi lại trước khi lưu.
- **Điểm tổng kết** = chuyên cần × hệ số + giữa kỳ × hệ số + cuối kỳ × hệ số còn lại, làm tròn 1 chữ số. Thiếu một điểm thành phần thì chưa có điểm tổng kết.
- **Điểm chữ:** A từ 8,5 · B từ 7,0 · C từ 5,5 · D từ 4,0 · F dưới 4,0. Thang 4 tương ứng: 4, 3, 2, 1, 0.
- **Đổi hệ số hoặc tín chỉ của môn đã có điểm** sẽ tính lại điểm của cả các học kỳ cũ, chương trình hỏi lại trước khi lưu.
- **Tài khoản sinh viên:** quản trị tạo ở màn hình Tài khoản, chọn quyền Sinh viên rồi chọn sinh viên trong danh sách (chỉ hiện người chưa có tài khoản), họ tên tự lấy theo hồ sơ và tự đổi khi hồ sơ được sửa. Bảng điểm sinh viên tự tải không có chỗ ký, có ghi chú là bản tham khảo.
- **Phiếu điểm:** in một học kỳ hoặc tất cả. Điểm tích lũy tính môn học lại một lần, lấy lần có điểm cao nhất.
- **Cảnh báo học tập:** điểm trung bình học kỳ dưới 0,8 ở học kỳ đầu (học kỳ sớm nhất sinh viên có điểm) hoặc dưới 1,0 ở các học kỳ sau. Không tính sinh viên đã tốt nghiệp, thôi học.

### Phím tắt

| Phím        | Chức năng                    |
|-------------|------------------------------|
| `Enter`     | Đăng nhập / Tìm kiếm         |
| `Ctrl + 1..9` | Chuyển màn hình theo thứ tự bên trái |
| `F5`        | Làm mới dữ liệu tab hiện tại |
| `Alt + T / S / X / M` | Thêm / Sửa / Xóa / Làm mới form |
| `Ctrl + D`  | Đổi mật khẩu                 |
| `Ctrl + B`  | Sao lưu và phục hồi (quản trị) |
| `Ctrl + L`  | Đăng xuất                    |
| `Ctrl + Q`  | Thoát                        |
| `F1`        | Giới thiệu                   |

---

## 📋 Đối chiếu yêu cầu đề bài

| Yêu cầu | Cách đáp ứng trong mã nguồn |
|---|---|
| ≥ 4 bảng, có PK, FK, dữ liệu mẫu | 8 bảng trong `database/schema.sql` |
| Không lưu dữ liệu bằng file / dữ liệu tĩnh | Mọi dữ liệu đọc/ghi qua DAO ↔ SQL Server |
| Dùng `PreparedStatement` | Tất cả câu lệnh trong `dao/` |
| Đóng kết nối, giải phóng tài nguyên | `try-with-resources` cho `Connection`, `PreparedStatement`, `ResultSet` |
| Không viết SQL trong lớp giao diện | SQL chỉ nằm trong package `dao` |
| JTable có tiêu đề cột, căn chỉnh, chọn dòng để sửa/xóa, tự làm mới | `UiUtil.setupTable`, `CrudPanel` |
| JOptionPane thông báo + xác nhận xóa | `MessageUtil.info/warning/error/confirmDelete` |
| Không để chương trình tắt đột ngột | `try/catch` ở từng thao tác + `DefaultUncaughtExceptionHandler` trong `Main` |
| Chạy độc lập sau khi cấu hình CSDL | File `.jar` + `db.properties` đặt cạnh file `.jar` |

---

## 📐 Quy ước viết code

- Tên lớp **PascalCase** (`StudentDAO`), biến/hàm **camelCase** (`findById`), hằng số **UPPER_SNAKE_CASE**.
- Đặt tên control theo tiền tố: `txt` (JTextField), `cbo` (JComboBox), `btn` (JButton), `tbl` (JTable), `mnu` (JMenu).
- **Không** viết SQL trong `view`. View gọi DAO, DAO trả về Model.
- Luôn dùng `PreparedStatement` + `try-with-resources`.
- DAO ném `SQLException`, View bắt và hiển thị bằng `MessageUtil.dbError(...)`.
- Kiểm tra dữ liệu bằng `Validator` trước khi gọi DAO.
- Chú thích (Javadoc) cho lớp và những đoạn xử lý quan trọng.

### Thêm một màn hình quản lý mới

1. Viết `search / insert / update / delete` trong lớp DAO, làm theo `FacultyDAO`.
2. Viết lớp kế thừa `CrudPanel`, làm theo `FacultyPanel`: ghi đè `createForm / fillForm / clearForm / readForm / insert / update / delete`. Nút lệnh, bảng, xác nhận xóa và báo lỗi đã có sẵn trong `CrudPanel`.
3. Ghi đè `tableName()` và `recordId()`, `CrudPanel` sẽ tự ghi nhật ký thao tác.
4. Giới hạn quyền bằng `canEdit()` và `canDelete()`.
5. Cần ô lọc thì ghi đè `loadLists()` và `createFilters()`, làm theo `StudentPanel`.
6. Thêm màn hình vào `MainFrame.initTabs()`.

---

## 🗓 Kế hoạch thực hiện

| Tuần | Huy | Đỗ Minh Sơn | Kết quả cuối tuần |
|---|---|---|---|
| 1 | Lập kế hoạch, tạo nhánh Git | Khảo sát, viết mô tả bài toán | Đề tài được duyệt |
| 2 | Chốt ERD, mô tả bảng | Chốt chức năng, phân quyền | Kiểm tra lần 1 |
| 3 | Chạy schema.sql, đọc khung project | Chạy schema.sql, đọc khung project | Cả hai máy chạy được chương trình |
| 4 | Thêm lớp, sinh viên | Thêm môn, học kỳ, điểm | Dữ liệu đi qua JDBC |
| 5 | Sửa, xóa, lọc, kiểm tra dữ liệu | Sửa, xóa, lọc, kiểm tra dữ liệu | Kiểm tra lần 2: CRUD đầy đủ |
| 6 | Ảnh, Excel, thống kê, biểu đồ, sao lưu | Tài khoản, nhật ký, phiếu điểm PDF, cảnh báo, đổi mật khẩu | Chương trình hoàn chỉnh, kiểm thử chéo |
| 7 | Chương 2, 3, 4; đóng gói .jar; video | Chương 1, 3, kết luận; slide | Đủ hồ sơ nộp |
| 8 | Demo phần mình | Demo phần mình | Kiểm tra lần 3 và bảo vệ |

### Cấu trúc báo cáo

1. **Chương 1:** Khảo sát bài toán và phân tích yêu cầu (bài toán, đối tượng quản lý, chức năng, dữ liệu vào/ra)
2. **Chương 2:** Thiết kế cơ sở dữ liệu (lược đồ, mô tả bảng, PK/FK) → lấy từ mục [Thiết kế CSDL](#-thiết-kế-cơ-sở-dữ-liệu)
3. **Chương 3:** Thiết kế và xây dựng chương trình (cấu trúc project, giao diện, chức năng, đoạn mã tiêu biểu)
4. **Chương 4:** Kiểm thử và đánh giá (test case, kết quả, hạn chế, hướng phát triển)
5. **Kết luận**

---

## 👥 Phân công nhóm

| STT | Họ tên | MSSV | Nhiệm vụ |
|---|---|---|---|
| 1 | Huy |  | Khoa, lớp, sinh viên, Excel, thống kê, biểu đồ, sao lưu; báo cáo chương 2, 4 |
| 2 | Đỗ Minh Sơn |  | Đăng nhập, tài khoản, nhật ký, môn học, học kỳ, điểm, phiếu điểm, cảnh báo học tập; báo cáo chương 1, kết luận |

Chương 3 mỗi người viết phần mình làm.

---|---|---|---|
| 1 |  |  | Trưởng nhóm, CSDL, đăng nhập & phân quyền, báo cáo chương 1–2 |
| 2 |  |  | Quản lý Lớp + Môn học (DAO + Panel) |
| 3 |  |  | Quản lý Điểm + thống kê / biểu đồ |
| 4 |  |  | Xuất Excel, quản lý tài khoản, kiểm thử, slide |

---

*Học phần Công nghệ Java*
