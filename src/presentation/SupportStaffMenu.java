package presentation;

import model.*;
import service.*;
import util.InputUtil;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Lớp Menu cho Nhân viên hỗ trợ (Support Staff)
 * Xem phiếu đặt được phân công, cập nhật trạng thái chuẩn bị
 */
public class SupportStaffMenu {
    private User currentUser; // user dang dang nhap
    private UserService userService; // service xu ly user
    private RoomService roomService; // service xu ly phong
    private BookingService bookingService; // service xu ly booking
    private DateTimeFormatter dateFormatter; // dinh dang ngay gio

    public SupportStaffMenu(User user) {
        this.currentUser = user; // gan user hien tai
        this.userService = new UserService(); // khoi tao userService
        this.roomService = new RoomService(); // khoi tao roomService
        this.bookingService = new BookingService(); // khoi tao bookingService
        this.dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"); // format ngay gio
    }

    /**
     * Hiển thị menu chính của nhân viên hỗ trợ
     */
    public void showMenu() {
        while (true) { // loop menu lien tuc
            System.out.println("\n========================================");
            System.out.println("  MENU NHÂN VIÊN HỖ TRỢ");
            System.out.println("========================================");
            System.out.println("Xin chào: " + currentUser.getFullname()); // hien ten user

            List<Booking> myBookings = bookingService.getBookingsBySupportStaff(currentUser.getId()); // lay booking cua user
            System.out.println("Số phiếu đặt được phân công: " + myBookings.size()); // hien so luong

            System.out.println("\n-- Chức năng --");
            System.out.println("1. Xem danh sách phiếu đặt được phân công");
            System.out.println("2. Cập nhật trạng thái chuẩn bị");
            System.out.println("3. Cập nhật hồ sơ cá nhân");
            System.out.println("4. Đăng xuất");

            int choice = InputUtil.inputChoice("\nNhập lựa chọn: ", 1, 4); // nhap lua chon

            switch (choice) {
                case 1:
                    viewMyAssignedBookings(); // goi ham xem booking
                    break;
                case 2:
                    updateBookingStatus(); // goi ham cap nhat trang thai
                    break;
                case 3:
                    showProfileUpdate(); // goi ham cap nhat profile
                    break;
                case 4:
                    System.out.println(" Đã đăng xuất. Tạm biệt!");
                    return; // thoat menu
            }
        }
    }

    // XEM PHIẾU ĐẶT ĐƯỢC PHÂN CÔNG
    private void viewMyAssignedBookings() {
        List<Booking> bookings = bookingService.getBookingsBySupportStaff(currentUser.getId()); // lay booking

        if (bookings.isEmpty()) { // neu rong
            System.out.println("\nLỗi: Bạn chưa được phân công phiếu đặt nào!");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
            return;
        }

        System.out.println("\n========================================");
        System.out.println("  DANH SÁCH PHIẾU ĐẶT ĐƯỢC PHÂN CÔNG");
        System.out.println("========================================");

        for (Booking booking : bookings) { // duyet danh sach
            Room room = roomService.getRoomById(booking.getRoomId()); // lay room
            User employee = userService.getUserById(booking.getUserId()); // lay user

            System.out.println("\nPhiếu ID: " + booking.getId());
            System.out.println("   Nhân viên: " + (employee != null ? employee.getFullname() : "N/A"));
            System.out.println("   Phòng: " + (room != null ? room.getName() : "N/A"));
            System.out.println("   Từ: " + booking.getStartTime().format(dateFormatter));
            System.out.println("   Đến: " + booking.getEndTime().format(dateFormatter));
            System.out.println("   Số người: " + booking.getParticipantCount());
            System.out.println("   Trạng thái booking: " + booking.getStatus());
            System.out.println("   Trạng thái chuẩn bị: " + booking.getPreparationStatus());

            if (booking.getPreparationNote() != null && !booking.getPreparationNote().isEmpty()) { // neu co ghi chu chuan bi
                System.out.println("   Ghi chú chuẩn bị: " + booking.getPreparationNote());
            }
            if (booking.getNotes() != null && !booking.getNotes().isEmpty()) { // neu co ghi chu booking
                System.out.println("   Ghi chú đặt phòng: " + booking.getNotes());
            }
        }

        InputUtil.inputString("\nNhấn Enter để tiếp tục...");
    }

