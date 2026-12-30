package tutorapplication.cli;

import tutorapplication.bean.UserBean;
import tutorapplication.controller.RegistrationController;
import tutorapplication.exception.BeanException;
import tutorapplication.exception.EmailAlreadyInUseException;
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
        userBean.setEmail(scanner.nextLine().trim());

        Print.print("Password: ");
        userBean.setPassword(scanner.nextLine().trim());

        Print.print("Name: ");
        userBean.setName(scanner.nextLine().trim());

        Print.print("Surname: ");
        userBean.setSurname(scanner.nextLine().trim());

        Print.print("Role (STUDENT/TUTOR): ");
        String role = scanner.nextLine().trim().toUpperCase();
        userBean.setRole(role);

        if ("STUDENT".equals(role)) {
            Print.print("Student ID: ");
            userBean.setStudentId(scanner.nextLine().trim());
        }

        try {
            userBean.validate();
        } catch (BeanException e) {
            Print.println("\n[ERROR] " + e.getMessage());
            askRetryOrBack(scanner, context);
            return;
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
        } catch (EmailAlreadyInUseException e) {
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