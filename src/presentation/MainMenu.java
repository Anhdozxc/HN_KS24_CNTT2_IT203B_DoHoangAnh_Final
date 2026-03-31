package presentation;

import model.User;
import service.UserService;
import util.InputUtil;

/**
 * Lớp Menu chính - Giao diện đăng ký, đăng nhập và điều hướng theo vai trò
 * Luồng: showMainMenu() -> register/login -> menu theo vai trò (Employee, Support, Admin)
 */
public class MainMenu {
    // Service xử lý logic user
    private UserService userService;

    public MainMenu() {
        this.userService = new UserService();
    }

    // Hiển thị menu chính - lặp để người dùng chọn
    // Lựa chọn: 1.Đăng ký, 2.Đăng nhập, 3.Thoát
    public void showMainMenu() {
        while (true) {
            System.out.println("\n========================================");
            System.out.println("  HỆ THỐNG QUẢN LÝ ĐẶT PHÒNG HỌP");
            System.out.println("  VÀ DỊCH VỤ VĂN PHÒNG");
            System.out.println("========================================");
            System.out.println("\nMENU CHÍNH:");
            System.out.println("1. Đăng ký tài khoản (nhân viên)");
            System.out.println("2. Đăng nhập");
            System.out.println("3. Thoát chương trình");

            int choice = InputUtil.inputChoice("\nNhập lựa chọn: ", 1, 3);

            switch (choice) {
                case 1:
                    showRegisterMenu();
                    break;
                case 2:
                    showLoginMenu();
                    break;
                case 3:
                    System.out.println(" Cảm ơn đã sử dụng hệ thống. Tạm biệt!");
                    System.exit(0);
                    break;
            }
        }
    }

    // Menu đăng ký tài khoản mới
    // Logic: kiểm tra username trùng, kiểm tra mật khẩu khớp, validation dữ liệu
    private void showRegisterMenu() {
        System.out.println("\n========================================");
        System.out.println("  ĐĂNG KÝ TÀI KHOẢN NHÂN VIÊN");
        System.out.println("========================================");

        // Kiểm tra username trùng trước - lặp đến khi không trùng
        String username = "";
        while (true) {
            username = InputUtil.inputUsername("\nTên đăng nhập (3-20 ký tự): ");
            if (userService.usernameExists(username)) {
                System.out.println("Lỗi: Username đã tồn tại! Vui lòng chọn username khác.");
            } else {
                break;
            }
        }

        // Kiểm tra mật khẩu khớp - lặp đến khi khớp
        String password = "";
        while (true) {
            password = InputUtil.inputPasswordMasked("Mật khẩu (tối thiểu 6 ký tự): ");
            String passwordConfirm = InputUtil.inputPasswordMasked("Xác nhận mật khẩu: ");

            if (!password.equals(passwordConfirm)) {
                System.out.println("Lỗi: Mật khẩu xác nhận không khớp! Vui lòng nhập lại.");
            } else {
                break;
            }
        }

        // Nhập thông tin cá nhân
        String fullname = InputUtil.inputFullName("Họ và tên: ");
        String phone = InputUtil.inputPhone("Số điện thoại (10 chữ số): ");
        String department = InputUtil.inputNonEmptyString("Phòng ban: ");

        // Gọi service để đăng ký
        if (userService.registerEmployee(username, password, fullname, phone, department)) {
            System.out.println("Thành công: Đăng ký thành công! Vui lòng đăng nhập.");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
        } else {
            System.out.println("Lỗi: Đăng ký thất bại! Vui lòng kiểm tra lại thông tin.");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
        }
    }

    // Menu đăng nhập - kiểm tra username, mật khẩu
    // Sau đăng nhập: chuyển hướng đến menu theo vai trò (Employee, Support, Admin)
    private void showLoginMenu() {
        System.out.println("\n========================================");
        System.out.println("  ĐĂNG NHẬP");
        System.out.println("========================================");

        String username = InputUtil.inputNonEmptyString("\nTên đăng nhập: ");
        String password = InputUtil.inputPasswordMasked("Mật khẩu: ");

        // Gọi service để đăng nhập
        User user = userService.login(username, password);

        if (user != null) {
            // Đăng nhập thành công - chuyển hướng theo vai trò
            switch (user.getRole()) {
                case "EMPLOYEE":
                    // Menu cho nhân viên: đặt phòng, xem booking
                    EmployeeMenu employeeMenu = new EmployeeMenu(user);
                    employeeMenu.showMenu();
                    break;
                case "SUPPORT_STAFF":
                    // Menu cho nhân viên hỗ trợ: chuẩn bị phòng, kiểm tra thiết bị
                    SupportStaffMenu supportMenu = new SupportStaffMenu(user);
                    supportMenu.showMenu();
                    break;
                case "ADMIN":
                    // Menu cho admin: duyệt phòng, quản lý người dùng, phân công
                    AdminMenu adminMenu = new AdminMenu(user);
                    adminMenu.showMenu();
                    break;
                default:
                    System.out.println("Lỗi: Vai trò không xác định!");
            }
        } else {
            // Đăng nhập thất bại - quay lại menu chính
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
        }
    }

    // Điểm vào chương trình
    public static void main(String[] args) {
        MainMenu mainMenu = new MainMenu();
        mainMenu.showMainMenu();
    }
}