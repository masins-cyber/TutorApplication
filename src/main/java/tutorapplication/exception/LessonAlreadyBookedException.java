package tutorapplication.exception;

public class LessonAlreadyBookedException extends Exception {
    public LessonAlreadyBookedException(String tutorEmail) {
        super("Error: The lesson with tutor " + tutorEmail + " has already been booked by another student!");
    }
}

