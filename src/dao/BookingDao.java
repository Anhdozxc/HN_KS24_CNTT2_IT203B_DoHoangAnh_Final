package dao;

import model.Booking;
import util.DBUtil;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO quản lý bảng Bookings - Create, Read, Update, Delete
 * Xử lý tất cả thao tác database với phiếu đặt phòng
 * Hàm phức tạp: kiểm tra xung đột lịch, lấy phòng trống
 */
public class BookingDao {

    // THÊM ĐẶT PHÒNG - Thêm phiếu đặt mới, trả về ID mới (hoặc -1 nếu lỗi)
    public int addBooking(Booking booking) {
        String sql = "INSERT INTO bookings (user_id, room_id, start_time, end_time, status, participant_count, notes, preparation_status, preparation_note) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, booking.getUserId());
            stmt.setInt(2, booking.getRoomId());
            stmt.setTimestamp(3, Timestamp.valueOf(booking.getStartTime()));
            stmt.setTimestamp(4, Timestamp.valueOf(booking.getEndTime()));
            stmt.setString(5, booking.getStatus() != null ? booking.getStatus() : "PENDING");
            stmt.setObject(6, booking.getParticipantCount());
            stmt.setString(7, booking.getNotes());
            stmt.setString(8, booking.getPreparationStatus() != null ? booking.getPreparationStatus() : "Preparing");
            stmt.setString(9, booking.getPreparationNote());
            
            int rowsInserted = stmt.executeUpdate();
            if (rowsInserted > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println(" Lỗi thêm phiếu đặt phòng: " + e.getMessage());
        }
        return -1;
    }

