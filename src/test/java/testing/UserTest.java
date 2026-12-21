package testing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tutorapplication.bean.BookingBean;
import tutorapplication.bean.LessonBean;
import tutorapplication.bean.UserBean;
import tutorapplication.controller.BookingController;
import tutorapplication.controller.RegistrationController;
import tutorapplication.exception.EmailAlreadyInUseException;
import tutorapplication.exception.LessonAlreadyBookedException;
import tutorapplication.exception.LessonAlreadyInsertedException;
import tutorapplication.exception.LessonsNotFoundException;
import tutorapplication.others.Config;
import tutorapplication.others.Print;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {
    private BookingController bookingController;

    @BeforeEach
    void setUp() {
        Config.setPersistenceType("mysql");
        bookingController = new BookingController();
    }

    @Test
    void testSearchLessonNonExistentFilters() {
        LessonBean lessonBean = new LessonBean();

        lessonBean.setSubject("NonExistentLesson");
        lessonBean.setDay("");
        lessonBean.setTimeSlot("");
        lessonBean.setMaxPrice(0.0);

        LessonsNotFoundException ex = assertThrows(
                LessonsNotFoundException.class,
                () -> bookingController.searchLessons(lessonBean),
                "The system should throw LessonsNotFoundException"
        );

        assertEquals("No available lessons match the search criteria entered.", ex.getMessage());

        Print.println("Non-existent Filters Test: OK (LessonsNotFoundException correctly verified)");
    }

    @Test
    void testRequestDuplicateBooking() {
        RegistrationController registrationController = new RegistrationController();

        String tutorEmail = "simix@gmail.com";
        String studentEmail = "student_" + System.currentTimeMillis() + "@test.it";
        String uniqueTimeSlot = "T_" + (System.currentTimeMillis() % 10000);

        try {
            UserBean tutorBean = new UserBean();
            tutorBean.setEmail(tutorEmail);
            tutorBean.setPassword("simix");
            tutorBean.setName("Simone");
            tutorBean.setSurname("Tutor");
            tutorBean.setRole("TUTOR");
            registrationController.register(tutorBean);
        } catch (EmailAlreadyInUseException e) {
            Print.errorPrint(e.getMessage());
        } catch (Exception e) {
            Print.errorPrint("Setup Tutor warning: " + e.getMessage());
        }

        try {
            UserBean studentBean = new UserBean();
            studentBean.setEmail(studentEmail);
            studentBean.setPassword("password123");
            studentBean.setName("Marco");
            studentBean.setSurname("Test");
            studentBean.setRole("STUDENT");
            studentBean.setStudentId("0123456");
            registrationController.register(studentBean);
        } catch (Exception e) {
            Print.errorPrint("Setup Student warning: " + e.getMessage());
        }

        LessonBean lessonBean = new LessonBean();
        lessonBean.setSubject("Test");
        lessonBean.setDay("MONDAY");
        lessonBean.setTimeSlot(uniqueTimeSlot);
        lessonBean.setMaxPrice(50.0);

        assertDoesNotThrow(() -> {
            try {
                bookingController.addLesson(lessonBean, tutorEmail);
            } catch (LessonAlreadyInsertedException _) {
                Print.errorPrint("Lesson already inserted.");
            }
        }, "The trial lesson must be successfully inserted into the DB without raising exceptions.");

        final BookingBean bookingBean = new BookingBean();
        bookingBean.setStudentEmail(studentEmail);

        assertDoesNotThrow(() -> {
            try {
                List<LessonBean> lessonsFound = bookingController.searchLessons(lessonBean);
                assertFalse(lessonsFound.isEmpty(), "The lesson must be findable through filters.");

                LessonBean found = lessonsFound.getFirst();
                bookingBean.setTutorEmail(found.getTutorEmail());
                bookingBean.setDate(found.getDay());
                bookingBean.setTime(found.getTimeSlot());
                bookingBean.setSubject(found.getSubject());
            } catch (LessonsNotFoundException _) {
                Print.errorPrint("Lessons not found.");
            }
        }, "Failure to retrieve the inserted lesson natural key mapping.");

        assertDoesNotThrow(() -> {
            boolean booked = bookingController.bookLesson(bookingBean);
            assertTrue(booked, "Your first reservation must succeed and return true.");
        }, "The first booking on an available lesson should not raise exceptions.");

        assertThrows(
                LessonAlreadyBookedException.class,
                () -> bookingController.bookLesson(bookingBean),
                "The controller must prevent a second booking by raising LessonAlreadyBookedException."
        );

        Print.println("Duplicate Booking Test: OK (the controller successfully prevents double booking)");
    }
}