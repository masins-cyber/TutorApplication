package tutorapplication.controller;

import tutorapplication.bean.LoginBean;
import tutorapplication.bean.UserBean;
import tutorapplication.dao.StudentDAO;
import tutorapplication.dao.TutorDAO;
import tutorapplication.exception.WrongCredentialsException;
import tutorapplication.mapper.UserMapper;
import tutorapplication.model.Student;
import tutorapplication.model.Tutor;
import tutorapplication.factories.FactoryDAO;

public class LoginController {

    private final StudentDAO studentDAO;
    private final TutorDAO tutorDAO;

    public LoginController() {
        this.studentDAO = FactoryDAO.getStudentDAO();
        this.tutorDAO = FactoryDAO.getTutorDAO();
    }

    public UserBean login(LoginBean loginBean) throws WrongCredentialsException {
        if (loginBean.isTutor()) {
            Tutor tutor = tutorDAO.findTutorByEmailAndPassword(loginBean.getEmail(), loginBean.getPassword());
            if (tutor == null) {
                throw new WrongCredentialsException();
            }
            return UserMapper.toTutorBean(tutor);
        } else {
            Student student = studentDAO.findStudentByEmailAndPassword(loginBean.getEmail(), loginBean.getPassword());
            if (student == null) {
                throw new WrongCredentialsException();
            }
            return UserMapper.toStudentBean(student);
        }
    }
}