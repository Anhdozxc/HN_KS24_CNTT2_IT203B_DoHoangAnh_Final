package presentation;

import model.*;
import service.*;
import util.InputUtil;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class EmployeeMenu {
    private User currentUser;
    private UserService userService;
    private RoomService roomService;
    private EquipmentService equipmentService;
    private ServiceService serviceService;
    private BookingService bookingService;
    private DateTimeFormatter dateFormatter;

    public EmployeeMenu(User user) {
        this.currentUser = user;
        this.userService = new UserService();
        this.roomService = new RoomService();
        this.equipmentService = new EquipmentService();
        this.serviceService = new ServiceService();
        this.bookingService = new BookingService();
        this.dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n========================================");
            System.out.println("  MENU NHÂN VIÊN");
            System.out.println("========================================");
            System.out.println("Xin chào: " + currentUser.getFullname());

            System.out.println("\n-- Các chức năng --");
            System.out.println("1. Đặt phòng mới");
            System.out.println("2. Xem lịch đặt phòng của tôi");
            System.out.println("3. Hủy lịch đặt phòng");
            System.out.println("4. Xem phòng khả dụng");
            System.out.println("5. Xem dịch vụ");
            System.out.println("6. Cập nhật thông tin cá nhân");
            System.out.println("7. Đăng xuất");

            int choice = InputUtil.inputChoice("\nNhập lựa chọn: ", 1, 7);

            switch (choice) {
                case 1:
                    createNewBooking();
                    break;
                case 2:
                    viewMyBookings();
                    break;
                case 3:
                    cancelBooking();
                    break;
                case 4:
                    viewAvailableRooms();
                    break;
                case 5:
                    viewAvailableServices();
                    break;
                case 6:
                    showProfileUpdate();
                    break;
                case 7:
                    System.out.println(" Đã đăng xuất. Tạm biệt!");
                    return;
            }
        }
    }

    private void createNewBooking() {
        System.out.println("\n===== ĐẶT PHÒNG MỚI =====");

        // BƯỚC 1: Nhập thời gian
        System.out.println("\nNhập thời gian đặt (định dạng: yyyy-MM-dd HH:mm)");
        LocalDateTime startTime = InputUtil.inputDateTime("Thời gian bắt đầu: ");
        LocalDateTime endTime = InputUtil.inputDateTime("Thời gian kết thúc: ");

        // BƯỚC 2: Lấy danh sách phòng trống (gọi BookingService)
        List<Room> availableRooms = bookingService.getAvailableRoomsByTime(startTime, endTime);
        if (availableRooms.isEmpty()) {
            System.out.println("Lỗi: Không có phòng trống trong khoảng thời gian này!");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
            return;
        }

        // BƯỚC 3: Hiển thị danh sách phòng trống
        System.out.println("\nCác phòng trống trong thời gian này:");
        for (Room r : availableRooms) {
            System.out.println("ID: " + r.getId() + " - " + r.getName() + 
                             " (Sức chứa: " + r.getCapacity() + ", Vị trí: " + r.getLocation() + ")");
        }

        // BƯỚC 4: Chọn phòng - kiểm tra phòng có trong danh sách trống không
        Room selectedRoom = null;
        while (selectedRoom == null) {
            int roomId = InputUtil.inputPositiveInt("\nChọn ID phòng: ");
            
            selectedRoom = roomService.getRoomById(roomId);
            if (selectedRoom == null) {
                System.out.println("Lỗi: Phòng không tồn tại! Vui lòng chọn lại.");
                continue;
            }
            
            // Kiểm tra phòng có trong danh sách trống hay không
            boolean roomInAvailableList = false;
            for (Room room : availableRooms) {
                if (room.getId() == roomId) {
                    roomInAvailableList = true;
                    break;
                }
            }
            if (!roomInAvailableList) {
                System.out.println("Lỗi: Phòng đã chọn không nằm trong danh sách phòng trống! Vui lòng chọn lại.");
                selectedRoom = null;
            }
        }

        // BƯỚC 5: Nhập số người - kiểm tra không vượt quá sức chứa
        System.out.println("\nSức chứa phòng: " + selectedRoom.getCapacity() + " người");
        int participantCount = 0;
        while (participantCount <= 0 || participantCount > selectedRoom.getCapacity()) {
            participantCount = InputUtil.inputPositiveInt("Số người tham dự: ");
            if (participantCount > selectedRoom.getCapacity()) {
                System.out.println("Lỗi: Số người vượt quá sức chứa phòng (" + selectedRoom.getCapacity() + ")! Vui lòng nhập lại.");
                participantCount = 0;
            }
        }

        // BƯỚC 6: Nhập ghi chú (tùy chọn)
        String notes = InputUtil.inputOptionalString("Ghi chú (có thể bỏ qua): ");

        // BƯỚC 7: Tạo booking (gọi BookingService)
        int bookingId = bookingService.createBooking(
                currentUser.getId(), selectedRoom.getId(), startTime, endTime, participantCount, 
                notes != null && !notes.isEmpty() ? notes : ""
        );

        if (bookingId <= 0) {
            System.out.println("Lỗi: Đặt phòng thất bại! Vui lòng kiểm tra lại thông tin.");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
            return;
        }

        System.out.println("\nThành công: Đặt phòng ID: " + bookingId);
        System.out.println("Trạng thái: PENDING (chờ duyệt)");

        // BƯỚC 8: Cho phép chọn thiết bị (tùy chọn)
        System.out.println("\n===== CHỌN THIẾT BỊ =====");
        List<Equipment> equipments = equipmentService.getAllEquipment();
        if (!equipments.isEmpty()) {
            System.out.println("Danh sách thiết bị:");
            for (Equipment eq : equipments) {
                System.out.println("ID: " + eq.getId() + " - " + eq.getName() + 
                                 " (Sẵn có: " + eq.getAvailableQuantity() + ")");
            }

            while (true) {
                int equipmentId = InputUtil.inputNonNegativeInt("\nChọn ID thiết bị (0 để bỏ qua): ");
                if (equipmentId == 0) break;

                int quantity = InputUtil.inputPositiveInt("Số lượng: ");
                
                if (bookingService.addEquipmentToBooking(bookingId, equipmentId, quantity)) {
                    System.out.println("Thêm thiết bị thành công!");
                } else {
                    System.out.println("Lỗi: Thêm thiết bị thất bại!");
                }

                String continueAdd = InputUtil.inputNonEmptyString("Thêm thiết bị khác? (y/n): ");
                if (!"y".equalsIgnoreCase(continueAdd)) break;
            }
        }

        // BƯỚC 9: Cho phép chọn dịch vụ (tùy chọn)
        System.out.println("\n===== CHỌN DỊCH VỤ =====");
        List<Service> services = serviceService.getAllServices();
        if (!services.isEmpty()) {
            System.out.println("Danh sách dịch vụ:");
            for (Service svc : services) {
                System.out.println("ID: " + svc.getId() + " - " + svc.getName() + 
                                 " (Giá: " + svc.getPrice() + ")");
            }

            while (true) {
                int serviceId = InputUtil.inputNonNegativeInt("\nChọn ID dịch vụ (0 để bỏ qua): ");
                if (serviceId == 0) break;

                int quantity = InputUtil.inputPositiveInt("Số lượng: ");
                
                if (bookingService.addServiceToBooking(bookingId, serviceId, quantity)) {
                    System.out.println("Thêm dịch vụ thành công!");
                } else {
                    System.out.println("Lỗi: Thêm dịch vụ thất bại!");
                }

                String continueAdd = InputUtil.inputNonEmptyString("Thêm dịch vụ khác? (y/n): ");
                if (!"y".equalsIgnoreCase(continueAdd)) break;
            }
        }

        System.out.println("\nĐặt phòng hoàn tất! Phiếu đặt đang chờ duyệt từ Admin.");
        InputUtil.inputString("\nNhấn Enter để tiếp tục...");
    }

    private void viewMyBookings() {
        System.out.println("\n===== LỊCH ĐẶT PHÒNG CỦA TÔI =====");
        
        List<Booking> bookings = bookingService.getBookingsByUserId(currentUser.getId());
        
        if (bookings.isEmpty()) {
            System.out.println("\nBạn chưa có phiếu đặt phòng nào");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
            return;
        }

        for (Booking booking : bookings) {
            Room room = roomService.getRoomById(booking.getRoomId());
            
            System.out.println("\n" + "-".repeat(50));
            System.out.println("ID: " + booking.getId());
            System.out.println("Phòng: " + (room != null ? room.getName() : "N/A"));
            System.out.println("Từ: " + booking.getStartTime().format(dateFormatter));
            System.out.println("Đến: " + booking.getEndTime().format(dateFormatter));
            System.out.println("Số người: " + booking.getParticipantCount());
            System.out.println("Trạng thái duyệt: " + getApprovalStatus(booking.getStatus()));
            System.out.println("Trạng thái chuẩn bị: " + getPreparationStatus(booking.getPreparationStatus()));
            if (booking.getPreparationNote() != null && !booking.getPreparationNote().isEmpty()) {
                System.out.println("Ghi chú chuẩn bị: " + booking.getPreparationNote());
            }
            if (booking.getNotes() != null && !booking.getNotes().isEmpty()) {
                System.out.println("Ghi chú đặt phòng: " + booking.getNotes());
            }
        }
        InputUtil.inputString("\nNhấn Enter để tiếp tục...");
    }

    // Day 4: Helper method để lấy trạng thái duyệt
    private String getApprovalStatus(String status) {
        if ("PENDING".equals(status)) {
            return "Chờ duyệt";
        } else if ("APPROVED".equals(status)) {
            return "Đã duyệt";
        } else if ("ASSIGNED".equals(status)) {
            return "Đã phân công";
        } else if ("REJECTED".equals(status)) {
            return "Từ chối";
        }
        return status;
    }

    // Day 4: Helper method để lấy trạng thái chuẩn bị
    private String getPreparationStatus(String preparationStatus) {
        if (preparationStatus == null || preparationStatus.isEmpty()) {
            return "Chưa cập nhật";
        }
        if (preparationStatus.equals("Preparing")) {
            return "Đang chuẩn bị";
        } else if (preparationStatus.equals("Ready")) {
            return "Sẵn sàng";
        } else if (preparationStatus.equals("Missing Equipment")) {
            return "Thiếu thiết bị";
        }
        return preparationStatus;
    }

    private void cancelBooking() {
        System.out.println("\n===== HỦY LỊCH ĐẶT PHÒNG =====");
        
        List<Booking> bookings = bookingService.getBookingsByUserId(currentUser.getId());
        
        // Lọc danh sách: chỉ hiển thị booking có thể hủy
        // Điều kiện: trạng thái là PENDING/APPROVED/ASSIGNED và chưa bắt đầu (startTime > now)
        List<Booking> cancellableBookings = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (Booking b : bookings) {
            if (("PENDING".equals(b.getStatus()) || "APPROVED".equals(b.getStatus()) || "ASSIGNED".equals(b.getStatus())) &&
                b.getStartTime().isAfter(now)) {
                cancellableBookings.add(b);
            }
        }
        
        if (cancellableBookings.isEmpty()) {
            System.out.println("Không có lịch đặt phòng có thể hủy (chỉ hủy được trước khi cuộc họp bắt đầu)!");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
            return;
        }

        System.out.println("Các lịch đặt có thể hủy:");
        for (Booking b : cancellableBookings) {
            Room room = roomService.getRoomById(b.getRoomId());
            System.out.println("ID: " + b.getId() + " - " + (room != null ? room.getName() : "N/A") +
                             " (" + b.getStartTime().format(dateFormatter) + ") - " + getApprovalStatus(b.getStatus()));
        }

        int bookingId = InputUtil.inputPositiveInt("\nNhập ID lịch cần hủy: ");
        
        // Kiểm tra booking có trong danh sách có thể hủy không
        Booking selectedBooking = null;
        for (Booking b : cancellableBookings) {
            if (b.getId() == bookingId) {
                selectedBooking = b;
                break;
            }
        }
        
        if (selectedBooking == null) {
            System.out.println("Lỗi: Phiếu đặt không tồn tại hoặc không thể hủy!");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
            return;
        }
        
        if (bookingService.cancelBooking(bookingId)) {
            System.out.println("Thành công: Đã hủy lịch đặt phòng!");
        } else {
            System.out.println("Lỗi: Hủy lịch thất bại!");
        }
        InputUtil.inputString("\nNhấn Enter để tiếp tục...");
    }

    private void viewAvailableRooms() {
        System.out.println("\n===== DANH SÁCH PHÒNG KHẢ DỤNG =====");

        System.out.println("Nhập khoảng thời gian cần kiểm tra (yyyy-MM-dd HH:mm)");
        LocalDateTime startTime = InputUtil.inputDateTime("Thời gian bắt đầu: ");
        LocalDateTime endTime = InputUtil.inputDateTime("Thời gian kết thúc: ");

        if (endTime.isBefore(startTime) || endTime.isEqual(startTime)) {
            System.out.println("Lỗi: Thời gian kết thúc phải sau thời gian bắt đầu!");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
            return;
        }

        List<Room> rooms = bookingService.getAvailableRoomsByTime(startTime, endTime);
        
        if (rooms.isEmpty()) {
            System.out.println("\nKhông có phòng trống trong khoảng thời gian đã chọn!");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
            return;
        }

        for (Room room : rooms) {
            System.out.println("\n" + "-".repeat(50));
            System.out.println("ID: " + room.getId());
            System.out.println("Tên: " + room.getName());
            System.out.println("Sức chứa: " + room.getCapacity() + " người");
            System.out.println("Vị trí: " + room.getLocation());
            System.out.println("Thiết bị cố định: " + room.getFixedEquipment());
            System.out.println("Trạng thái: " + room.getStatus());
        }
        InputUtil.inputString("\nNhấn Enter để tiếp tục...");
    }

    private void viewAvailableServices() {
        System.out.println("\n===== DANH SÁCH DỊCH VỤ =====");
        
        List<Service> services = serviceService.getAllServices();
        
        if (services.isEmpty()) {
            System.out.println("\nKhông có dịch vụ nào!");
            InputUtil.inputString("\nNhấn Enter để tiếp tục...");
            return;
        }

        for (Service service : services) {
            System.out.println("\n" + "-".repeat(50));
            System.out.println("ID: " + service.getId());
            System.out.println("Tên: " + service.getName());
            System.out.println("Giá: " + service.getPrice());
            System.out.println("Mô tả: " + service.getDescription());
            System.out.println("Trạng thái: " + service.getStatus());
        }
        InputUtil.inputString("\nNhấn Enter để tiếp tục...");
    }

    private void showProfileUpdate() {
        while (true) {
            System.out.println("\n===== CẬP NHẬT THÔNG TIN CÁ NHÂN =====");
            System.out.println("1. Cập nhật hồ sơ");
            System.out.println("2. Đổi mật khẩu");
            System.out.println("0. Quay lại");

            int choice = InputUtil.inputChoice("\nChọn: ", 0, 2);

            if (choice == 1) {
                updateProfile();
            } else if (choice == 2) {
                changePassword();
            } else {
                break;
            }
        }
    }

    private void updateProfile() {
        System.out.println("\n===== CẬP NHẬT HỒ SƠ =====");
        System.out.println("Tên hiện tại: " + currentUser.getFullname());
        System.out.println("Điện thoại hiện tại: " + currentUser.getPhone());
        System.out.println("Phòng ban hiện tại: " + currentUser.getDepartment());
        
        String name = InputUtil.inputFullName("Tên mới: ");
        String phone = InputUtil.inputPhone("Điện thoại mới: ");
        String department = InputUtil.inputNonEmptyString("Phòng ban mới: ");

        if (userService.updateProfile(currentUser.getId(), name, phone, department)) {
            System.out.println("Thành công: Cập nhật hồ sơ!");
            currentUser.setFullname(name);
            currentUser.setPhone(phone);
            currentUser.setDepartment(department);
        } else {
            System.out.println("Lỗi: Cập nhật thất bại!");
        }
        InputUtil.inputString("\nNhấn Enter để tiếp tục...");
    }

    private void changePassword() {
        System.out.println("\n===== ĐỔI MẬT KHẨU =====");
        String oldPassword = "";
        String newPassword = "";
        String confirmPassword = "";
        
        // Nhập mật khẩu cũ
        oldPassword = InputUtil.inputPasswordMasked("Mật khẩu cũ: ");
        
        // Nhập mật khẩu mới với xác nhận
        while (true) {
            newPassword = InputUtil.inputPasswordMasked("Mật khẩu mới: ");
            confirmPassword = InputUtil.inputPasswordMasked("Xác nhận mật khẩu mới: ");

            if (!newPassword.equals(confirmPassword)) {
                System.out.println("Lỗi: Mật khẩu xác nhận không khớp! Vui lòng nhập lại.");
            } else {
                break;
            }
        }

        if (userService.changePassword(currentUser.getId(), oldPassword, newPassword)) {
            System.out.println("Thành công: Đổi mật khẩu!");
        } else {
            System.out.println("Lỗi: Đổi mật khẩu thất bại!");
        }
        InputUtil.inputString("\nNhấn Enter để tiếp tục...");
    }
}