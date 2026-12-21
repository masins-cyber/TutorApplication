package tutorapplication.controller;

import tutorapplication.bean.BookingBean;
import tutorapplication.bean.LessonBean;
import tutorapplication.dao.BookingDAO;
import tutorapplication.dao.LessonDAO;
import tutorapplication.dao.StudentDAO;
import tutorapplication.dao.TutorDAO;
import tutorapplication.exception.LessonAlreadyBookedException;
import tutorapplication.exception.LessonAlreadyInsertedException;
import tutorapplication.exception.LessonsNotFoundException;
import tutorapplication.mapper.BookingMapper;
import tutorapplication.mapper.LessonMapper;
import tutorapplication.model.Booking;
import tutorapplication.model.Lesson;
import tutorapplication.model.Student;
import tutorapplication.model.Tutor;
import tutorapplication.factories.FactoryDAO;

import java.util.ArrayList;
import java.util.List;

public class BookingController {
    private final LessonDAO lessonDAO;
    private final BookingDAO bookingDAO;
    private final TutorDAO tutorDAO;
    private final StudentDAO studentDAO;

    public BookingController() {
        this.lessonDAO = FactoryDAO.getLessonDAO();
        this.bookingDAO = FactoryDAO.getBookingDAO();
        this.tutorDAO = FactoryDAO.getTutorDAO();
        this.studentDAO = FactoryDAO.getStudentDAO();
    }

    public void addLesson(LessonBean lessonBean, String tutorEmail) throws LessonAlreadyInsertedException {
        Tutor tutor = tutorDAO.findTutorByEmail(tutorEmail);
        if (tutor == null) {
            throw new LessonAlreadyInsertedException(tutorEmail);
        }

        Lesson lesson = LessonMapper.toModel(lessonBean, tutor);
        lessonDAO.saveLesson(lesson);
    }

    public List<LessonBean> searchLessons(LessonBean searchBean) throws LessonsNotFoundException {
        List<Lesson> lessons = lessonDAO.findLessonsByFilters(searchBean.getSubject(), searchBean.getDay(), searchBean.getTimeSlot(), searchBean.getMaxPrice());

        if (lessons == null || lessons.isEmpty()) {
            throw new LessonsNotFoundException();
        }

        List<LessonBean> beanList = new ArrayList<>();
        for (Lesson l : lessons) {
            beanList.add(LessonMapper.toBean(l));
        }
        return beanList;
    }

    public LessonBean getLessonDetails(String tutorEmail, String date, String timeSlot) {
        Lesson lesson = lessonDAO.findLesson(tutorEmail, date, timeSlot);
        return LessonMapper.toBean(lesson);
    }

    public boolean bookLesson(BookingBean bookingBean) throws LessonAlreadyBookedException {
        Lesson lesson = lessonDAO.findLesson(bookingBean.getTutorEmail(), bookingBean.getDate(), bookingBean.getTime());
        if (lesson == null || !lesson.book()) {
            throw new LessonAlreadyBookedException(bookingBean.getTutorEmail());
        }

        Student student = studentDAO.findStudentByEmail(bookingBean.getStudentEmail());
        if (student == null) {
            return false;
        }

        Booking booking = BookingMapper.toModel(lesson, student);
        if (booking == null) {
            return false;
        }

        boolean saved = bookingDAO.saveBooking(booking);
        if (saved) {
            lessonDAO.updateLessonStatus(lesson, lesson.isAvailable());
            return true;
        }
        return false;
    }

    public List<BookingBean> getPendingBookings(String tutorEmail) {
        List<Booking> bookings = bookingDAO.findPendingBookingsByTutor(tutorEmail);
        List<BookingBean> beanList = new ArrayList<>();
        for (Booking b : bookings) {
            beanList.add(BookingMapper.toBean(b));
        }
        return beanList;
    }

    public boolean processTutorDecision(BookingBean bookingBean, String decision) {
        Booking booking = bookingDAO.findBooking(bookingBean.getStudentEmail(), bookingBean.getTutorEmail(), bookingBean.getDate(), bookingBean.getTime());
        if (booking == null || booking.getLesson() == null) {
            return false;
        }

        Tutor tutor = booking.getLesson().getTutor();
        if (tutor == null || !tutorDAO.existsByEmail(tutor.getEmail())) {
            return false;
        }

        if (decision.equalsIgnoreCase("accept")) {
            if (tutor.evaluateBooking(booking, true)) {
                return bookingDAO.updateBookingStatus(booking, booking.getStatus().name().toLowerCase());
            }
            return false;
        } else if (decision.equalsIgnoreCase("reject")) {
            if (tutor.evaluateBooking(booking, false)) {
                boolean bookingUpdated = bookingDAO.updateBookingStatus(booking, booking.getStatus().name().toLowerCase());
                if (bookingUpdated) {
                    lessonDAO.updateLessonStatus(booking.getLesson(), booking.getLesson().isAvailable());
                    return studentDAO.existsByEmail(booking.getStudent().getEmail());
                }
            }
            return false;
        }
        return false;
    }

    public List<BookingBean> getAllStudentBookings(String studentEmail) {
        List<Booking> bookings = bookingDAO.findAllBookingsByStudent(studentEmail);
        List<BookingBean> beanList = new ArrayList<>();
        for (Booking b : bookings) {
            beanList.add(BookingMapper.toBean(b));
        }
        return beanList;
    }

    public boolean cancelStudentBooking(BookingBean bookingBean) {
        Booking booking = bookingDAO.findBooking(bookingBean.getStudentEmail(), bookingBean.getTutorEmail(), bookingBean.getDate(), bookingBean.getTime());
        if (booking == null) {
            return false;
        }

        booking.cancel();
        boolean bookingDeleted = bookingDAO.deleteBooking(booking);

        if (bookingDeleted && booking.getLesson() != null) {
            lessonDAO.updateLessonStatus(booking.getLesson(), booking.getLesson().isAvailable());
            return true;
        }
        return false;
    }
}