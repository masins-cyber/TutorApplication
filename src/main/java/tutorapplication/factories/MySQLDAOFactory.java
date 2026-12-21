package tutorapplication.factories;

import tutorapplication.dao.BookingDAO;
import tutorapplication.dao.LessonDAO;
import tutorapplication.dao.StudentDAO;
import tutorapplication.dao.TutorDAO;
import tutorapplication.mysql.BookingDAOMYSQL;
import tutorapplication.mysql.LessonDAOMYSQL;
import tutorapplication.mysql.StudentDAOMYSQL;
import tutorapplication.mysql.TutorDAOMYSQL;

public class MySQLDAOFactory extends FactoryDAO {

    private final StudentDAO studentDAO = new StudentDAOMYSQL();
    private final TutorDAO tutorDAO = new TutorDAOMYSQL();
    private final LessonDAO lessonDAO = new LessonDAOMYSQL();
    private final BookingDAO bookingDAO = new BookingDAOMYSQL();

    private MySQLDAOFactory() {}

    private static class LazyContainer {
        private static final MySQLDAOFactory INSTANCE = new MySQLDAOFactory();
    }

    public static MySQLDAOFactory getInstance() {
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
