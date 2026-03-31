package service;

import dao.BookingDao;
import dao.BookingEquipmentDao;
import dao.BookingServiceDao;
import model.Booking;
import model.BookingEquipmentDetail;
import model.BookingServiceDetail;
import model.Room;
import util.ValidationUtil;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp Service xử lý logic liên quan đến quản lý đặt phòng
 * Chức năng phức tạp: kiểm tra xung đột lịch, quản lý thiết bị, trạng thái phiếu đặt
 * Luồng phiếu đặt: PENDING -> APPROVED -> ASSIGNED (hoặc REJECTED)
 */
public class BookingService {
    private BookingDao bookingDao;
    private BookingEquipmentDao bookingEquipmentDao;
    private BookingServiceDao bookingServiceDao;
    private RoomService roomService;
    private EquipmentService equipmentService;

    public BookingService() {
        this.bookingDao = new BookingDao();
        this.bookingEquipmentDao = new BookingEquipmentDao();
        this.bookingServiceDao = new BookingServiceDao();
        this.roomService = new RoomService();
        this.equipmentService = new EquipmentService();
    }

    //  DAY 3: DISPLAY AVAILABLE ROOMS BY TIME
    /**
     * Lấy danh sách phòng trống theo thời gian (Day 3)
     * Loại bỏ phòng bị trùng lịch
     * Kiểm tra: startTime < endTime, startTime không quá khứ
     */
    public List<Room> getAvailableRoomsByTime(LocalDateTime startTime, LocalDateTime endTime) {
        List<Room> availableRooms = new ArrayList<>();

        if (!ValidationUtil.isTimeRangeValid(startTime, endTime) || !ValidationUtil.isStartTimeValid(startTime)) {
            return availableRooms;
        }
        
        // Lấy danh sách ID phòng trống từ DAO
        List<Integer> availableRoomIds = bookingDao.getAvailableRooms(startTime, endTime);
        
        // Lấy thông tin phòng từ ID
        for (int roomId : availableRoomIds) {
            Room room = roomService.getRoomById(roomId);
            if (room != null) {
                availableRooms.add(room);
            }
        }
        
        return availableRooms;
    }

    //  THÊM ĐẶT PHÒNG
    /**
     * Tạo phiếu đặt phòng mới
     * Logic phức tạp: kiểm tra sức chứa, xung đột lịch, giảm số lượng thiết bị
     */
    public int createBooking(int userId, int roomId, LocalDateTime startTime, LocalDateTime endTime,
                             int participantCount, String notes) {
        // Kiểm tra hợp lệ
        if (!ValidationUtil.isTimeRangeValid(startTime, endTime)) {
            System.out.println("Lỗi: Thời gian bắt đầu phải trước thời gian kết thúc");
            return -1;
        }
        
        if (!ValidationUtil.isStartTimeValid(startTime)) {
            System.out.println("Lỗi: Thời gian đặt không được trong quá khứ");
            return -1;
        }

        if (!ValidationUtil.isPositive(participantCount)) {
            System.out.println("Lỗi: Số người tham dự phải lớn hơn 0");
            return -1;
        }
        
        // Kiểm tra sức chứa phòng
        if (!roomService.isRoomCapacitySufficient(roomId, participantCount)) {
            System.out.println("Lỗi: Số người vượt quá sức chứa của phòng");
            return -1;
        }
        
        // Kiểm tra xung đột lịch trình
        if (bookingDao.isRoomBooked(roomId, startTime, endTime)) {
            System.out.println("Lỗi: Phòng đã được đặt trong khoảng thời gian này");
            return -1;
        }
        
        Booking booking = new Booking(userId, roomId, startTime, endTime, participantCount, notes);
        return bookingDao.addBooking(booking);
    }

