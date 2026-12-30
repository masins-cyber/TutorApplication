package tutorapplication.cli;

import tutorapplication.bean.LoginBean;
import tutorapplication.bean.UserBean;
import tutorapplication.controller.LoginController;
import tutorapplication.exception.BeanException;
import tutorapplication.exception.WrongCredentialsException;
import tutorapplication.others.Print;
import tutorapplication.patternstate.AbstractState;
import tutorapplication.patternstate.StateMachineImpl;

import java.util.Scanner;

public class LoginCLI extends AbstractState {

    @Override
    public void action(StateMachineImpl context) {
        display();

        Scanner scanner = new Scanner(System.in);
        LoginBean loginBean = new LoginBean();

        Print.print("Email: ");
        loginBean.setEmail(scanner.nextLine().trim());

        Print.print("Password: ");
        loginBean.setPassword(scanner.nextLine().trim());

        Print.print("Are you a Tutor? (yes/no): ");
        String choice = scanner.nextLine().trim().toLowerCase();

        if (!"yes".equals(choice) && !"no".equals(choice)) {
            Print.println("\n[ERROR] Invalid choice for Tutor! Please enter 'yes' or 'no'. Returning to main menu.");
            goBack(context);
            return;
        }
        loginBean.setTutor("yes".equals(choice));

        try {
            loginBean.validate();
        } catch (BeanException e) {
            Print.println("\n[ERROR] " + e.getMessage() + " Returning to main menu.");
            goBack(context);
            return;
        }

        LoginController loginController = new LoginController();
        try {
            UserBean loggedUser = loginController.login(loginBean);
            Print.println("\nLogin Successful! Welcome back.");

            context.setSessionUser(loggedUser);

            if (loggedUser.getRole().equalsIgnoreCase("TUTOR")) {
                goNext(context, new TutorHomeCLI());
            } else {
                goNext(context, new StudentHomeCLI());
            }
        } catch (WrongCredentialsException e) {
            Print.println("\n" + e.getMessage());
            goBack(context);
        }
    }

    @Override
    public void display() {
        printHeader("Login Screen");
    }
}