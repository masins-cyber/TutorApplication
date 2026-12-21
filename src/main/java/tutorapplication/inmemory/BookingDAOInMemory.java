package tutorapplication.inmemory;

import tutorapplication.dao.BookingDAO;
import tutorapplication.model.Booking;
import tutorapplication.enums.BookingStatus;
import tutorapplication.model.Lesson;

import java.util.ArrayList;
import java.util.List;

public class BookingDAOInMemory implements BookingDAO {
    private static final List<Booking> bookingsTable = new ArrayList<>();

    private BookingStatus parseStatus(String statusStr) {
        if (statusStr == null)
            return null;
        try {
            return BookingStatus.valueOf(statusStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private boolean isSameBooking(Booking b1, Booking b2) {
        if (b1 == null || b2 == null)
            return false;
        Lesson l1 = b1.getLesson();
        Lesson l2 = b2.getLesson();
        if (l1 == null || l2 == null)
            return false;

        return b1.getStudent().getEmail().equalsIgnoreCase(b2.getStudent().getEmail()) && l1.getTutor().getEmail().equalsIgnoreCase(l2.getTutor().getEmail()) && l1.getDate().equalsIgnoreCase(l2.getDate()) && l1.getTime().equalsIgnoreCase(l2.getTime());
    }

    @Override
    public boolean saveBooking(Booking booking) {
        if (booking == null) return false;

        Booking bookingToSave = new Booking(booking.getLesson(), booking.getStudent(), booking.getStatus());
        bookingsTable.add(bookingToSave);
        return true;
    }

    @Override
    public List<Booking> findPendingBookingsByTutor(String tutorEmail) {
        List<Booking> pendingBookings = new ArrayList<>();
        for (Booking b : bookingsTable) {
            if (b.getStatus() == BookingStatus.BOOKED && b.getLesson() != null && b.getLesson().getTutor().getEmail().equalsIgnoreCase(tutorEmail)) {
                pendingBookings.add(b);
            }
        }
        return pendingBookings;
    }

    @Override
    public boolean updateBookingStatus(Booking booking, String newStatus) {
        BookingStatus targetStatus = parseStatus(newStatus);
        if (targetStatus == null) return false;

        for (Booking b : bookingsTable) {
            if (isSameBooking(b, booking)) {
                if (targetStatus == BookingStatus.ACCEPTED) {
                    b.accept();
                } else if (targetStatus == BookingStatus.REJECTED) {
                    b.reject();
                } else if (targetStatus == BookingStatus.CANCELLED) {
                    b.cancel();
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Booking> findAllBookingsByStudent(String studentEmail) {
        List<Booking> bookings = new ArrayList<>();
        for (Booking b : bookingsTable) {
            if (b.getStudent().getEmail().equalsIgnoreCase(studentEmail)) {
                bookings.add(b);
            }
        }
        return bookings;
    }

    @Override
    public boolean deleteBooking(Booking booking) {
        return bookingsTable.removeIf(b -> isSameBooking(b, booking));
    }

    @Override
    public Booking findBooking(String studentEmail, String tutorEmail, String date, String timeSlot) {
        for (Booking b : bookingsTable) {
            Lesson l = b.getLesson();
            if (b.getStudent().getEmail().equalsIgnoreCase(studentEmail) && l != null && l.getTutor().getEmail().equalsIgnoreCase(tutorEmail) && l.getDate().equalsIgnoreCase(date) && l.getTime().equalsIgnoreCase(timeSlot)) {
                return b;
            }
        }
        return null;
    }
}