    //  THÊM THIẾT BỊ VÀO ĐẶT PHÒNG
    /**
     * Thêm thiết bị vào phiếu đặt
     * Mục đích: giữ lại số lượng thiết bị khi đặt
     * Nếu lỗi: phải hoàn lại (rollback) số lượng thiết bị
     */
    public boolean addEquipmentToBooking(int bookingId, int equipmentId, int quantity) {
        if (!ValidationUtil.isPositive(quantity)) {
            System.out.println("Lỗi: Số lượng thiết bị phải lớn hơn 0");
            return false;
        }

        if (!equipmentService.isEquipmentAvailable(equipmentId, quantity)) {
            System.out.println("Lỗi: Thiết bị không đủ hoặc không hoạt động");
            return false;
        }

        if (!equipmentService.decreaseAvailableQuantity(equipmentId, quantity)) {
            System.out.println("Lỗi: Không thể giữ số lượng thiết bị");
            return false;
        }

        BookingEquipmentDetail detail = new BookingEquipmentDetail(bookingId, equipmentId, quantity);
        if (!bookingEquipmentDao.addBookingEquipment(detail)) {
            equipmentService.increaseAvailableQuantity(equipmentId, quantity);
            return false;
        }

        return true;
    }

    //  THÊM DỊCH VỤ VÀO ĐẶT PHÒNG
    /**
     * Thêm dịch vụ vào phiếu đặt (nước, trà, ăn uống)
     */
    public boolean addServiceToBooking(int bookingId, int serviceId, int quantity) {
        BookingServiceDetail detail = new BookingServiceDetail(bookingId, serviceId, quantity);
        return bookingServiceDao.addBookingService(detail);
    }

    //  LẤY THÔNG TIN ĐẶT PHÒNG
    /**
     * Lấy phiếu đặt theo ID
     */
    public Booking getBookingById(int bookingId) {
        return bookingDao.getBookingById(bookingId);
    }

    /**
     * Lấy tất cả phiếu đặt
     */
    public List<Booking> getAllBookings() {
        return bookingDao.getAllBookings();
    }

    /**
     * Lấy phiếu đặt của một nhân viên (để xem booking của mình)
     */
    public List<Booking> getBookingsByUserId(int userId) {
        return bookingDao.getBookingsByUserId(userId);
    }

    /**
     * Lấy phiếu đặt chờ duyệt (PENDING) - admin xem để duyệt
     */
    public List<Booking> getPendingBookings() {
        return bookingDao.getPendingBookings();
    }

    /**
     * Lấy phiếu đặt theo trạng thái
     */
    public List<Booking> getBookingsByStatus(String status) {
        return bookingDao.getBookingsByStatus(status);
    }

    /**
     * Lấy phiếu đặt được phân công cho nhân viên hỗ trợ
     */
    public List<Booking> getBookingsBySupportStaff(int supportStaffId) {
        return bookingDao.getBookingsBySupportStaff(supportStaffId);
    }

    /**
     * Lấy thiết bị của phiếu đặt
     */
    public List<BookingEquipmentDetail> getEquipmentByBooking(int bookingId) {
        return bookingEquipmentDao.getEquipmentByBooking(bookingId);
    }

    /**
     * Lấy dịch vụ của phiếu đặt
     */
    public List<BookingServiceDetail> getServicesByBooking(int bookingId) {
        return bookingServiceDao.getServicesByBooking(bookingId);
    }

    //  PHÂN CÔNG & DỰA CHỈ
    /**
     * Duyệt phiếu đặt (Admin) - PENDING -> APPROVED
     * Điều kiện: chỉ PENDING mới duyệt được
     */
    public boolean approveBooking(int bookingId) {
        Booking booking = bookingDao.getBookingById(bookingId);
        if (booking == null || !"PENDING".equals(booking.getStatus())) {
            System.out.println("Lỗi: Phiếu đặt không hợp lệ để duyệt");
            return false;
        }
        return bookingDao.updateBookingStatus(bookingId, "APPROVED");
    }

    /**
     * Phân công nhân viên hỗ trợ (APPROVED -> ASSIGNED)
     * Điều kiện: chỉ APPROVED mới phân công được
     */
    public boolean assignSupportStaff(int bookingId, int supportStaffId) {
        Booking booking = bookingDao.getBookingById(bookingId);
        if (booking == null || !"APPROVED".equals(booking.getStatus())) {
            System.out.println("Lỗi: Chỉ được phân công phiếu đã duyệt");
            return false;
        }
        return bookingDao.assignSupportStaff(bookingId, supportStaffId);
    }

