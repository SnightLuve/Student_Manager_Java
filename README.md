# 🎓 Hệ thống Quản lý Sinh viên

> Bài tập lớn học phần **Công nghệ Java** — Ứng dụng desktop xây dựng bằng **Java Swing + JDBC + SQL Server**.

Ứng dụng giúp phòng giáo vụ quản lý **khoa, lớp, sinh viên, môn học và điểm**; có đăng nhập, phân quyền quản trị/người dùng, tìm kiếm, kiểm tra dữ liệu nhập và xử lý lỗi đầy đủ.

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
sqlcmd -S localhost -U sa -P mat_khau -i database/schema.sql
```

File này tạo CSDL `student_manager`, 6 bảng và dữ liệu mẫu.
⚠️ Chạy lại file sẽ **xóa và tạo lại** toàn bộ dữ liệu.

### 4. Cấu hình kết nối

Sửa file [src/main/resources/db.properties](src/main/resources/db.properties):

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=student_manager;encrypt=true;trustServerCertificate=true
db.user=sa
db.password=mat_khau_sa_cua_ban
```

Nếu dùng instance có tên như `SQLEXPRESS` mà không cố định cổng 1433, viết `localhost\\SQLEXPRESS` thay cho `localhost:1433` và bật dịch vụ *SQL Server Browser*.

### 5. Chạy chương trình

**Cách 1 – Trong IDE:** mở thư mục dự án như một Maven project, chạy lớp `com.studentmanager.Main`.

**Cách 2 – Dòng lệnh:**

```bash
mvn clean package          # build ra target/student-manager.jar
java -jar target/student-manager.jar
```

**Chạy file .jar trên máy khác:** chép `student-manager.jar` sang máy đó, đặt thêm một file `db.properties` **cùng thư mục** với file .jar. File cấu hình bên ngoài sẽ được ưu tiên dùng, nên không cần build lại.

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
| `user`        | `user123`  | Người dùng     | Không được xóa sinh viên, không được sửa khoa |

Mật khẩu được lưu dạng băm **SHA-256**, không lưu bản rõ.

---

## 📁 Cấu trúc mã nguồn

Tổ chức theo **mô hình phân lớp** (Model – DAO – View):

```
Student_Manager/
├── pom.xml                         # Cấu hình Maven, thư viện, đóng gói .jar
├── database/
│   └── schema.sql                  # Tạo CSDL + dữ liệu mẫu
└── src/main/
    ├── java/com/studentmanager/
    │   ├── Main.java               # Điểm khởi chạy
    │   ├── model/                  # Lớp thực thể (ánh xạ bảng)
    │   │   ├── User.java
    │   │   ├── Faculty.java        # Khoa
    │   │   ├── ClassRoom.java      # Lớp
    │   │   ├── Student.java        # Sinh viên
    │   │   ├── Subject.java        # Môn học
    │   │   └── Score.java          # Điểm
    │   ├── dao/                    # Truy xuất CSDL — TOÀN BỘ câu lệnh SQL nằm ở đây
    │   │   ├── UserDAO.java
    │   │   ├── FacultyDAO.java
    │   │   ├── ClassRoomDAO.java
    │   │   ├── StudentDAO.java     # ⭐ DAO mẫu đầy đủ
    │   │   ├── SubjectDAO.java
    │   │   └── ScoreDAO.java
    │   ├── view/                   # Giao diện Swing (KHÔNG chứa SQL)
    │   │   ├── LoginFrame.java     # Đăng nhập
    │   │   ├── MainFrame.java      # Cửa sổ chính: menu, toolbar, tab, thanh trạng thái
    │   │   ├── ChangePasswordDialog.java
    │   │   ├── StudentPanel.java   # ⭐ Màn hình mẫu đầy đủ CRUD
    │   │   ├── FacultyPanel.java
    │   │   ├── ListOnlyPanel.java  # Màn hình tạm (chỉ xem) cho Lớp / Môn học / Điểm
    │   │   ├── FormHelper.java
    │   │   └── Refreshable.java
    │   └── util/                   # Tiện ích dùng chung
    │       ├── DBConnection.java   # Mở kết nối JDBC từ db.properties
    │       ├── PasswordUtil.java   # Băm mật khẩu SHA-256
    │       ├── Validator.java      # Kiểm tra dữ liệu nhập
    │       ├── ValidationException.java
    │       ├── MessageUtil.java    # JOptionPane + dịch lỗi SQL sang tiếng Việt
    │       ├── Session.java        # Người dùng đang đăng nhập
    │       └── UiUtil.java         # Theme, icon, cấu hình JTable
    └── resources/
        ├── db.properties           # Cấu hình kết nối CSDL
        └── images/                 # Ảnh, icon (đặt app.png để đổi icon chương trình)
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

    USERS {
        int user_id PK
        varchar username UK
        char password_hash
        varchar full_name
        enum role "ADMIN | USER"
    }
    FACULTIES {
        varchar faculty_id PK
        varchar faculty_name UK
    }
    CLASSES {
        varchar class_id PK
        varchar class_name
        smallint course_year
        varchar faculty_id FK
    }
    STUDENTS {
        varchar student_id PK
        varchar full_name
        enum gender
        date date_of_birth
        varchar email UK
        varchar phone
        varchar address
        varchar class_id FK
    }
    SUBJECTS {
        varchar subject_id PK
        varchar subject_name
        tinyint credits
    }
    SCORES {
        varchar student_id PK,FK
        varchar subject_id PK,FK
        varchar semester PK
        decimal score
    }
```

