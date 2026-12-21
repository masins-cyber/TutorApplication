package tutorapplication.cli;

import tutorapplication.bean.UserBean;
import tutorapplication.controller.RegistrationController;
import tutorapplication.exception.EmailAlreadyInUseException;
import tutorapplication.exception.InvalidEmailException;
import tutorapplication.others.Print;
import tutorapplication.patternstate.AbstractState;
import tutorapplication.patternstate.StateMachineImpl;

import java.util.Scanner;

public class RegistrationCLI extends AbstractState {

    @Override
    public void action(StateMachineImpl context) {
        display();

        Scanner scanner = new Scanner(System.in);
        UserBean userBean = new UserBean();

        Print.print("Email: ");
        String email = scanner.nextLine().trim();
        Print.print("Password: ");
        String password = scanner.nextLine().trim();
        Print.print("Name: ");
        String name = scanner.nextLine().trim();
        Print.print("Surname: ");
        String surname = scanner.nextLine().trim();
        Print.print("Role (STUDENT/TUTOR): ");
        String role = scanner.nextLine().trim().toUpperCase();

        if (email.isEmpty() || password.isEmpty() || name.isEmpty() || surname.isEmpty() || role.isEmpty()) {
            Print.println("\n[ERROR] All fields are mandatory!");
            askRetryOrBack(scanner, context);
            return;
        }

        if (!"STUDENT".equals(role) && !"TUTOR".equals(role)) {
            Print.println("\n[ERROR] Invalid role! Must be STUDENT or TUTOR.");
            askRetryOrBack(scanner, context);
            return;
        }

        userBean.setEmail(email);
        userBean.setPassword(password);
        userBean.setName(name);
        userBean.setSurname(surname);
        userBean.setRole(role);

        if ("STUDENT".equals(role)) {
            Print.print("Student ID: ");
            String studentId = scanner.nextLine().trim();

            if (studentId.isEmpty()) {
                Print.println("\n[ERROR] Student ID is mandatory for STUDENT role!");
                askRetryOrBack(scanner, context);
                return;
            }
            userBean.setStudentId(studentId);
        }

        RegistrationController registrationController = new RegistrationController();

        try {
            boolean success = registrationController.register(userBean);

            if (success) {
                Print.println("\nRegistration successful!");
                Print.println("Now you can login.");
                goBack(context);
            } else {
                Print.println("\nRegistration failed due to a persistence error.");
                askRetryOrBack(scanner, context);
            }
        } catch (InvalidEmailException | EmailAlreadyInUseException e) {
            Print.println("\n[ERROR] " + e.getMessage());
            askRetryOrBack(scanner, context);
        }
    }

    private void askRetryOrBack(Scanner scanner, StateMachineImpl context) {
        while (true) {
            Print.println("\nWhat would you like to do?");
            Print.println("1. Try registering again");
            Print.println("2. Go back to Main Menu");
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
        printHeader("Registration");
    }
}