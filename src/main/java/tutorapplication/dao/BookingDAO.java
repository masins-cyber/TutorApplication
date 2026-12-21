package tutorapplication.dao;

import tutorapplication.exception.LessonAlreadyBookedException;
import tutorapplication.model.Booking;

import java.util.List;

public interface BookingDAO {
    boolean saveBooking(Booking booking) throws LessonAlreadyBookedException;
    List<Booking> findPendingBookingsByTutor(String tutorEmail);
    boolean updateBookingStatus(Booking booking, String newStatus);
    List<Booking> findAllBookingsByStudent(String studentEmail);
    boolean deleteBooking(Booking booking);
    Booking findBooking(String studentEmail, String tutorEmail, String date, String timeSlot);
}
