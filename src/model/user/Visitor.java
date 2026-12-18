package model.user;

public class Visitor extends User {
    /**
     * Visitor constructor uses no-arg super; personal info collected on sign-up
     */
    public Visitor() {
        super();
    }

    @Override
    public Role getRole() {
        return Role.VISITOR;
    }
}