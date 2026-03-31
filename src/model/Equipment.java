package model;

import java.time.LocalDateTime;

/**
 * Lớp đại diện cho thiết bị di động (có thể mượn)
 * Trạng thái: ACTIVE (hoạt động), INACTIVE (hỏng/ngừng dùng)
 * Quản lý: tổng số lượng, số lượng khả dụng
 */
public class Equipment {
    // ID thiết bị (tự tăng)
    private int id;
    // Tên thiết bị: máy chiếu, laptop, âm thanh...
    private String name;
    // Tổng số lượng thiết bị
    private int totalQuantity;
    // Số lượng hiện có sẵn để mượn
    private int availableQuantity;
    // Trạng thái: ACTIVE hoặc INACTIVE
    private String status;
    // Ngày tạo thiết bị
    private LocalDateTime createdDate;

    //  CONSTRUCTOR

    public Equipment(String name, int totalQuantity, int availableQuantity, String status) {
        this.name = name;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
        this.status = status;
    }

    public Equipment(int id, String name, int totalQuantity, int availableQuantity,
                     String status, LocalDateTime createdDate) {
        this.id = id;
        this.name = name;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
        this.status = status;
        this.createdDate = createdDate;
    }

    //  GETTERS
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    //  SETTERS
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    // In thông tin thiết bị
    @Override
    public String toString() {
        return "Thiết bị: " + name + " | Tổng: " + totalQuantity + " | Khả dụng: " + availableQuantity +
                " | Trạng thái: " + status;
    }
}
