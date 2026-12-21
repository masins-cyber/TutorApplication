package tutorapplication.model;

import tutorapplication.enums.BookingStatus;

public class Booking {
    private final Lesson lesson;
    private final Student student;
    private BookingStatus status;

    public Booking(Lesson lesson, Student student, BookingStatus status) {
        this.lesson = lesson;
        this.student = student;
        this.status = status;
    }

    public boolean accept() {
        if (this.status != BookingStatus.BOOKED) {
            return false;
        }
        this.status = BookingStatus.ACCEPTED;
        return true;
    }

    public boolean reject() {
        if (this.status != BookingStatus.BOOKED) {
            return false;
        }
        this.status = BookingStatus.REJECTED;
        if (this.lesson != null) {
            this.lesson.release();
        }
        return true;
    }

    public void cancel() {
        this.status = BookingStatus.CANCELLED;
        if (this.lesson != null) {
            this.lesson.release();
        }
    }

    public Lesson getLesson() { return lesson; }
    public Student getStudent() { return student; }
    public BookingStatus getStatus() { return status; }
}

