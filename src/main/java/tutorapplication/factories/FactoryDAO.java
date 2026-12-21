package tutorapplication.factories;

import tutorapplication.dao.BookingDAO;
import tutorapplication.dao.LessonDAO;
import tutorapplication.dao.StudentDAO;
import tutorapplication.dao.TutorDAO;
import tutorapplication.others.Config;

public abstract class FactoryDAO {

    private static final String MEMORY = "memory";
    private static final String JSON = "json";

    protected FactoryDAO() {}

    private static class LazyContainer {
        private static final FactoryDAO INSTANCE = initFactory();

        private static FactoryDAO initFactory() {
            String daoType = Config.getPersistenceType();
            if (JSON.equalsIgnoreCase(daoType)) {
                return JSONDAOFactory.getInstance();
            } else if (MEMORY.equalsIgnoreCase(daoType)) {
                return InMemoryDAOFactory.getInstance();
            }
            return MySQLDAOFactory.getInstance();
        }
    }

    public static FactoryDAO getInstance() {
        return LazyContainer.INSTANCE;
    }

    public abstract StudentDAO createStudentDAO();
    public abstract TutorDAO createTutorDAO();
    public abstract LessonDAO createLessonDAO();
    public abstract BookingDAO createBookingDAO();

    public static StudentDAO getStudentDAO() {
        return getInstance().createStudentDAO();
    }

    public static TutorDAO getTutorDAO() {
        return getInstance().createTutorDAO();
    }

    public static LessonDAO getLessonDAO() {
        return getInstance().createLessonDAO();
    }

    public static BookingDAO getBookingDAO() {
        return getInstance().createBookingDAO();
    }
}