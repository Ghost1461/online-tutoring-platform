package model.user;

import java.util.UUID;

public abstract class User  {

    private String id;
    private String name;
    private String surname;
    private String phoneNumber;
    private String email;
    private String gender;
    private String passwordHash;

    /**
     * Protected no-arg constructor for Visitor (no personal info required)
     */
    protected User() {
      //  this.id = UUID.randomUUID().toString();
        this.name = "";
        this.surname = "";
        this.phoneNumber = "";
        this.email = "";
        this.gender = "";
        this.passwordHash = "";
    }

    /**
     * Constructor for fully-specified users.
     */
    public User(String id
            ,String name,
                String surname,
                String phoneNumber,
                String email,
                String gender,
                String passwordHash) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.gender = gender;
        this.passwordHash = passwordHash;
    }

    public String getId() {
        return id;
    }

    /**
     * Sets the ID (used when loading from persistence).
     */
    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }
    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getGender() {
        return gender;
    }
    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public abstract Role getRole();

    public enum Role {
        VISITOR,
        STUDENT,
        TEACHER,
        MANAGER
    }

    @Override
    public String toString() {
        return String.format("%s[id=%s,name=%s,surname=%s,email=%s,gender=%s]",
                getRole(), id, name, surname, email, gender);
    }
}