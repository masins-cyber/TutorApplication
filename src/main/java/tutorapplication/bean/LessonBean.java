package tutorapplication.bean;

import tutorapplication.exception.BeanException;

public class LessonBean {
    private String subject;
    private String day;
    private String timeSlot;
    private Double maxPrice;
    private String tutorEmail;
    private boolean isAvailable;

    public LessonBean() {
        // Default constructor for framework initialization
    }

    public void validate() throws BeanException {
        if (subject == null || subject.trim().isEmpty()) {
            throw new BeanException("Subject is mandatory! Please fill in all fields.");
        }
        if (day == null || day.trim().isEmpty()) {
            throw new BeanException("Day is mandatory! Please fill in all fields.");
        }
        if (timeSlot == null || timeSlot.trim().isEmpty()) {
            throw new BeanException("Time is mandatory! Please fill in all fields.");
        }
        if (maxPrice == null) {
            throw new BeanException("Price is mandatory! Please fill in all fields.");
        }
        if (maxPrice < 0) {
            throw new BeanException("Price cannot be negative.");
        }
    }

    public void validateForSearch() throws BeanException {
        if (subject == null || subject.trim().isEmpty()) {
            throw new BeanException("Subject is mandatory to search lessons.");
        }
        if (maxPrice != null && maxPrice < 0) {
            throw new BeanException("Price cannot be negative.");
        }
    }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }
    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }
    public Double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(Double maxPrice) { this.maxPrice = maxPrice; }
    public String getTutorEmail() { return tutorEmail; }
    public void setTutorEmail(String tutorEmail) { this.tutorEmail = tutorEmail; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
}