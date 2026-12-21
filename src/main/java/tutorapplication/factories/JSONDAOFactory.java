package tutorapplication.factories;

import tutorapplication.dao.BookingDAO;
import tutorapplication.dao.LessonDAO;
import tutorapplication.dao.StudentDAO;
import tutorapplication.dao.TutorDAO;
import tutorapplication.json.BookingDAOJSON;
import tutorapplication.json.LessonDAOJSON;
import tutorapplication.json.StudentDAOJSON;
import tutorapplication.json.TutorDAOJSON;

public class JSONDAOFactory extends FactoryDAO {

    private final StudentDAO studentDAO = new StudentDAOJSON();
    private final TutorDAO tutorDAO = new TutorDAOJSON();
    private final LessonDAO lessonDAO = new LessonDAOJSON();
    private final BookingDAO bookingDAO = new BookingDAOJSON();

    private JSONDAOFactory() {}

    private static class LazyContainer {
        private static final JSONDAOFactory INSTANCE = new JSONDAOFactory();
    }

    public static JSONDAOFactory getInstance() {
        return LazyContainer.INSTANCE;
    }

    @Override
    public StudentDAO createStudentDAO() { return studentDAO; }

    @Override
    public TutorDAO createTutorDAO() { return tutorDAO; }

    @Override
    public LessonDAO createLessonDAO() { return lessonDAO; }

    @Override
    public BookingDAO createBookingDAO() { return bookingDAO; }
}
