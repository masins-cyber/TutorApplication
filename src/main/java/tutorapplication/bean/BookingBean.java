package tutorapplication.bean;

import tutorapplication.exception.BeanException;

public class BookingBean {
    private String studentEmail;
    private String status;
    private LessonBean lesson;

    public BookingBean() {
        // Default constructor for framework initialization
    }

    public void validate() throws BeanException {
        if (studentEmail == null || studentEmail.trim().isEmpty()) {
            throw new BeanException("Student email cannot be empty.");
        }
        if (lesson == null) {
            throw new BeanException("Lesson cannot be null.");
        }
        lesson.validate();
    }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LessonBean getLesson() { return lesson; }
    public void setLesson(LessonBean lesson) { this.lesson = lesson; }
}