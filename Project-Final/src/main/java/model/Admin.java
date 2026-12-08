package model;

/** Admin is a specialised user role. */
public class Admin extends User {
    public Admin(int userId, String name, String email) {
        super(userId, name, email, "ADMIN");
    }
    public Admin() { super(); }
}
