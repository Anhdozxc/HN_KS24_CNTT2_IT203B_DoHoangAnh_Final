package model;

import java.time.LocalDateTime;

/**
 * Lớp đại diện cho phiếu đặt phòng
 * Trạng thái: PENDING (chờ duyệt), APPROVED (đã duyệt), ASSIGNED (đã phân công), REJECTED (từ chối)
 * Trạng thái chuẩn bị: Preparing (chuẩn bị), Ready (sẵn sàng), Missing Equipment (thiếu thiết bị)
 */
public class Booking {
    // ID phiếu đặt (tự tăng)
    private int id;
    // ID nhân viên đặt phòng
    private int userId;
    // ID phòng đặt
    private int roomId;
    // Thời gian bắt đầu
    private LocalDateTime startTime;
    // Thời gian kết thúc
    private LocalDateTime endTime;
    // Trạng thái phiếu đặt: PENDING -> APPROVED -> ASSIGNED hoặc REJECTED
    private String status;
    // ID nhân viên hỗ trợ (phân công cho nhân viên này)
    private Integer supportStaffId;
    // Số người tham dự
    private Integer participantCount;
    // Ghi chú thêm từ nhân viên
    private String notes;
    // Trạng thái chuẩn bị phòng: Preparing, Ready, Missing Equipment
    private String preparationStatus;
    // Ghi chú chuẩn bị (nếu thiếu gì, hư gì)
    private String preparationNote;
    // Ngày tạo phiếu đặt
    private LocalDateTime createdDate;

    // CONSTRUCTOR

    public Booking(int userId, int roomId, LocalDateTime startTime, LocalDateTime endTime,
                   int participantCount, String notes) {
        this.userId = userId;
        this.roomId = roomId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.participantCount = participantCount;
        this.notes = notes;
        this.status = "PENDING";
        this.preparationStatus = "Preparing";
        this.preparationNote = "";
    }

    public Booking(int id, int userId, int roomId, LocalDateTime startTime, LocalDateTime endTime,
                   String status, Integer supportStaffId, Integer participantCount,
                   String notes, String preparationStatus, String preparationNote,
                   LocalDateTime createdDate) {
        this.id = id;
        this.userId = userId;
        this.roomId = roomId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.supportStaffId = supportStaffId;
        this.participantCount = participantCount;
        this.notes = notes;
        this.preparationStatus = preparationStatus;
        this.preparationNote = preparationNote;
        this.createdDate = createdDate;
    }

    //  GETTERS
    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public int getRoomId() {
        return roomId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getStatus() {
        return status;
    }

    public Integer getSupportStaffId() {
        return supportStaffId;
    }

    public Integer getParticipantCount() {
        return participantCount;
    }

    public String getNotes() {
        return notes;
    }

    public String getPreparationStatus() {
        return preparationStatus;
    }

    public String getPreparationNote() {
        return preparationNote;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    // SETTERS
    public void setId(int id) {
        this.id = id;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setSupportStaffId(Integer supportStaffId) {
        this.supportStaffId = supportStaffId;
    }

    public void setParticipantCount(Integer participantCount) {
        this.participantCount = participantCount;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setPreparationStatus(String preparationStatus) {
        this.preparationStatus = preparationStatus;
    }

    public void setPreparationNote(String preparationNote) {
        this.preparationNote = preparationNote;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    // Phương thức toString() - in thông tin phiếu đặt
    @Override
    public String toString() {
        return "Booking ID: " + id + " | Phòng: " + roomId + " | Từ: " + startTime +
                " | Đến: " + endTime + " | Trạng thái: " + status;
    }
}
