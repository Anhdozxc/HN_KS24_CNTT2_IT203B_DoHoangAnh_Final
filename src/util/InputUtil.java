package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.io.Console;

// Lớp tiện ích nhập dữ liệu: quản lý nhập liệu từ bàn phím và validation
// Mục đích: tập trung xử lý input, giảm lặp code, đảm bảo dữ liệu hợp lệ
public class InputUtil {
    private static Scanner scanner = new Scanner(System.in);

    // Nhập số nguyên - lặp lại nếu nhập sai định dạng
    public static int inputInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Lỗi: Nhập số nguyên!");
            }
        }
    }

    // Nhập số nguyên dương (> 0)
    public static int inputPositiveInt(String prompt) {
        while (true) {
            int num = inputInt(prompt);
            if (num > 0) return num;
            System.out.println("Lỗi: Nhập số dương!");
        }
    }

    // Nhập số không âm (>= 0)
    public static int inputNonNegativeInt(String prompt) {
        while (true) {
            int num = inputInt(prompt);
            if (num >= 0) return num;
            System.out.println("Lỗi: Nhập số từ 0 trở lên!");
        }
    }

    // Nhập số thập phân dương (> 0)
    public static double inputPositiveDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double num = Double.parseDouble(scanner.nextLine().trim());
                if (num > 0) return num;
                System.out.println("Lỗi: Nhập số dương!");
            } catch (NumberFormatException e) {
                System.out.println("Lỗi: Nhập số hợp lệ!");
            }
        }
    }

    // Nhập chuỗi ký tự (có thể trống)
    public static String inputString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // Nhập chuỗi tùy chọn (có thể trống)
    public static String inputOptionalString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // Nhập chuỗi không được trống - lặp đến khi nhập đủ điều kiện
    public static String inputNonEmptyString(String prompt) {
        while (true) {
            String input = inputString(prompt);
            if (!input.isEmpty()) return input;
            System.out.println("Lỗi: Không được để trống!");
        }
    }

    // Nhập ngày giờ theo định dạng yyyy-MM-dd HH:mm
    // Ví dụ: 2026-01-15 14:30
    public static LocalDateTime inputDateTime(String prompt) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        while (true) {
            try {
                System.out.print(prompt);
                return LocalDateTime.parse(scanner.nextLine().trim(), formatter);
            } catch (Exception e) {
                System.out.println("Lỗi: Định dạng yyyy-MM-dd HH:mm!");
            }
        }
    }

    // Nhập lựa chọn menu: từ minChoice đến maxChoice
    // Ví dụ: inputChoice("Chọn: ", 1, 5) -> chỉ chấp nhận 1-5
    public static int inputChoice(String prompt, int minChoice, int maxChoice) {
        while (true) {
            int choice = inputInt(prompt);
            if (choice >= minChoice && choice <= maxChoice) return choice;
            System.out.println("Lỗi: Chọn từ " + minChoice + " đến " + maxChoice + "!");
        }
    }

    // Nhập số điện thoại: phải 10 chữ số không có ký tự khác
    public static String inputPhone(String prompt) {
        while (true) {
            String phone = inputNonEmptyString(prompt);
            // Kiểm tra độ dài
            if (phone.length() != 10) {
                System.out.println("Lỗi: Điện thoại 10 chữ số!");
                continue;
            }
            // Kiểm tra tất cả ký tự đều là chữ số
            boolean valid = true;
            for (char c : phone.toCharArray()) {
                if (c < '0' || c > '9') {
                    valid = false;
                    break;
                }
            }
            if (valid) return phone;
            System.out.println("Lỗi: Chỉ nhập chữ số!");
        }
    }


    // Nhập username: 3-20 ký tự, chỉ chữ cái, số, gạch dưới (_)
    public static String inputUsername(String prompt) {
        while (true) {
            String username = inputNonEmptyString(prompt);
            // Kiểm tra độ dài 3-20
            if (username.length() < 3 || username.length() > 20) {
                System.out.println("Lỗi: Username 3-20 ký tự!");
                continue;
            }
            // Kiểm tra ký tự hợp lệ: a-z, A-Z, 0-9, _
            boolean valid = true;
            for (char c : username.toCharArray()) {
                if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || 
                      (c >= '0' && c <= '9') || c == '_')) {
                    valid = false;
                    break;
                }
            }
            if (valid) return username;
            System.out.println("Lỗi: Chỉ dùng chữ, số, gạch dưới!");
        }
    }

    // Nhập mật khẩu: tối thiểu 6 ký tự
    public static String inputPassword(String prompt) {
        while (true) {
            String password = inputNonEmptyString(prompt);
            if (password.length() >= 6) return password;
            System.out.println("Lỗi: Mật khẩu tối thiểu 6 ký tự!");
        }
    }

    // Nhập mật khẩu ẩn (hiển thị dấu sao * thay vì ký tự thực)
    // Console.readPassword() ẩn input, không hỗ trợ thì dùng scanner
    public static String inputPasswordMasked(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String password = "";
                // Thử dùng Console để ẩn mật khẩu
                Console console = System.console();
                if (console != null) {
                    password = new String(console.readPassword());
                } else {
                    // Fallback: dùng scanner nếu console không available (IDE)
                    password = scanner.nextLine().trim();
                }
                // Kiểm tra độ dài tối thiểu 6 ký tự
                if (password.length() >= 6) return password;
                System.out.println("Lỗi: Mật khẩu tối thiểu 6 ký tự!");
            } catch (Exception e) {
                System.out.println("Lỗi: Không thể đọc mật khẩu!");
            }
        }
    }

    // Nhập tên đầy đủ: chỉ chữ cái (a-z, A-Z) và khoảng trắng
    public static String inputFullName(String prompt) {
        while (true) {
            String fullname = inputNonEmptyString(prompt);
            // Kiểm tra chỉ chứa chữ cái và khoảng trắng
            boolean valid = true;
            for (char c : fullname.toCharArray()) {
                if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == ' ')) {
                    valid = false;
                    break;
                }
            }
            if (valid) return fullname;
            System.out.println("Lỗi: Chỉ dùng chữ cái và khoảng trắng!");
        }
    }
}
