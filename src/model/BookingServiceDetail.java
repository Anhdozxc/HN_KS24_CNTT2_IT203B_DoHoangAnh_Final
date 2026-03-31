package model;

/**
 * Lớp đại diện cho chi tiết dịch vụ của một lần đặt phòng
 * Mô tả: phiếu đặt nào yêu cầu dịch vụ nào, số lượng bao nhiêu
 */
public class BookingServiceDetail {
    // ID chi tiết (tự tăng)
    private int id;
    // ID phiếu đặt (foreign key)
    private int bookingId;
    // ID dịch vụ (foreign key)
    private int serviceId;
    // Số lượng dịch vụ yêu cầu
    private int quantity;

    //  CONSTRUCTOR

    public BookingServiceDetail(int bookingId, int serviceId, int quantity) {
        this.bookingId = bookingId;
        this.serviceId = serviceId;
        this.quantity = quantity;
    }

    public BookingServiceDetail(int id, int bookingId, int serviceId, int quantity) {
        this.id = id;
        this.bookingId = bookingId;
        this.serviceId = serviceId;
        this.quantity = quantity;
    }

    //  GETTERS
    public int getId() {
        return id;
    }

    public int getBookingId() {
        return bookingId;
    }

    public int getServiceId() {
        return serviceId;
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

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
