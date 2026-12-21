package tutorapplication.model;

import tutorapplication.enums.BookingStatus;
import tutorapplication.enums.Role;

public class Student {
    private final String email;
    private final String password;
    private final String name;
    private final String surname;
    private final String studentId;

    public Student(String email, String password, String name, String surname, String studentId) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.surname = surname;
        this.studentId = studentId;
    }

    public Booking bookLesson(Lesson lesson) {
        if (lesson == null) {
            return null;
        }
        return new Booking(lesson, this, BookingStatus.BOOKED);
    }

    public Role getRole() {
        return Role.STUDENT;
    }

    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getSurname() { return surname; }
    public String getStudentId() { return studentId; }
}