    /**
     * Từ chối phiếu đặt (Admin) - PENDING -> REJECTED
     * Khi từ chối: phải trả lại (hoàn lại) thiết bị đã giữ
     */
    public boolean rejectBooking(int bookingId) {
        Booking booking = bookingDao.getBookingById(bookingId);
        if (booking == null || !"PENDING".equals(booking.getStatus())) {
            System.out.println("Lỗi: Chỉ có thể từ chối phiếu ở trạng thái chờ duyệt");
            return false;
        }

        List<BookingEquipmentDetail> details = bookingEquipmentDao.getEquipmentByBooking(bookingId);
        for (BookingEquipmentDetail detail : details) {
            equipmentService.increaseAvailableQuantity(detail.getEquipmentId(), detail.getQuantity());
        }
        return bookingDao.updateBookingStatus(bookingId, "REJECTED");
    }

    /**
     * Hoàn thành đặt phòng
     */
    public boolean completeBooking(int bookingId) {
        return bookingDao.updateBookingStatus(bookingId, "ASSIGNED");
    }

    //  HỦY ĐẶT PHÒNG
    /**
     * Hủy phiếu đặt (hủy ở trạng thái PENDING, APPROVED, ASSIGNED)
     * Logic: hoàn lại thiết bị, xóa chi tiết, xóa phiếu đặt
     * Khó hiểu: tại sao có hoàn lại thiết bị trong hủy?
     * Lý do: vì addEquipmentToBooking đã giảm số lượng, phải trả lại
     */
    public boolean cancelBooking(int bookingId) {
        Booking booking = bookingDao.getBookingById(bookingId);
        if (booking == null) {
            System.out.println("Lỗi: Phiếu đặt không tồn tại");
            return false;
        }
        
        // Cho phép hủy PENDING, APPROVED, ASSIGNED
        if (!("PENDING".equals(booking.getStatus()) || "APPROVED".equals(booking.getStatus()) || "ASSIGNED".equals(booking.getStatus()))) {
            System.out.println("Lỗi: Chỉ có thể hủy phiếu đặt ở trạng thái chờ duyệt, đã duyệt hoặc đã phân công");
            return false;
        }
        
        // Trả lại thiết bị đã giữ trước khi xóa phiếu
        List<BookingEquipmentDetail> details = bookingEquipmentDao.getEquipmentByBooking(bookingId);
        for (BookingEquipmentDetail detail : details) {
            equipmentService.increaseAvailableQuantity(detail.getEquipmentId(), detail.getQuantity());
        }

        // Xóa thiết bị
        bookingEquipmentDao.deleteByBooking(bookingId);
        
        // Xóa dịch vụ
        bookingServiceDao.deleteByBooking(bookingId);
        
        // Xóa phiếu đặt
        return bookingDao.deleteBooking(bookingId);
    }

    // KIỂM TRA

    /**
     * Đếm phiếu đặt theo trạng thái (PENDING, APPROVED, ASSIGNED, REJECTED)
     */
    public int countByStatus(String status) {
        return bookingDao.countByStatus(status);
    }

    /**
     * Cập nhật ghi chú phiếu đặt (yêu cầu đặc biệt)
     */
    public boolean updateNotes(int bookingId, String notes) {
        return bookingDao.updateNotes(bookingId, notes);
    }

    /**
     * Cập nhật trạng thái chuẩn bị cho phiếu đã phân công
     * Trạng thái: Preparing -> Ready -> Missing Equipment
     */
    public boolean updatePreparationInfo(int bookingId, String preparationStatus, String preparationNote) {
        if (!ValidationUtil.isValidPreparationStatus(preparationStatus)) {
            System.out.println("Lỗi: Trạng thái chuẩn bị không hợp lệ");
            return false;
        }

        Booking booking = bookingDao.getBookingById(bookingId);
        if (booking == null || !"ASSIGNED".equals(booking.getStatus())) {
            System.out.println("Lỗi: Chỉ cập nhật chuẩn bị cho phiếu đã phân công");
            return false;
        }
        return bookingDao.updatePreparationInfo(bookingId, preparationStatus, preparationNote);
    }
}




