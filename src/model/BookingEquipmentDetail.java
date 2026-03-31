package model;

/**
 * Lớp đại diện cho chi tiết thiết bị trong một phiếu đặt phòng
 * Mô tả: phiếu đặt nào yêu cầu thiết bị nào, số lượng bao nhiêu
 */
public class BookingEquipmentDetail {
    // ID chi tiết (tự tăng)
    private int id;
    // ID phiếu đặt (foreign key)
    private int bookingId;
    // ID thiết bị (foreign key)
    private int equipmentId;
    // Số lượng thiết bị yêu cầu
    private int quantity;

    //  CONSTRUCTOR

    public BookingEquipmentDetail(int bookingId, int equipmentId, int quantity) {
        this.bookingId = bookingId;
        this.equipmentId = equipmentId;
        this.quantity = quantity;
    }

    public BookingEquipmentDetail(int id, int bookingId, int equipmentId, int quantity) {
        this.id = id;
        this.bookingId = bookingId;
        this.equipmentId = equipmentId;
        this.quantity = quantity;
    }

    //  GETTERS
    public int getId() {
        return id;
    }

    public int getBookingId() {
        return bookingId;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public int getQuantity() {
        return quantity;
    }

    //  SETTERS
    public void setId(int id) {
        this.id = id;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
