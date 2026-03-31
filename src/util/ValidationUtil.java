package util;

import java.time.LocalDateTime;

/**
 * Lớp tiện ích để validate (kiểm tra) dữ liệu
 * Giúp đảm bảo tính hợp lệ của dữ liệu trước khi lưu vào database
 * Chứa các hàm check điều kiện cho: chuỗi, số, thời gian, vai trò, trạng thái
 */
public class ValidationUtil {
    // Kiểm tra chuỗi không null và không trống (sau khi trim)
    public static boolean isNotEmpty(String str) {
        return str != null && !str.trim().isEmpty();
    }

    // Kiểm tra điện thoại: phải đúng 10 chữ số không có ký tự khác
    public static boolean isValidPhone(String phone) {
        // Null check và kiểm tra độ dài 10
        if (phone == null || phone.length() != 10) return false;
        // Kiểm tra tất cả ký tự đều là chữ số
        for (int i = 0; i < phone.length(); i++) {
            if (phone.charAt(i) < '0' || phone.charAt(i) > '9') return false;
        }
        return true;
    }

    // Kiểm tra username: 3-20 ký tự, chỉ a-z, A-Z, 0-9, gạch dưới (_)
    public static boolean isValidUsername(String username) {
        // Kiểm tra null và rỗng
        if (username == null || username.isEmpty()) return false;
        // Kiểm tra độ dài 3-20
        if (username.length() < 3 || username.length() > 20) return false;
        // Kiểm tra từng ký tự: chỉ chữ, số, gạch dưới
        for (int i = 0; i < username.length(); i++) {
            char c = username.charAt(i);
            boolean valid = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') ||
                           (c >= '0' && c <= '9') || (c == '_');
            if (!valid) return false;
        }
        return true;
    }

    // Kiểm tra mật khẩu: tối thiểu 6 ký tự (bảo mật cơ bản)
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    // Kiểm tra số nguyên dương (> 0)
    public static boolean isPositive(int number) {
        return number > 0;
    }


    // Kiểm tra số thực dương (> 0)
    public static boolean isPositiveDouble(double number) {
        return number > 0;
    }

    // Kiểm tra khoảng thời gian hợp lệ: startTime < endTime
    // Dùng cho: đặt phòng không được start >= end
    public static boolean isTimeRangeValid(LocalDateTime startTime, LocalDateTime endTime) {
        return startTime != null && endTime != null && startTime.isBefore(endTime);
    }

    // Kiểm tra ngày giờ không phải quá khứ (>= bây giờ)
    // Dùng cho: không cho đặt phòng ngày quá khứ
    public static boolean isTimeNotInPast(LocalDateTime dateTime) {
        return dateTime != null && dateTime.isAfter(LocalDateTime.now());
    }

    // Kiểm tra thời gian bắt đầu hợp lệ (wrapper của isTimeNotInPast)
    public static boolean isStartTimeValid(LocalDateTime startTime) {
        return isTimeNotInPast(startTime);
    }

    // Kiểm tra số người tham dự: > 0 và <= sức chứa phòng
    public static boolean isParticipantCountValid(int participantCount, int roomCapacity) {
        return participantCount > 0 && participantCount <= roomCapacity;
    }

    // Kiểm tra vai trò người dùng: phải là EMPLOYEE, SUPPORT_STAFF, hoặc ADMIN
    public static boolean isValidRole(String role) {
        if (role == null) return false;
        role = role.trim().toUpperCase();
        return role.equals("EMPLOYEE") || role.equals("SUPPORT_STAFF") || role.equals("ADMIN");
    }

    // Kiểm tra trạng thái phiếu đặt: PENDING, APPROVED, REJECTED, hoặc ASSIGNED
    public static boolean isValidBookingStatus(String status) {
        if (status == null) return false;
        return status.equals("PENDING") || status.equals("APPROVED") ||
               status.equals("REJECTED") || status.equals("ASSIGNED");
    }

    // Kiểm tra trạng thái chuẩn bị: Preparing, Ready, hoặc Missing Equipment
    public static boolean isValidPreparationStatus(String preparationStatus) {
        if (preparationStatus == null) return false;
        return preparationStatus.equals("Preparing") || preparationStatus.equals("Ready") ||
               preparationStatus.equals("Missing Equipment");
    }

    // Kiểm tra trạng thái phòng: AVAILABLE hoặc MAINTENANCE
    public static boolean isValidRoomStatus(String status) {
        if (status == null) return false;
        status = status.trim().toUpperCase();
        return status.equals("AVAILABLE") || status.equals("MAINTENANCE");
    }
}


