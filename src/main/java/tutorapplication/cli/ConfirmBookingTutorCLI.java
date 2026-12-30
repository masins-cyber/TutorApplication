package tutorapplication.cli;

import tutorapplication.bean.BookingBean;
import tutorapplication.controller.BookingController;
import tutorapplication.others.Print;
import tutorapplication.patternstate.AbstractState;
import tutorapplication.patternstate.StateMachineImpl;

import java.util.List;
import java.util.Scanner;

public class ConfirmBookingTutorCLI extends AbstractState {
    private final BookingController bookingController;

    public ConfirmBookingTutorCLI() {
        super();
        this.bookingController = new BookingController();
    }

    @Override
    public void action(StateMachineImpl context) {
        String tutorEmail = context.getSessionUser().getEmail();
        List<BookingBean> pendingBookings = bookingController.getPendingBookings(tutorEmail);

        if (pendingBookings.isEmpty()) {
            handleNoBookings(context);
            return;
        }

        Print.println("\nHere are the booking requests for your lessons:");
        printPendingBookingsSummary(pendingBookings);

        Scanner scanner = new Scanner(System.in);
        Print.print("Enter the number of the booking you want to process (1-" + pendingBookings.size() + ", or '0' to go back): ");
        String input = scanner.nextLine().trim();

        if ("0".equals(input)) {
            goBack(context);
            return;
        }

        processTutorInput(input, pendingBookings, scanner);
    }

    private void handleNoBookings(StateMachineImpl context) {
        Print.println("\nYou have no reservations waiting for approval.");
        Print.println("Press ENTER to return to Home.");
        new Scanner(System.in).nextLine();
        goBack(context);
    }

    private void printPendingBookingsSummary(List<BookingBean> pendingBookings) {
        for (int i = 0; i < pendingBookings.size(); i++) {
            BookingBean b = pendingBookings.get(i);
            Print.println("-------------------------------------------------");
            Print.println("[" + (i + 1) + "] Student Email: " + b.getStudentEmail());
            Print.println("    Subject: " + b.getLesson().getSubject()
                    + " | Day: " + b.getLesson().getDay()
                    + " | Time: " + b.getLesson().getTimeSlot());
            Print.println("-------------------------------------------------");
        }
    }

    private void processTutorInput(String input, List<BookingBean> pendingBookings, Scanner scanner) {
        int choice;
        try {
            choice = Integer.parseInt(input);
        } catch (NumberFormatException _) {
            Print.println("[ERROR] Invalid number format.");
            return;
        }

        if (choice < 1 || choice > pendingBookings.size()) {
            Print.println("[ERROR] Selection out of range.");
            return;
        }

        BookingBean selectedBooking = pendingBookings.get(choice - 1);

        Print.print("Type 'accept' to approve or 'reject' to deny this booking: ");
        String decision = scanner.nextLine().trim().toLowerCase();

        executeDecision(selectedBooking, decision);
    }

    private void executeDecision(BookingBean selectedBooking, String decision) {
        if (!"accept".equals(decision) && !"reject".equals(decision)) {
            Print.println("[NOTICE] Operation cancelled. Invalid choice.");
            return;
        }

        boolean success = bookingController.processTutorDecision(selectedBooking, decision);

        if (success) {
            Print.println("\n=================================================");
            String finalState = "accept".equals(decision) ? "accepted" : "rejected";
            Print.println("[SUCCESS] Decision recorded! Status changed to: '" + finalState + "'");
            if ("reject".equals(decision)) {
                Print.println("[INFO] The lesson is available again for other students.");
            }
            Print.println("=================================================");
        } else {
            Print.println("\n[ERROR] Error updating database.");
        }
    }

    @Override
    public void display() {
        printHeader("Approvals");
    }
}