package tutorapplication.json;

import tutorapplication.dao.BookingDAO;
import tutorapplication.enums.BookingStatus;
import tutorapplication.model.Booking;
import tutorapplication.model.Lesson;
import tutorapplication.model.Student;
import tutorapplication.model.Tutor;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BookingDAOJSON implements BookingDAO {

    private static final Logger logger = Logger.getLogger(BookingDAOJSON.class.getName());
    private static final String FILE_PATH = "data/bookings.txt";

    private List<Booking> loadBookingsFromFile() {
        List<Booking> bookings = new ArrayList<>();
        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return bookings;
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "JSON Parsing Engine: Unable to read bookings from file", e);
            return bookings;
        }

        String content = sb.toString().trim();
        if (content.isEmpty() || content.equals("[]")) {
            return bookings;
        }
        content = content.substring(1, content.length() - 1).trim();
        String[] bookingBlocks = content.split("},");

        for (String bookingBlock : bookingBlocks) {
            String block = bookingBlock.trim();
            if (!block.endsWith("}")) {
                block = block + "}";
            }
            String studentEmail = extractJsonValue(block, "student_email");
            String tutorEmail = extractJsonValue(block, "tutor_email");
            String subject = extractJsonValue(block, "subject");
            String day = extractJsonValue(block, "day");
            String timeSlot = extractJsonValue(block, "time_slot");
            String priceStr = extractJsonValue(block, "price");
            String statusStr = extractJsonValue(block, "status");

            if (studentEmail != null && tutorEmail != null && day != null && timeSlot != null && statusStr != null) {
                BookingStatus status = parseStatus(statusStr);
                if (status != null) {
                    Tutor tutor = new Tutor(tutorEmail, "", "", "");
                    double price = 0.0;
                    if (priceStr != null) {
                        try {
                            price = Double.parseDouble(priceStr);
                        } catch (NumberFormatException _) {
                            price = 0.0;
                        }
                    }
                    Lesson lesson = new Lesson(subject != null ? subject : "", day, timeSlot, price, tutor, false);
                    Student student = new Student(studentEmail, "", "", "", "");
                    bookings.add(new Booking(lesson, student, status));
                }
            }
        }
        return bookings;
    }

    private void saveBookingsToFile(List<Booking> bookings) {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("[\n");
        for (int i = 0; i < bookings.size(); i++) {
            Booking b = bookings.get(i);
            Lesson l = b.getLesson();
            jsonBuilder.append("  {");
            jsonBuilder.append("\"student_email\":\"").append(b.getStudent().getEmail()).append("\",");
            jsonBuilder.append("\"tutor_email\":\"").append(l.getTutor().getEmail()).append("\",");
            jsonBuilder.append("\"subject\":\"").append(l.getSubject() != null ? l.getSubject() : "").append("\",");
            jsonBuilder.append("\"day\":\"").append(l.getDate()).append("\",");
            jsonBuilder.append("\"time_slot\":\"").append(l.getTime()).append("\",");
            jsonBuilder.append("\"price\":\"").append(l.getPrice()).append("\",");
            jsonBuilder.append("\"status\":\"").append(b.getStatus().name().toLowerCase()).append("\"");
            jsonBuilder.append("}");
            if (i < bookings.size() - 1) {
                jsonBuilder.append(",\n");
            } else {
                jsonBuilder.append("\n");
            }
        }
        jsonBuilder.append("]");

        File file = new File(FILE_PATH);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            logger.log(Level.SEVERE, "Unable to create directory: {0}", parentDir.getAbsolutePath());
            return;
        }
        try (BufferedWriter out = new BufferedWriter(new FileWriter(file))) {
            out.write(jsonBuilder.toString());
        } catch (IOException e) {
            logger.log(Level.SEVERE, "JSON Serialization Engine: Unable to write bookings to file", e);
        }
    }

    private BookingStatus parseStatus(String statusStr) {
        if (statusStr == null) return null;
        try {
            return BookingStatus.valueOf(statusStr.trim().toUpperCase());
        } catch (IllegalArgumentException _) {
            return null;
        }
    }

    private String extractJsonValue(String block, String key) {
        String searchKey = "\"" + key + "\":\"";
        int startIndex = block.indexOf(searchKey);
        if (startIndex == -1) {
            return null;
        }
        startIndex += searchKey.length();
        int endIndex = block.indexOf("\"", startIndex);
        if (endIndex == -1) {
            return null;
        }
        return block.substring(startIndex, endIndex);
    }

    private boolean isSameBooking(Booking b1, Booking b2) {
        if (b1 == null || b2 == null) return false;
        Lesson l1 = b1.getLesson();
        Lesson l2 = b2.getLesson();
        if (l1 == null || l2 == null) return false;

        return b1.getStudent().getEmail().equalsIgnoreCase(b2.getStudent().getEmail()) && l1.getTutor().getEmail().equalsIgnoreCase(l2.getTutor().getEmail()) && l1.getDate().equalsIgnoreCase(l2.getDate()) && l1.getTime().equalsIgnoreCase(l2.getTime());
    }

    @Override
    public boolean saveBooking(Booking booking) {
        if (booking == null) return false;

        List<Booking> db = loadBookingsFromFile();
        db.add(new Booking(booking.getLesson(), booking.getStudent(), booking.getStatus()));
        saveBookingsToFile(db);
        return true;
    }

    @Override
    public List<Booking> findPendingBookingsByTutor(String tutorEmail) {
        List<Booking> pendingBookings = new ArrayList<>();
        for (Booking b : loadBookingsFromFile()) {
            if (b.getStatus() == BookingStatus.BOOKED && b.getLesson() != null && b.getLesson().getTutor().getEmail().equalsIgnoreCase(tutorEmail)) {
                pendingBookings.add(b);
            }
        }
        return pendingBookings;
    }

    @Override
    public boolean updateBookingStatus(Booking booking, String newStatus) {
        BookingStatus targetStatus = parseStatus(newStatus);
        if (targetStatus == null)
            return false;

        List<Booking> db = loadBookingsFromFile();
        for (Booking b : db) {
            if (isSameBooking(b, booking)) {
                if (targetStatus == BookingStatus.ACCEPTED) {
                    b.accept();
                } else if (targetStatus == BookingStatus.REJECTED) {
                    b.reject();
                } else if (targetStatus == BookingStatus.CANCELLED) {
                    b.cancel();
                }
                saveBookingsToFile(db);
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Booking> findAllBookingsByStudent(String studentEmail) {
        List<Booking> bookings = new ArrayList<>();
        for (Booking b : loadBookingsFromFile()) {
            if (b.getStudent().getEmail().equalsIgnoreCase(studentEmail)) {
                bookings.add(b);
            }
        }
        return bookings;
    }

    @Override
    public boolean deleteBooking(Booking booking) {
        if (booking == null) {
            return false;
        }
        List<Booking> db = loadBookingsFromFile();
        boolean removed = db.removeIf(b -> isSameBooking(b, booking) && (b.getStatus() == BookingStatus.BOOKED || b.getStatus() == BookingStatus.ACCEPTED));
        if (removed) {
            saveBookingsToFile(db);
        }
        return removed;
    }

    @Override
    public Booking findBooking(String studentEmail, String tutorEmail, String date, String timeSlot) {
        for (Booking b : loadBookingsFromFile()) {
            Lesson l = b.getLesson();
            if (b.getStudent().getEmail().equalsIgnoreCase(studentEmail) && l != null && l.getTutor().getEmail().equalsIgnoreCase(tutorEmail) && l.getDate().equalsIgnoreCase(date) && l.getTime().equalsIgnoreCase(timeSlot)) {
                return b;
            }
        }
        return null;
    }
}