    // LẤY THÔNG TIN - Các hàm lấy booking theo điều kiện
    // Lấy phiếu đặt theo ID
    public Booking getBookingById(int id) {
        String sql = "SELECT * FROM bookings WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBooking(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println(" Lỗi lấy phiếu đặt phòng: " + e.getMessage());
        }
        return null;
    }

    // Lấy tất cả phiếu đặt, sắp xếp mới nhất trước
    public List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY start_time DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            System.out.println(" Lỗi lấy danh sách phiếu đặt: " + e.getMessage());
        }
        return bookings;
    }

    // Lấy phiếu đặt của nhân viên theo ID
    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY start_time DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println(" Lỗi lấy phiếu đặt của nhân viên: " + e.getMessage());
        }
        return bookings;
    }

    // Lấy phiếu đặt theo trạng thái (PENDING, APPROVED, ASSIGNED, REJECTED)
    public List<Booking> getBookingsByStatus(String status) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE status = ? ORDER BY start_time DESC";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println(" Lỗi lấy phiếu đặt theo trạng thái: " + e.getMessage());
        }
        return bookings;
    }

    // Lấy phiếu đặt chờ duyệt (PENDING) - admin xem
    public List<Booking> getPendingBookings() {
        return getBookingsByStatus("PENDING");
    }

    // Lấy phiếu đặt được phân công cho nhân viên hỗ trợ
    public List<Booking> getBookingsBySupportStaff(int supportStaffId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE support_staff_id = ? AND status = 'ASSIGNED' ORDER BY start_time";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, supportStaffId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println(" Lỗi lấy phiếu đặt của nhân viên hỗ trợ: " + e.getMessage());
        }
        return bookings;
    }

    // Lấy danh sách phòng trống trong khoảng thời gian (không bị trùng lịch)
    // Câu SQL phức tạp: lấy phòng AVAILABLE và không trùng với booking PENDING/APPROVED/ASSIGNED
    public List<Integer> getAvailableRooms(LocalDateTime startTime, LocalDateTime endTime) {
        List<Integer> availableRoomIds = new ArrayList<>();
        // Lấy tất cả phòng AVAILABLE không bị trùng lịch
        String sql = "SELECT r.id FROM rooms r " +
                     "WHERE r.status = 'AVAILABLE' " +
                     "AND r.id NOT IN (" +
                     "  SELECT DISTINCT room_id FROM bookings " +
                     "  WHERE status IN ('PENDING', 'APPROVED', 'ASSIGNED') " +
                     "  AND (start_time < ? AND end_time > ?)" +
                     ") " +
                     "ORDER BY r.id";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            Timestamp startTs = Timestamp.valueOf(startTime);
            Timestamp endTs = Timestamp.valueOf(endTime);
            
            stmt.setTimestamp(1, endTs);
            stmt.setTimestamp(2, startTs);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    availableRoomIds.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi lấy danh sách phòng trống: " + e.getMessage());
        }
        return availableRoomIds;
    }

    // Kiểm tra phòng có bị trùng lịch không
    // Khó hiểu: logic so sánh thời gian (start_time < endTs AND end_time > startTs)
    // Mục đích: tìm xem có booking nào trong khoảng này không
    public boolean isRoomBooked(int roomId, LocalDateTime startTime, LocalDateTime endTime) {
        String sql = "SELECT COUNT(*) as count FROM bookings " +
                "WHERE room_id = ? AND status IN ('PENDING', 'APPROVED', 'ASSIGNED') " +
                "AND ((start_time < ? AND end_time > ?) " +
                "     OR (start_time >= ? AND start_time < ?))";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            Timestamp startTs = Timestamp.valueOf(startTime);
            Timestamp endTs = Timestamp.valueOf(endTime);

            stmt.setInt(1, roomId);              // room_id = ?
            stmt.setTimestamp(2, endTs);         // start_time < ? (endTs)
            stmt.setTimestamp(3, startTs);       // end_time > ? (startTs)
            stmt.setTimestamp(4, startTs);       // start_time >= ? (startTs)
            stmt.setTimestamp(5, endTs);         // start_time < ? (endTs)

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println(" Lỗi kiểm tra xung đột lịch: " + e.getMessage());
        }
        return false;
    }

    //  UPDATE: Cập nhật phiếu đặt
    // Cập nhật trạng thái phiếu đặt (PENDING -> APPROVED -> ASSIGNED)
    public boolean updateBookingStatus(int bookingId, String status) {
        String sql = "UPDATE bookings SET status = ? WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, bookingId);
            
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println(" Lỗi cập nhật trạng thái phiếu đặt: " + e.getMessage());
            return false;
        }
    }

    // Phân công nhân viên hỗ trợ - cập nhật status thành ASSIGNED
    // Điều kiện: chỉ APPROVED mới phân công được (không phân công PENDING/REJECTED)
    public boolean assignSupportStaff(int bookingId, int supportStaffId) {
        String sql = "UPDATE bookings SET support_staff_id = ?, status = 'ASSIGNED' WHERE id = ? AND status = 'APPROVED'";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, supportStaffId);
            stmt.setInt(2, bookingId);
            
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println(" Lỗi phân công nhân viên hỗ trợ: " + e.getMessage());
            return false;
        }
    }

    // Cập nhật ghi chú phiếu đặt
    public boolean updateNotes(int bookingId, String notes) {
        String sql = "UPDATE bookings SET notes = ? WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, notes);
            stmt.setInt(2, bookingId);
            
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println(" Lỗi cập nhật ghi chú: " + e.getMessage());
            return false;
        }
    }

    // Cập nhật trạng thái chuẩn bị và ghi chú chuẩn bị phòng
    public boolean updatePreparationInfo(int bookingId, String preparationStatus, String preparationNote) {
        String sql = "UPDATE bookings SET preparation_status = ?, preparation_note = ? WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, preparationStatus);
            stmt.setString(2, preparationNote);
            stmt.setInt(3, bookingId);

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println(" Lỗi cập nhật trạng thái chuẩn bị: " + e.getMessage());
            return false;
        }
    }

    //  DELETE: Xóa phiếu đặt
    // Xóa phiếu đặt (chỉ khi trạng thái PENDING, đã duyệt/phân công không xóa)
    public boolean deleteBooking(int bookingId) {
        String sql = "DELETE FROM bookings WHERE id = ? AND status = 'PENDING'";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, bookingId);
            int rowsDeleted = stmt.executeUpdate();
            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.out.println(" Lỗi xóa phiếu đặt: " + e.getMessage());
            return false;
        }
    }

    //  KIỂM TRA - Các hàm kiểm tra, đếm

    // Đếm phiếu đặt theo trạng thái
    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) as total FROM bookings WHERE status = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        } catch (SQLException e) {
            System.out.println(" Lỗi đếm phiếu đặt theo trạng thái: " + e.getMessage());
        }
        return 0;
    }

    //  PHƯƠNG THỨC HỖ TRỢ
    // ResultSet thành đối tượng Booking
    // Lưu ý: xử lý NULL cho supportStaffId, participantCount (vì chưa phân công thì NULL)
    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int userId = rs.getInt("user_id");
        int roomId = rs.getInt("room_id");
        
        Timestamp startTs = rs.getTimestamp("start_time");
        LocalDateTime startTime = startTs != null ? startTs.toLocalDateTime() : null;
        
        Timestamp endTs = rs.getTimestamp("end_time");
        LocalDateTime endTime = endTs != null ? endTs.toLocalDateTime() : null;
        
        String status = rs.getString("status");
        Object supportStaffObj = rs.getObject("support_staff_id");
        Integer supportStaffId = supportStaffObj != null ? (Integer) supportStaffObj : null;
        
        Object participantObj = rs.getObject("participant_count");
        Integer participantCount = participantObj != null ? (Integer) participantObj : null;
        
        String notes = rs.getString("notes");
        String preparationStatus = rs.getString("preparation_status");
        String preparationNote = rs.getString("preparation_note");
        
        Timestamp createdTs = rs.getTimestamp("created_date");
        LocalDateTime createdDate = createdTs != null ? createdTs.toLocalDateTime() : null;
        
        return new Booking(id, userId, roomId, startTime, endTime, status, supportStaffId,
                          participantCount, notes, preparationStatus, preparationNote, createdDate);
    }
}
