package model.user;

public class Manager extends User {
    public Manager(String id,
                   String name,
                   String surname,
                   String phoneNumber,
                   String email,
                   String gender,
                   String passwordHash) {
        super(id,name, surname, phoneNumber, email, gender, passwordHash);
    }

    @Override
    public Role getRole() {
        return Role.MANAGER;
    }
}