### Mô tả các bảng

| Bảng        | Ý nghĩa       | Khóa chính                              | Khóa ngoại                                   |
|-------------|---------------|-----------------------------------------|----------------------------------------------|
| `users`     | Tài khoản     | `user_id`                               | —                                            |
| `faculties` | Khoa          | `faculty_id`                            | —                                            |
| `classes`   | Lớp           | `class_id`                              | `faculty_id` → `faculties`                   |
| `students`  | Sinh viên     | `student_id`                            | `class_id` → `classes`                       |
| `subjects`  | Môn học       | `subject_id`                            | —                                            |
| `scores`    | Điểm          | (`student_id`, `subject_id`, `semester`) | `student_id` → `students`, `subject_id` → `subjects` |

**Ràng buộc chính:**
- Không xóa được khoa còn lớp, lớp còn sinh viên, môn đã có điểm (`ON DELETE NO ACTION`).
- Xóa sinh viên thì xóa luôn điểm của sinh viên đó (`ON DELETE CASCADE`).
- `CHECK`: điểm trong khoảng 0–10, số tín chỉ 1–10, năm khóa ≥ 2000, giới tính và vai trò thuộc danh sách cho phép.
- Tên đăng nhập và tên khoa là duy nhất (`UNIQUE`). Email sinh viên cũng duy nhất, nhưng dùng *filtered unique index* (`WHERE email IS NOT NULL`) để nhiều sinh viên có thể để trống email.
- Cột chứa tiếng Việt dùng kiểu `NVARCHAR`, CSDL dùng collation `Vietnamese_CI_AS`.

---

## ✅ Chức năng

Ký hiệu: ✅ đã có trong base · 🔲 nhóm cần làm tiếp

### Bắt buộc
| Chức năng | Trạng thái |
|---|---|
| Đăng nhập (kiểm tra tài khoản, báo sai, chỉ vào được khi đúng) | ✅ |
| Cửa sổ chính có tiêu đề, icon, menu, toolbar, thanh trạng thái | ✅ |
| Quản lý **Sinh viên**: thêm, sửa, xóa, hiển thị, tìm kiếm, làm mới form | ✅ |
| Quản lý **Khoa**: thêm, sửa, xóa, hiển thị, tìm kiếm | ✅ |
| Quản lý **Lớp**: thêm, sửa, xóa, tìm kiếm (hiện mới chỉ xem danh sách) | 🔲 |
| Quản lý **Môn học**: thêm, sửa, xóa, tìm kiếm (hiện mới chỉ xem danh sách) | 🔲 |
| Quản lý **Điểm**: nhập, sửa, xóa, tìm kiếm (hiện mới chỉ xem danh sách) | 🔲 |
| Hộp thoại xác nhận khi xóa | ✅ |
| Kiểm tra dữ liệu: bắt buộc, kiểu dữ liệu, email, SĐT, ngày, độ dài, trùng khóa | ✅ |
| Xử lý ngoại lệ: mất kết nối, sai tài khoản, trùng khóa, ràng buộc khóa ngoại, không tìm thấy | ✅ |

### Mở rộng
| Chức năng | Trạng thái |
|---|---|
| Phân quyền Quản trị / Người dùng | ✅ |
| Đổi mật khẩu | ✅ |
| Hiển thị thông tin người đăng nhập | ✅ |
| Mã hóa mật khẩu (SHA-256) | ✅ |
| Tìm kiếm kết hợp nhiều điều kiện + gần đúng (từ khóa + lọc lớp) | ✅ |
| Phím tắt (Ctrl+1..5, F5, Ctrl+L, Ctrl+Q, Alt+T/S/X/M) | ✅ |
| Giao diện co giãn theo cửa sổ, sắp xếp cột trên bảng | ✅ |
| Quản lý tài khoản (ADMIN thêm/xóa người dùng) | 🔲 |
| Thống kê điểm trung bình theo lớp/môn/học kỳ | 🔲 |
| Biểu đồ thống kê | 🔲 |
| Xuất Excel / PDF (gợi ý: Apache POI) | 🔲 |
| Icon cho các nút chức năng | 🔲 |

### Phím tắt

