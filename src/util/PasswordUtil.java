package util;

import java.security.MessageDigest;

public class PasswordUtil {
    // Mã hóa mật khẩu sử dụng thuật toán SHA-256
    // Mục đích: bảo mật, không lưu mật khẩu plain text trong database
    public static String hashPassword(String password) {
        try {
            // Lấy instance của SHA-256
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            // Mã hóa mật khẩu thành mảng byte
            byte[] hash = md.digest(password.getBytes("UTF-8"));

            // Chuyển đổi mảng byte thành chuỗi hex (16 ký tự)
            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                // Chuyển byte thành hex string
                String hex = Integer.toHexString(0xff & b);
                // Nếu chỉ 1 ký tự thì thêm '0' để đủ 2 ký tự
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            // Trả về chuỗi hex đã mã hóa
            return hexString.toString();
        } catch (Exception e) {
            System.out.println("Lỗi mã hóa mật khẩu: " + e.getMessage());
            return null;
        }
    }
}

