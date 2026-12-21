package tutorapplication.model;

public class Lesson {
    private final String subject;
    private final String date;
    private final String time;
    private final double price;
    private final Tutor tutor;
    private boolean isAvailable;

    public Lesson(String subject, String date, String time, double price, Tutor tutor) {
        this(subject, date, time, price, tutor, true);
    }

    public Lesson(String subject, String date, String time, double price, Tutor tutor, boolean isAvailable) {
        this.subject = subject;
        this.date = date;
        this.time = time;
        this.price = price;
        this.tutor = tutor;
        this.isAvailable = isAvailable;
    }

    public boolean book() {
        if (!this.isAvailable) {
            return false;
        }
        this.isAvailable = false;
        return true;
    }

    public void release() {
        this.isAvailable = true;
    }

    public boolean isTaughtBy(Tutor tutor) {
        return this.tutor != null && tutor != null && this.tutor.getEmail().equalsIgnoreCase(tutor.getEmail());
    }

    public String getSubject() {
        return subject;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public double getPrice() {
        return price;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public boolean isAvailable() {
        return isAvailable;
    }
}