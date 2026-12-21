package tutorapplication.mapper;

import tutorapplication.bean.BookingBean;
import tutorapplication.model.Booking;
import tutorapplication.model.Lesson;
import tutorapplication.model.Student;
import tutorapplication.model.Tutor;

public final class BookingMapper {

    private BookingMapper() {}

    public static BookingBean toBean(Booking booking) {
        if (booking == null) return null;

        BookingBean bean = new BookingBean();
        if (booking.getStudent() != null) {
            bean.setStudentEmail(booking.getStudent().getEmail());
        }
        if (booking.getStatus() != null) {
            bean.setStatus(booking.getStatus().name().toLowerCase());
        }

        Lesson lesson = booking.getLesson();
        if (lesson != null) {
            bean.setSubject(lesson.getSubject());
            bean.setDate(lesson.getDate());
            bean.setTime(lesson.getTime());

            Tutor tutor = lesson.getTutor();
            if (tutor != null) {
                bean.setTutorEmail(tutor.getEmail());
            }
        }
        return bean;
    }

    public static Booking toModel(Lesson lesson, Student student) {
        if (lesson == null || student == null) return null;
        return student.bookLesson(lesson);
    }
}