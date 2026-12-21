package tutorapplication.factories;

import tutorapplication.dao.BookingDAO;
import tutorapplication.dao.LessonDAO;
import tutorapplication.dao.StudentDAO;
import tutorapplication.dao.TutorDAO;
import tutorapplication.inmemory.BookingDAOInMemory;
import tutorapplication.inmemory.LessonDAOInMemory;
import tutorapplication.inmemory.StudentDAOInMemory;
import tutorapplication.inmemory.TutorDAOInMemory;

public class InMemoryDAOFactory extends FactoryDAO {

    private final StudentDAO studentDAO = new StudentDAOInMemory();
    private final TutorDAO tutorDAO = new TutorDAOInMemory();
    private final LessonDAO lessonDAO = new LessonDAOInMemory();
    private final BookingDAO bookingDAO = new BookingDAOInMemory();

    private InMemoryDAOFactory() {}

    private static class LazyContainer {
        private static final InMemoryDAOFactory INSTANCE = new InMemoryDAOFactory();
    }

    public static InMemoryDAOFactory getInstance() {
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