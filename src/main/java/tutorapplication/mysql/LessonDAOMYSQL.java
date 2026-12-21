package tutorapplication.mysql;

import tutorapplication.dao.LessonDAO;
import tutorapplication.exception.LessonAlreadyInsertedException;
import tutorapplication.exception.LessonsNotFoundException;
import tutorapplication.model.Lesson;
import tutorapplication.model.Tutor;
import tutorapplication.others.Connect;
import tutorapplication.others.TimeSlotUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LessonDAOMYSQL implements LessonDAO {

    private static final Logger logger = Logger.getLogger(LessonDAOMYSQL.class.getName());

    @Override
    public void saveLesson(Lesson lesson) throws LessonAlreadyInsertedException {
        String checkQuery = "SELECT time_slot FROM lessons WHERE tutor_email = ? AND LOWER(day) = LOWER(?) AND available = 1";
        String insertQuery = "INSERT INTO lessons (subject, day, time_slot, price, tutor_email, available) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = Connect.getInstance().getDBConnection()) {
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setString(1, lesson.getTutor().getEmail());
                checkStmt.setString(2, lesson.getDate());

                try (ResultSet rs = checkStmt.executeQuery()) {
                    while (rs.next()) {
                        String existingSlot = rs.getString("time_slot");
                        if (TimeSlotUtils.isOverlapping(existingSlot, lesson.getTime())) {
                            throw new LessonAlreadyInsertedException(lesson.getTutor().getEmail());
                        }
                    }
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(insertQuery)) {
                stmt.setString(1, lesson.getSubject());
                stmt.setString(2, lesson.getDate());
                stmt.setString(3, lesson.getTime());
                stmt.setDouble(4, lesson.getPrice());
                stmt.setString(5, lesson.getTutor().getEmail());
                stmt.setBoolean(6, true);

                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new LessonAlreadyInsertedException(lesson.getTutor().getEmail());
            } else {
                logger.log(Level.SEVERE, "Database error during lesson persistence process", e);
            }
        }
    }

    @Override
    public List<Lesson> findLessonsByFilters(String subject, String date, String timeSlot, Double maxPrice) throws LessonsNotFoundException {
        List<Lesson> lessons = new ArrayList<>();

        String query = "SELECT l.subject, l.day, l.time_slot, l.price, l.tutor_email, l.available, u.password, u.name, u.surname " +
                "FROM lessons l JOIN users u ON l.tutor_email = u.email " +
                "WHERE LOWER(l.subject) = LOWER(?) " +
                "AND (LOWER(l.day) = LOWER(?) OR ? = '') " +
                "AND (l.time_slot = ? OR ? = '') " +
                "AND l.price <= ? AND l.available = 1";

        try (Connection conn = Connect.getInstance().getDBConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, subject);
            stmt.setString(2, date != null ? date : "");
            stmt.setString(3, date != null ? date : "");
            stmt.setString(4, timeSlot != null ? timeSlot : "");
            stmt.setString(5, timeSlot != null ? timeSlot : "");

            double finalPrice = java.util.Objects.requireNonNullElse(maxPrice, 999.99);
            stmt.setDouble(6, finalPrice);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Tutor tutor = new Tutor(
                            rs.getString("tutor_email"),
                            rs.getString("password"),
                            rs.getString("name"),
                            rs.getString("surname")
                    );
                    Lesson lesson = new Lesson(
                            rs.getString("subject"),
                            rs.getString("day"),
                            rs.getString("time_slot"),
                            rs.getDouble("price"),
                            tutor,
                            rs.getBoolean("available")
                    );
                    lessons.add(lesson);
                }
            }

            if (lessons.isEmpty()) {
                throw new LessonsNotFoundException();
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database error while retrieving filtered lessons", e);
        }
        return lessons;
    }

    @Override
    public Lesson findLesson(String tutorEmail, String date, String timeSlot) {
        String query = "SELECT l.subject, l.day, l.time_slot, l.price, l.tutor_email, l.available, u.password, u.name, u.surname " +
                "FROM lessons l JOIN users u ON l.tutor_email = u.email " +
                "WHERE l.tutor_email = ? AND l.day = ? AND l.time_slot = ?";

        try (Connection conn = Connect.getInstance().getDBConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, tutorEmail);
            stmt.setString(2, date);
            stmt.setString(3, timeSlot);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Tutor tutor = new Tutor(rs.getString("tutor_email"), rs.getString("password"), rs.getString("name"), rs.getString("surname"));
                    return new Lesson(rs.getString("subject"), rs.getString("day"), rs.getString("time_slot"), rs.getDouble("price"), tutor, rs.getBoolean("available"));
                }
            }
        } catch (SQLException _) {
            logger.log(Level.SEVERE, "Database error while looking up lesson for tutor: {0}", tutorEmail);
        }
        return null;
    }

    @Override
    public void updateLessonStatus(Lesson lesson, boolean available) {
        String query = "UPDATE lessons SET available = ? WHERE tutor_email = ? AND day = ? AND time_slot = ?";

        try (Connection conn = Connect.getInstance().getDBConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setBoolean(1, available);
            stmt.setString(2, lesson.getTutor().getEmail());
            stmt.setString(3, lesson.getDate());
            stmt.setString(4, lesson.getTime());

            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database error while updating available flag status for lesson", e);
        }
    }
}