    // CẬP NHẬT TRẠNG THÁI CHUẨN BỊ
    private void updateBookingStatus() {
        List<Booking> bookings = bookingService.getBookingsBySupportStaff(currentUser.getId()); // lay booking

        if (bookings.isEmpty()) {
            System.out.println("\nLỗi: Bạn chưa được phân công phiếu đặt nào!");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
            return;
        }

        System.out.println("\n========================================");
        System.out.println("  CẬP NHẬT TRẠNG THÁI CHUẨN BỊ ");
        System.out.println("========================================");
        System.out.println("\nDanh sách phiếu đặt:");

        for (Booking booking : bookings) { // hien danh sach
            Room room = roomService.getRoomById(booking.getRoomId());
            System.out.println("   ID: " + booking.getId() + " | " +
                    (room != null ? room.getName() : "N/A") +
                    " | Từ: " + booking.getStartTime().format(dateFormatter));
        }

        int bookingId = InputUtil.inputPositiveInt("\nChọn ID phiếu đặt cần cập nhật: "); // nhap id

        Booking booking = bookingService.getBookingById(bookingId); // lay booking

        if (booking == null || booking.getSupportStaffId() == null || booking.getSupportStaffId() != currentUser.getId()) { // check hop le
            System.out.println("Lỗi: Phiếu đặt không tồn tại hoặc không được phân công cho bạn!");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
            return;
        }

        System.out.println("\nChọn trạng thái chuẩn bị:");
        System.out.println("1. Preparing (Đang chuẩn bị)");
        System.out.println("2. Ready (Sẵn sàng)");
        System.out.println("3. Missing Equipment (Thiếu thiết bị)");
        int choice = InputUtil.inputChoice("Chọn trạng thái: ", 1, 3); // chon

        String preparationStatus;
        switch (choice) { // map lua chon -> string
            case 1:
                preparationStatus = "Preparing";
                break;
            case 2:
                preparationStatus = "Ready";
                break;
            case 3:
                preparationStatus = "Missing Equipment";
                break;
            default:
                preparationStatus = "Preparing";
        }

        String additionalNotes = InputUtil.inputOptionalString("Ghi chú thêm (có thể để trống): "); // nhap note

        if (bookingService.updatePreparationInfo(bookingId, preparationStatus, additionalNotes)) { // update db
            System.out.println("Thành công: Cập nhật trạng thái chuẩn bị thành công!");
            System.out.println("   Trạng thái: " + preparationStatus);
        } else {
            System.out.println("Lỗi: Cập nhật trạng thái thất bại!");
        }

        InputUtil.inputString("\nNhấn Enter để tiếp tục...");
    }

    //  CẬP NHẬT HỒ SƠ
    private void showProfileUpdate() {
        System.out.println("\n========================================");
        System.out.println("  CẬP NHẬT HỒ SƠ CÁ NHÂN");
        System.out.println("========================================");
        System.out.println("\nThông tin hiện tại:");
        System.out.println("   Họ và tên: " + currentUser.getFullname());
        System.out.println("   Điện thoại: " + currentUser.getPhone());
        System.out.println("   Phòng ban: " + currentUser.getDepartment());

        System.out.println("\n-- Menu cập nhật --");
        System.out.println("1. Cập nhật thông tin cá nhân");
        System.out.println("2. Đổi mật khẩu");
        System.out.println("0. Quay lại");

        int choice = InputUtil.inputChoice("\nNhập lựa chọn: ", 0, 2); // nhap lua chon

        switch (choice) {
            case 1:
                updateProfile(); // cap nhat thong tin
                break;
            case 2:
                changePassword(); // doi mk
                break;
        }
    }

    private void updateProfile() {
        String fullname = InputUtil.inputFullName("Họ và tên mới: "); // nhap ten
        String phone = InputUtil.inputPhone("Số điện thoại mới: "); // nhap sdt
        String department = InputUtil.inputNonEmptyString("Phòng ban mới: "); // nhap phong ban

        if (userService.updateProfile(currentUser.getId(), fullname, phone, department)) { // update db
            System.out.println("Thành công: Cập nhật hồ sơ thành công!");
            currentUser.setFullname(fullname); // update object
            currentUser.setPhone(phone);
            currentUser.setDepartment(department);
        } else {
            System.out.println("Lỗi: Cập nhật hồ sơ thất bại!");
        }

        InputUtil.inputString("\nNhấn Enter để tiếp tục...");
    }

    private void changePassword() {
        String oldPassword = InputUtil.inputPasswordMasked("Mật khẩu cũ: "); // nhap mk cu
        String newPassword = InputUtil.inputPasswordMasked("Mật khẩu mới: "); // mk moi
        String confirmPassword = InputUtil.inputPasswordMasked("Xác nhận mật khẩu mới: "); // confirm

        if (!newPassword.equals(confirmPassword)) { // check trung
            System.out.println("Lỗi: Mật khẩu xác nhận không khớp!");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
            return;
        }

        if (userService.changePassword(currentUser.getId(), oldPassword, newPassword)) { // doi mk
            System.out.println("Thành công: Đổi mật khẩu thành công!");
        } else {
            System.out.println("Lỗi: Đổi mật khẩu thất bại!");
        }

        InputUtil.inputString("\nNhấn Enter để tiếp tục...");
    }
}