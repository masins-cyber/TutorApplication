package tutorapplication.cli;

import tutorapplication.bean.LessonBean;
import tutorapplication.controller.BookingController;
import tutorapplication.exception.LessonAlreadyInsertedException;
import tutorapplication.others.Print;
import tutorapplication.patternstate.AbstractState;
import tutorapplication.patternstate.StateMachineImpl;

import java.util.Scanner;

public class InsertLessonCLI extends AbstractState {

    @Override
    public void action(StateMachineImpl context) {
        display();

        Scanner scanner = new Scanner(System.in);
        LessonBean lessonBean = new LessonBean();

        Print.print("Subject: ");
        String subject = scanner.nextLine().trim();
        if (subject.isEmpty()) {
            Print.println("\n[ERROR] Subject is mandatory! Please fill in all fields.");
            askRetryOrBack(scanner, context);
            return;
        }
        lessonBean.setSubject(subject);

        Print.print("Day: ");
        String day = scanner.nextLine().trim().toUpperCase();
        if (day.isEmpty()) {
            Print.println("\n[ERROR] Day is mandatory! Please fill in all fields.");
            askRetryOrBack(scanner, context);
            return;
        }
        lessonBean.setDay(day);

        Print.print("Time (e.g. 10-12 or 10:00-12:00): ");
        String time = scanner.nextLine().trim();
        if (time.isEmpty()) {
            Print.println("\n[ERROR] Time is mandatory! Please fill in all fields.");
            askRetryOrBack(scanner, context);
            return;
        }
        lessonBean.setTimeSlot(time);

        Print.print("Price: ");
        String priceStr = scanner.nextLine().trim();
        if (priceStr.isEmpty()) {
            Print.println("\n[ERROR] Price is mandatory! Please fill in all fields.");
            askRetryOrBack(scanner, context);
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            lessonBean.setMaxPrice(price);
        } catch (NumberFormatException _) {
            Print.println("\n[ERROR] Error in the price format.");
            askRetryOrBack(scanner, context);
            return;
        }

        BookingController bookingController = new BookingController();
        String tutorEmail = context.getSessionUser().getEmail();

        try {
            bookingController.addLesson(lessonBean, tutorEmail);
            Print.println("\n[SUCCESS] Lesson added successfully!");
            goBack(context);
        } catch (LessonAlreadyInsertedException e) {
            Print.println("\n[ERROR] " + e.getMessage());
            askRetryOrBack(scanner, context);
        }
    }

    private void askRetryOrBack(Scanner scanner, StateMachineImpl context) {
        while (true) {
            Print.println("\nWhat would you like to do?");
            Print.println("1. Try inserting a lesson again");
            Print.println("2. Go back to Tutor Homepage");
            Print.print("Select: ");

            String choice = scanner.nextLine().trim();

            if ("1".equals(choice)) {
                return;
            } else if ("2".equals(choice)) {
                goBack(context);
                return;
            } else {
                Print.println("[ERROR] Invalid choice! Please enter 1 or 2.");
            }
        }
    }

    @Override
    public void display() {
        printHeader("Availability page");
    }
}
