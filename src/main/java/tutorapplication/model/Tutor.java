package tutorapplication.model;

import tutorapplication.enums.Role;

public class Tutor {
    private final String email;
    private final String password;
    private final String name;
    private final String surname;

    public Tutor(String email, String password, String name, String surname) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.surname = surname;
    }

    public Lesson createLesson(String subject, String day, String timeSlot, double price) {
        return new Lesson(subject, day, timeSlot, price, this);
    }

    public boolean evaluateBooking(Booking booking, boolean accepted) {
        if (booking == null || booking.getLesson() == null || !booking.getLesson().isTaughtBy(this)) {
            return false;
        }
        if (accepted) {
            return booking.accept();
        } else {
            return booking.reject();
        }
    }

    public Role getRole() {
        return Role.TUTOR;
    }

    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getSurname() { return surname; }
}
