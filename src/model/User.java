package model;

import java.time.LocalDateTime;

/**
 * Đại diện cho một người dùng trong hệ thống
 * Vai trò: EMPLOYEE (nhân viên), SUPPORT_STAFF (hỗ trợ), ADMIN (quản trị)
 * Trạng thái: ACTIVE (khóa) , INACTIVE (khóa)
 */
public class User {
    // ID của người dùng (tự tăng từ database)
    private int id;
    // Tên đăng nhập (duy nhất)
    private String username;
    // Mật khẩu (đã mã hóa SHA-256)
    private String password;
    // Vai trò: EMPLOYEE / SUPPORT_STAFF / ADMIN
    private String role;
    // Họ và tên
    private String fullname;
    // Số điện thoại
    private String phone;
    // Phòng ban
    private String department;
    // Trạng thái: ACTIVE / INACTIVE (vô hiệu hóa)
    private String status;
    // Ngày tạo tài khoản
    private LocalDateTime createdDate;


    // Constructor khi thêm user mới (id và createdDate sinh từ database)
    public User(String username, String password, String role, String fullname, 
                String phone, String department) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullname = fullname;
        this.phone = phone;
        this.department = department;
        // Mặc định trạng thái = "ACTIVE" (tài khoản hoạt động)
        this.status = "ACTIVE";
    }

    // Constructor đầy đủ khi lấy từ database
    public User(int id, String username, String password, String role, String fullname,
                String phone, String department, String status, LocalDateTime createdDate) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullname = fullname;
        this.phone = phone;
        this.department = department;
        this.status = status;
        this.createdDate = createdDate;
    }

    // Getter/Setter cho tất cả thuộc tính
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getFullname() { return fullname; }
    public String getPhone() { return phone; }
    public String getDepartment() { return department; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedDate() { return createdDate; }

    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setFullname(String fullname) { this.fullname = fullname; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setDepartment(String department) { this.department = department; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    // In thông tin người dùng dưới dạng chuỗi
    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', role='" + role + 
               "', fullname='" + fullname + "', phone='" + phone + 
               "', department='" + department + "', status='" + status + "'}";
    }
}
