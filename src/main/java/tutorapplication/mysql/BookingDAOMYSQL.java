package tutorapplication.mysql;

import tutorapplication.dao.BookingDAO;
import tutorapplication.exception.LessonAlreadyBookedException;
import tutorapplication.model.Booking;
import tutorapplication.enums.BookingStatus;
import tutorapplication.model.Lesson;
import tutorapplication.model.Student;
import tutorapplication.model.Tutor;
import tutorapplication.others.Connect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BookingDAOMYSQL implements BookingDAO {

    private static final Logger logger = Logger.getLogger(BookingDAOMYSQL.class.getName());
    private static final String COLUMN_STUDENT_EMAIL = "student_email";
    private static final String COLUMN_TUTOR_EMAIL = "tutor_email";
    private static final String COLUMN_DAY = "day";
    private static final String COLUMN_TIME_SLOT = "time_slot";
    private static final String COLUMN_STATUS = "status";

    @Override
    public boolean saveBooking(Booking booking) throws LessonAlreadyBookedException {
        Lesson lesson = booking.getLesson();

        String checkQuery = "SELECT available FROM lessons WHERE tutor_email = ? AND day = ? AND time_slot = ?";
        try (Connection conn = Connect.getInstance().getDBConnection(); PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
            checkStmt.setString(1, lesson.getTutor().getEmail());
            checkStmt.setString(2, lesson.getDate());
            checkStmt.setString(3, lesson.getTime());

            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    boolean isAvailable = rs.getBoolean("available");
                    if (!isAvailable) {
                        throw new LessonAlreadyBookedException(lesson.getTutor().getEmail());
                    }
                }
            }
        } catch (SQLException _) {
            logger.log(Level.SEVERE, "Database error during lesson availability pre-check for tutor: {0}", lesson.getTutor().getEmail());
            return false;
        }

        String query = "INSERT INTO bookings (lesson_id, student_email, status) " +
                "SELECT id, ?, ? FROM lessons WHERE tutor_email = ? AND day = ? AND time_slot = ?";
        try (Connection conn = Connect.getInstance().getDBConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, booking.getStudent().getEmail());
            stmt.setString(2, booking.getStatus().name().toLowerCase());
            stmt.setString(3, lesson.getTutor().getEmail());
            stmt.setString(4, lesson.getDate());
            stmt.setString(5, lesson.getTime());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database error while persisting new booking record", e);
        }
        return false;
    }

    @Override
    public List<Booking> findPendingBookingsByTutor(String tutorEmail) {
        List<Booking> pendingBookings = new ArrayList<>();
        String query = "SELECT b.student_email, b.status, " +
                "l.tutor_email, l.day, l.time_slot, l.subject, l.price, l.available, " +
                "t.password AS tutor_password, t.name AS tutor_name, t.surname AS tutor_surname, " +
                "s.password AS student_password, s.name AS student_name, s.surname AS student_surname, s.student_id " +
                "FROM bookings b " +
                "JOIN lessons l ON b.lesson_id = l.id " +
                "JOIN users t ON l.tutor_email = t.email " +
                "JOIN users s ON b.student_email = s.email " +
                "WHERE l.tutor_email = ? AND b.status = 'booked'";

        try (Connection conn = Connect.getInstance().getDBConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, tutorEmail);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    try {
                        BookingStatus status = BookingStatus.valueOf(rs.getString(COLUMN_STATUS).trim().toUpperCase());
                        Tutor tutor = new Tutor(rs.getString(COLUMN_TUTOR_EMAIL), rs.getString("tutor_password"), rs.getString("tutor_name"), rs.getString("tutor_surname"));
                        Lesson lesson = new Lesson(rs.getString("subject"), rs.getString(COLUMN_DAY), rs.getString(COLUMN_TIME_SLOT), rs.getDouble("price"), tutor, rs.getBoolean("available"));
                        Student student = new Student(rs.getString(COLUMN_STUDENT_EMAIL), rs.getString("student_password"), rs.getString("student_name"), rs.getString("student_surname"), rs.getString("student_id"));

                        pendingBookings.add(new Booking(lesson, student, status));
                    } catch (IllegalArgumentException _) {
                        logger.log(Level.WARNING, "Invalid booking status found in DB");
                    }
                }
            }
        } catch (SQLException _) {
            logger.log(Level.SEVERE, "Database error while retrieving pending bookings for tutor: {0}", tutorEmail);
        }
        return pendingBookings;
    }

    @Override
    public boolean updateBookingStatus(Booking booking, String newStatus) {
        Lesson lesson = booking.getLesson();
        String query = "UPDATE bookings b JOIN lessons l ON b.lesson_id = l.id " +
                "SET b.status = ? " +
                "WHERE b.student_email = ? AND l.tutor_email = ? AND l.day = ? AND l.time_slot = ?";

        try (Connection conn = Connect.getInstance().getDBConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, newStatus.trim().toLowerCase());
            stmt.setString(2, booking.getStudent().getEmail());
            stmt.setString(3, lesson.getTutor().getEmail());
            stmt.setString(4, lesson.getDate());
            stmt.setString(5, lesson.getTime());

            return stmt.executeUpdate() > 0;
        } catch (SQLException _) {
            logger.log(Level.SEVERE, "Database error while updating status for booking");
            return false;
        }
    }

    @Override
    public List<Booking> findAllBookingsByStudent(String studentEmail) {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT b.student_email, b.status, " +
                "l.tutor_email, l.day, l.time_slot, l.subject, l.price, l.available, " +
                "t.password AS tutor_password, t.name AS tutor_name, t.surname AS tutor_surname, " +
                "s.password AS student_password, s.name AS student_name, s.surname AS student_surname, s.student_id " +
                "FROM bookings b " +
                "JOIN lessons l ON b.lesson_id = l.id " +
                "JOIN users t ON l.tutor_email = t.email " +
                "JOIN users s ON b.student_email = s.email " +
                "WHERE b.student_email = ?";

        try (Connection conn = Connect.getInstance().getDBConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, studentEmail);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    try {
                        BookingStatus status = BookingStatus.valueOf(rs.getString(COLUMN_STATUS).trim().toUpperCase());
                        Tutor tutor = new Tutor(rs.getString(COLUMN_TUTOR_EMAIL), rs.getString("tutor_password"), rs.getString("tutor_name"), rs.getString("tutor_surname"));
                        Lesson lesson = new Lesson(rs.getString("subject"), rs.getString(COLUMN_DAY), rs.getString(COLUMN_TIME_SLOT), rs.getDouble("price"), tutor, rs.getBoolean("available"));
                        Student student = new Student(rs.getString(COLUMN_STUDENT_EMAIL), rs.getString("student_password"), rs.getString("student_name"), rs.getString("student_surname"), rs.getString("student_id"));

                        bookings.add(new Booking(lesson, student, status));
                    } catch (IllegalArgumentException _) {
                        logger.log(Level.WARNING, "Invalid booking status found in DB");
                    }
                }
            }
        } catch (SQLException _) {
            logger.log(Level.SEVERE, "Database error while fetching all bookings for student: {0}", studentEmail);
        }
        return bookings;
    }

    @Override
    public boolean deleteBooking(Booking booking) {
        Lesson lesson = booking.getLesson();
        String query = "DELETE b FROM bookings b JOIN lessons l ON b.lesson_id = l.id " +
                "WHERE b.student_email = ? AND l.tutor_email = ? AND l.day = ? AND l.time_slot = ? " +
                "AND LOWER(b.status) IN ('BOOKED', 'ACCEPTED')";

        try (Connection conn = Connect.getInstance().getDBConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, booking.getStudent().getEmail());
            stmt.setString(2, lesson.getTutor().getEmail());
            stmt.setString(3, lesson.getDate());
            stmt.setString(4, lesson.getTime());

            return stmt.executeUpdate() > 0;
        } catch (SQLException _) {
            logger.log(Level.SEVERE, "Database error while deleting booking record");
            return false;
        }
    }

    @Override
    public Booking findBooking(String studentEmail, String tutorEmail, String date, String timeSlot) {
        String query = "SELECT b.student_email, b.status, " +
                "l.tutor_email, l.day, l.time_slot, l.subject, l.price, l.available, " +
                "t.password AS tutor_password, t.name AS tutor_name, t.surname AS tutor_surname, " +
                "s.password AS student_password, s.name AS student_name, s.surname AS student_surname, s.student_id " +
                "FROM bookings b " +
                "JOIN lessons l ON b.lesson_id = l.id " +
                "JOIN users t ON l.tutor_email = t.email " +
                "JOIN users s ON b.student_email = s.email " +
                "WHERE b.student_email = ? AND l.tutor_email = ? AND l.day = ? AND l.time_slot = ?";

        try (Connection conn = Connect.getInstance().getDBConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, studentEmail);
            stmt.setString(2, tutorEmail);
            stmt.setString(3, date);
            stmt.setString(4, timeSlot);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    try {
                        BookingStatus status = BookingStatus.valueOf(rs.getString(COLUMN_STATUS).trim().toUpperCase());
                        Tutor tutor = new Tutor(rs.getString(COLUMN_TUTOR_EMAIL), rs.getString("tutor_password"), rs.getString("tutor_name"), rs.getString("tutor_surname"));
                        Lesson lesson = new Lesson(rs.getString("subject"), rs.getString(COLUMN_DAY), rs.getString(COLUMN_TIME_SLOT), rs.getDouble("price"), tutor, rs.getBoolean("available"));
                        Student student = new Student(rs.getString(COLUMN_STUDENT_EMAIL), rs.getString("student_password"), rs.getString("student_name"), rs.getString("student_surname"), rs.getString("student_id"));

                        return new Booking(lesson, student, status);
                    } catch (IllegalArgumentException _) {
                        logger.log(Level.WARNING, "Invalid booking status found in DB");
                    }
                }
            }
        } catch (SQLException _) {
            logger.log(Level.SEVERE, "Database error during single booking lookup");
        }
        return null;
    }
}