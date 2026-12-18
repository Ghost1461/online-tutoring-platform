package model.user;

import model.CartItem;

import java.util.ArrayList;
import java.util.List;

public class Student extends User {

    private String bankInfo;
    private List<CartItem> cart = new ArrayList<>();
    private List<String> purchased = new ArrayList<>();

    public Student(String id,
                   String name,
                   String surname,
                   String phoneNumber,
                   String email,
                   String gender,
                   String passwordHash,
                   String bankInfo,
                   List<CartItem> cart,
                   List<String> purchased) {
        super(id,name, surname, phoneNumber, email, gender, passwordHash);
        this.bankInfo = bankInfo;
        this.cart = cart != null ? cart : new ArrayList<>();
        this.purchased = purchased != null ? purchased : new ArrayList<>();
    }

    public String getBankInfo() {
        return bankInfo;
    }
    public void setBankInfo(String bankInfo) {
        this.bankInfo = bankInfo;
    }

    public List<CartItem> getCart() {
        return new ArrayList<>(cart);
    }
    public void setCart(List<CartItem> cart) {
        this.cart = new ArrayList<>(cart);
    }
    /** Returns false if already purchased or already in cart. */
    public boolean addToCart(String courseId) {
        if (purchased.contains(courseId) ||
                cart.stream().anyMatch(ci -> ci.getCourseId().equals(courseId))) {
            return false;
        }
        cart.add(new CartItem(courseId));
        return true;
    }
    public boolean removeFromCart(String courseId) {
        return cart.removeIf(ci -> ci.getCourseId().equals(courseId));
    }

    public List<String> getPurchased() { return purchased; }
    public void setPurchased(List<String> purchased) { this.purchased = purchased; }
    @Override
    public Role getRole() {
        return Role.STUDENT;
    }
}