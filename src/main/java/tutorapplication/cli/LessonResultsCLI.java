package tutorapplication.cli;

import tutorapplication.bean.LessonBean;
import tutorapplication.others.Print;
import tutorapplication.patternstate.AbstractState;
import tutorapplication.patternstate.StateMachineImpl;

import java.util.List;
import java.util.Scanner;

public class LessonResultsCLI extends AbstractState {
    private final List<LessonBean> lessonList;

    public LessonResultsCLI(List<LessonBean> lessons) {
        super();
        this.lessonList = lessons;
    }

    @Override
    public void action(StateMachineImpl context) {
        Scanner scanner = new Scanner(System.in);

        if (lessonList.isEmpty()) {
            handleNoLessonsLeft(context, scanner);
            return;
        }

        display();

        String input = scanner.nextLine().trim();

        switch (input) {
            case "1":
                Print.print("Select the number of the lesson you want to book (1-" + lessonList.size() + "): ");
                try {
                    int choice = Integer.parseInt(scanner.nextLine().trim());
                    if (choice < 1 || choice > lessonList.size()) {
                        Print.println("\n[ERROR] Selection out of range!");
                        return;
                    }
                    LessonBean selectedLesson = lessonList.get(choice - 1);
                    goNext(context, new ConfirmBookingCLI(selectedLesson, lessonList));
                } catch (NumberFormatException _) {
                    Print.println("\n[ERROR] Insert a valid number!");
                }
                break;
            case "2":
                Print.println("Going back to the searching page!");
                goBack(context);
                break;
            case "3":
                Print.println("Going to the student page...");
                goBack(context);
                goBack(context);
                break;
            default:
                Print.println("Invalid option. Please try again.");
                break;
        }
    }

    private void handleNoLessonsLeft(StateMachineImpl context, Scanner scanner) {
        Print.println("\nYou have no more lessons left in the current search results.");
        Print.println("1) Search for a new lesson");
        Print.println("Press ENTER to return to Student Home.");
        Print.print("Select an option: ");

        String choice = scanner.nextLine().trim();
        if ("1".equals(choice)) {
            Print.println("Going back to the searching page!");
            goBack(context);
        } else {
            Print.println("Returning to Student Home...");
            goBack(context);
            goBack(context);
        }
    }

    @Override
    public void display() {
        printHeader("Search Results");
        for (int i = 0; i < lessonList.size(); i++) {
            LessonBean l = lessonList.get(i);
            Print.println("[" + (i + 1) + "] Subject: " + l.getSubject()
                    + " | Day: " + l.getDay()
                    + " | Time: " + l.getTimeSlot()
                    + " | Price: " + l.getMaxPrice() + "€"
                    + " | Tutor: " + l.getTutorEmail());
        }
        Print.println("\nOPTIONS:");
        Print.println("1) Book a lesson.");
        Print.println("2) Search for a new lesson.");
        Print.println("3) Go to the student page.");
        Print.print("Select an option: ");
    }
}