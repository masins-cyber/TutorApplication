package tutorapplication.bean;

import tutorapplication.exception.BeanException;

public class UserBean {
    private String name;
    private String surname;
    private String email;
    private String password;
    private String role;
    private String studentId;

    public UserBean() {
        // Default constructor for framework initialization
    }

    public void validate() throws BeanException {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty() || name == null || name.trim().isEmpty() || surname == null || surname.trim().isEmpty() || role == null || role.trim().isEmpty()) {
            throw new BeanException("All fields are mandatory!");
        }
        if (!email.contains("@")) {
            throw new BeanException("Invalid email format! Must contain '@' ! ");
        }
        if (!email.contains(".")) {
            throw new BeanException("Invalid email format! Must contain a domain like '.com' or '.it' !");
        }
        String normalizedRole = role.trim().toUpperCase();
        if (!"STUDENT".equals(normalizedRole) && !"TUTOR".equals(normalizedRole)) {
            throw new BeanException("Invalid role! Must be STUDENT or TUTOR.");
        }
        if ("STUDENT".equals(normalizedRole) && (studentId == null || studentId.trim().isEmpty())) {
            throw new BeanException("Student ID is mandatory for STUDENT role!");
        }
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
}

