package tutorapplication.cli;

import tutorapplication.bean.BookingBean;
import tutorapplication.bean.LessonBean;
import tutorapplication.controller.BookingController;
import tutorapplication.exception.BeanException;
import tutorapplication.exception.LessonAlreadyBookedException;
import tutorapplication.others.Print;
import tutorapplication.patternstate.AbstractState;
import tutorapplication.patternstate.StateMachineImpl;

import java.util.List;
import java.util.Scanner;

public class ConfirmBookingCLI extends AbstractState {
    private final BookingController controller;
    private final LessonBean lesson;
    private final List<LessonBean> resultsList;

    public ConfirmBookingCLI(LessonBean lesson, List<LessonBean> resultsList) {
        super();
        this.controller = new BookingController();
        this.lesson = lesson;
        this.resultsList = resultsList;
    }

    @Override
    public void action(StateMachineImpl context) {
        if (this.lesson == null) {
            Print.println("[ERROR] The requested lesson does not exist or has been removed.");
            goBack(context);
            return;
        }

        display();

        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine().trim().toLowerCase();

        if (choice.equals("yes") || choice.equals("y")) {
            BookingBean bookingBean = new BookingBean();
            bookingBean.setLesson(this.lesson);
            bookingBean.setStudentEmail(context.getSessionUser().getEmail());

            try {
                bookingBean.validate();
                boolean confirmed = controller.bookLesson(bookingBean);

                if (confirmed) {
                    if (this.resultsList != null) {
                        this.resultsList.remove(this.lesson);
                    }
                    Print.println("\n================================");
                    Print.println("[RECEIPT] BOOKING CONFIRMED!");
                    Print.println("Lesson: " + lesson.getSubject() + " with " + lesson.getTutorEmail());
                    Print.println("Current booking status: 'booked'");
                    Print.println("================================");
                } else {
                    Print.println("\n[CRITICAL ERROR] Error saving the reservation in the database.");
                }
            } catch (BeanException e) {
                Print.println("\n[ERROR] " + e.getMessage());
            } catch (LessonAlreadyBookedException e) {
                if (this.resultsList != null) {
                    this.resultsList.remove(this.lesson);
                }
                Print.println("\n=================================================");
                Print.println("[BOOKING FAILED] " + e.getMessage());
                Print.println("=================================================");
            }
        } else {
            Print.println("\n[ADVICE] Reservation canceled by student.");
        }
        goBack(context);
    }

    @Override
    public void display() {
        printHeader("Confirm Booking");
        Print.println("Here is the summary of the lesson you selected:");
        Print.println("-------------------------------------------------");
        Print.println("Subject   : " + lesson.getSubject());
        Print.println("Tutor     : " + lesson.getTutorEmail());
        Print.println("Day       : " + lesson.getDay() + " | Time: " + lesson.getTimeSlot());
        Print.println("Price     : " + lesson.getMaxPrice() + "€");
        Print.println("-------------------------------------------------");
        Print.print("Do you want to definitively confirm your booking? (yes/no): ");
    }
}