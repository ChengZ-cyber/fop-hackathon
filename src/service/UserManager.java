package service;

import exception.AuthException;
import exception.InvalidInputException;
import model.Admin;
import model.Cat;
import model.Student;
import model.User;

/**
 * STUB - all accounts: register, login, find, and load/save users.txt + companions.txt.
 * Owner: Yunxian
 */
public class UserManager {

    // TODO(Yunxian): User[] users + int userCount (see FRAMEWORK.md section 12 for the capacity)

    public UserManager() {
        // TODO(Yunxian)
    }

    public Student register(String username, String password) throws AuthException, InvalidInputException {
        // TODO(Yunxian): username 3-15 letters/digits, not taken; password >= 4
        return new Student(username, password);
    }

    public User login(String username, String password) throws AuthException {
        // TODO(Yunxian): check username + password; wrong -> AuthException
        // Fake: "admin" is an Admin, anyone else is a Student with a Lv3 cat
        if (username.equals("admin")) {
            return new Admin(username, password);
        }
        Student fake = new Student(username, password);
        fake.setCompanion(new Cat("Mochi", 250));
        return fake;
    }

    /** Returns null if not found */
    public Student findStudent(String username) {
        // TODO(Yunxian): linear search in users
        return null;
    }

    /** New array with exactly the number of students */
    public Student[] getAllStudents() {
        // TODO(Yunxian)
        Student fake = new Student("demo", "demo123");
        fake.setCompanion(new Cat("Mochi", 390));
        return new Student[] { fake };
    }

    public void createCompanion(Student s, String species, String name) throws InvalidInputException {
        // TODO(Yunxian): already has a companion -> InvalidInputException;
        //                check species (CAT / DRAGON) and name (1-12 chars), then create Cat or Dragon
        s.setCompanion(new Cat(name, 0));
    }

    /** users.txt + companions.txt */
    public void loadAll() {
        // TODO(Yunxian)
    }

    public void saveAll() {
        // TODO(Yunxian)
    }
}
