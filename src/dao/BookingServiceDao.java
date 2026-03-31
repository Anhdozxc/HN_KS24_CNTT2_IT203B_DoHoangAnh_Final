package dao;

import model.BookingServiceDetail;
import util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO quản lý chi tiết dịch vụ trong phiếu đặt phòng
 * Xử lý: thêm, cập nhật, xóa dịch vụ của phiếu đặt
 */
public class BookingServiceDao {

    // CREATE: Thêm dịch vụ vào phiếu đặt
    /**
     * Thêm chi tiết dịch vụ vào phiếu đặt
     */
    public boolean addBookingService(BookingServiceDetail detail) {
        String sql = "INSERT INTO booking_services (booking_id, service_id, quantity) " +
                     "VALUES (?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, detail.getBookingId());
            stmt.setInt(2, detail.getServiceId());
            stmt.setInt(3, detail.getQuantity());
            
            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0;
        } catch (SQLException e) {
            System.out.println(" Lỗi thêm dịch vụ vào phiếu đặt: " + e.getMessage());
            return false;
        }
    }

    // READ: Lấy chi tiết dịch vụ

    /**
     * Lấy tất cả dịch vụ của một phiếu đặt
     */
    public List<BookingServiceDetail> getServicesByBooking(int bookingId) {
        List<BookingServiceDetail> details = new ArrayList<>();
        String sql = "SELECT * FROM booking_services WHERE booking_id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, bookingId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    details.add(mapResultSetToDetail(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println(" Lỗi lấy dịch vụ của phiếu đặt: " + e.getMessage());
        }
        return details;
    }

    // DELETE: Xóa chi tiết
    /**
     * Xóa một dịch vụ khỏi phiếu đặt
     */
    public boolean deleteDetail(int id) {
        String sql = "DELETE FROM booking_services WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.out.println(" Lỗi xóa chi tiết dịch vụ: " + e.getMessage());
            return false;
        }
    }

    // Xóa tất cả dịch vụ của một phiếu đặt (khi hủy booking)
    /**
     * Xóa tất cả dịch vụ của một phiếu đặt
     */
    public boolean deleteByBooking(int bookingId) {
        String sql = "DELETE FROM booking_services WHERE booking_id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, bookingId);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.out.println(" Lỗi xóa dịch vụ của phiếu đặt: " + e.getMessage());
            return false;
        }
    }

    // PHƯƠNG THỨC HỖ TRỢ
    //  ResultSet thành BookingServiceDetail
    private BookingServiceDetail mapResultSetToDetail(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int bookingId = rs.getInt("booking_id");
        int serviceId = rs.getInt("service_id");
        int quantity = rs.getInt("quantity");
        
        return new BookingServiceDetail(id, bookingId, serviceId, quantity);
    }
}
