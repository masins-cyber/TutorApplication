package tutorapplication.mapper;

import tutorapplication.bean.UserBean;
import tutorapplication.model.Student;
import tutorapplication.model.Tutor;

public final class UserMapper {

    private UserMapper() {}

    public static UserBean toStudentBean(Student student) {
        if (student == null) return null;

        UserBean bean = new UserBean();
        bean.setEmail(student.getEmail());
        bean.setName(student.getName());
        bean.setSurname(student.getSurname());
        bean.setRole(student.getRole().name());
        bean.setStudentId(student.getStudentId());
        return bean;
    }

    public static UserBean toTutorBean(Tutor tutor) {
        if (tutor == null) return null;

        UserBean bean = new UserBean();
        bean.setEmail(tutor.getEmail());
        bean.setName(tutor.getName());
        bean.setSurname(tutor.getSurname());
        bean.setRole(tutor.getRole().name());
        return bean;
    }

    public static Student toStudentModel(UserBean bean)  {
        if (bean == null) return null;

        return new Student(
                bean.getEmail(),
                bean.getPassword(),
                bean.getName(),
                bean.getSurname(),
                bean.getStudentId()
        );
    }

    public static Tutor toTutorModel(UserBean bean) {
        if (bean == null) return null;

        return new Tutor(
                bean.getEmail(),
                bean.getPassword(),
                bean.getName(),
                bean.getSurname()
        );
    }
}