| Phím        | Chức năng                    |
|-------------|------------------------------|
| `Enter`     | Đăng nhập / Tìm kiếm         |
| `Ctrl + 1..5` | Chuyển tab Sinh viên / Khoa / Lớp / Môn học / Điểm |
| `F5`        | Làm mới dữ liệu tab hiện tại |
| `Alt + T / S / X / M` | Thêm / Sửa / Xóa / Làm mới form |
| `Ctrl + L`  | Đăng xuất                    |
| `Ctrl + Q`  | Thoát                        |
| `F1`        | Giới thiệu                   |

---

## 📋 Đối chiếu yêu cầu đề bài

| Yêu cầu | Cách đáp ứng trong mã nguồn |
|---|---|
| ≥ 4 bảng, có PK, FK, dữ liệu mẫu | 6 bảng trong `database/schema.sql` |
| Không lưu dữ liệu bằng file / dữ liệu tĩnh | Mọi dữ liệu đọc/ghi qua DAO ↔ SQL Server |
| Dùng `PreparedStatement` | Tất cả câu lệnh trong `dao/` |
| Đóng kết nối, giải phóng tài nguyên | `try-with-resources` cho `Connection`, `PreparedStatement`, `ResultSet` |
| Không viết SQL trong lớp giao diện | SQL chỉ nằm trong package `dao` |
| JTable có tiêu đề cột, căn chỉnh, chọn dòng để sửa/xóa, tự làm mới | `UiUtil.setupTable`, `StudentPanel` |
| JOptionPane thông báo + xác nhận xóa | `MessageUtil.info/warning/error/confirm` |
| Không để chương trình tắt đột ngột | `try/catch` ở từng thao tác + `DefaultUncaughtExceptionHandler` trong `Main` |
| Chạy độc lập sau khi cấu hình CSDL | File `.jar` + `db.properties` đặt cạnh file `.jar` |

---

## 📐 Quy ước viết code

- Tên lớp **PascalCase** (`StudentDAO`), biến/hàm **camelCase** (`findById`), hằng số **UPPER_SNAKE_CASE**.
- Đặt tên control theo tiền tố: `txt` (JTextField), `cbo` (JComboBox), `btn` (JButton), `tbl` (JTable), `mnu` (JMenu).
- **Không** viết SQL trong `view`. View gọi DAO, DAO trả về Model.
- Luôn dùng `PreparedStatement` + `try-with-resources`.
- DAO ném `SQLException`, View bắt và hiển thị bằng `MessageUtil.showDbError(...)`.
- Kiểm tra dữ liệu bằng `Validator` trước khi gọi DAO.
- Chú thích (Javadoc) cho lớp và những đoạn xử lý quan trọng.

### Thêm một màn hình quản lý mới (ví dụ: Môn học)

1. Viết đủ `search / existsById / insert / update / delete` trong `SubjectDAO`, làm theo `StudentDAO`.
2. Tạo `SubjectPanel` bằng cách sao chép `FacultyPanel` (đơn giản) hoặc `StudentPanel` (có combo box và tìm kiếm kết hợp), rồi đổi trường và DAO.
3. Trong `MainFrame.initTabs()`, thay `ListOnlyPanel` của tab đó bằng `new SubjectPanel()`.

---

## 🗓 Kế hoạch thực hiện

| Tuần | Nội dung | Sản phẩm | Trạng thái |
|---|---|---|---|
| 1 | Lập nhóm, chọn đề tài, phân công | Danh sách thành viên, đề tài, kế hoạch | 🔲 |
| 2 | Phân tích yêu cầu, thiết kế CSDL | Mô tả bài toán, danh sách chức năng, lược đồ CSDL | ✅ (bản nháp trong README) |
| 3 | Tạo CSDL, dựng project, thiết kế giao diện | `schema.sql`, khung project, Login + Main Form | ✅ |
| 4 | Kết nối JDBC, chức năng Thêm + Hiển thị | DAO + JTable | ✅ (Sinh viên, Khoa) |
| 5 | Sửa, xóa, tìm kiếm, kiểm tra dữ liệu, ngoại lệ | CRUD đầy đủ cho mọi bảng | 🔲 Lớp, Môn học, Điểm |
| 6 | Chức năng mở rộng, hoàn thiện giao diện, kiểm thử | Thống kê, xuất Excel, quản lý tài khoản... | 🔲 |
| 7 | Viết báo cáo, slide | Báo cáo, slide, file SQL, source, `.jar` | 🔲 |
| 8 | Bảo vệ | Demo + trả lời câu hỏi | 🔲 |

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
| 1 |  |  | Trưởng nhóm, CSDL, đăng nhập & phân quyền, báo cáo chương 1–2 |
| 2 |  |  | Quản lý Lớp + Môn học (DAO + Panel) |
| 3 |  |  | Quản lý Điểm + thống kê / biểu đồ |
| 4 |  |  | Xuất Excel, quản lý tài khoản, kiểm thử, slide |

---

*Học phần Công nghệ Java*
