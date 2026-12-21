package tutorapplication.controller;

import tutorapplication.bean.UserBean;
import tutorapplication.dao.StudentDAO;
import tutorapplication.dao.TutorDAO;
import tutorapplication.exception.EmailAlreadyInUseException;
import tutorapplication.exception.InvalidEmailException;
import tutorapplication.mapper.UserMapper;
import tutorapplication.enums.Role;
import tutorapplication.model.Student;
import tutorapplication.model.Tutor;
import tutorapplication.factories.FactoryDAO;

public class RegistrationController {

    private final StudentDAO studentDAO;
    private final TutorDAO tutorDAO;

    public RegistrationController() {
        this.studentDAO = FactoryDAO.getStudentDAO();
        this.tutorDAO = FactoryDAO.getTutorDAO();
    }

    public boolean register(UserBean userBean) throws EmailAlreadyInUseException, InvalidEmailException {
        String email = userBean.getEmail();
        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new InvalidEmailException(email);
        }

        if (studentDAO.existsByEmail(email) || tutorDAO.existsByEmail(email)) {
            throw new EmailAlreadyInUseException(email);
        }

        if (userBean.getRole() == null) {
            return false;
        }

        Role role;
        try {
            role = Role.valueOf(userBean.getRole().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return false;
        }

        if (role == Role.STUDENT) {
            Student newStudent = UserMapper.toStudentModel(userBean);
            studentDAO.saveStudent(newStudent);
        } else {
            Tutor newTutor = UserMapper.toTutorModel(userBean);
            tutorDAO.saveTutor(newTutor);
        }
        return true;
    }
}
