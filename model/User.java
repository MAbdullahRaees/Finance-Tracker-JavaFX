package model;

import javafx.beans.property.*;

/**
 * Model class representing a User in the Finance Tracker system.
 * Uses JavaFX properties for potential binding.
 */
public class User {

    private final IntegerProperty userId      = new SimpleIntegerProperty();
    private final StringProperty  fullName    = new SimpleStringProperty();
    private final StringProperty  email       = new SimpleStringProperty();
    private final StringProperty  username    = new SimpleStringProperty();
    private final StringProperty  password    = new SimpleStringProperty();
    private final StringProperty  phone       = new SimpleStringProperty();
    private final StringProperty  currency    = new SimpleStringProperty("PKR");
    private byte[]                profilePic;

    // ── Constructors ─────────────────────────────────────────────────

    public User() {}

    public User(String fullName, String email, String username,
                String password, String phone, String currency) {
        setFullName(fullName);
        setEmail(email);
        setUsername(username);
        setPassword(password);
        setPhone(phone);
        setCurrency(currency);
    }

    // ── JavaFX Properties ────────────────────────────────────────────

    public IntegerProperty userIdProperty()   { return userId; }
    public StringProperty  fullNameProperty() { return fullName; }
    public StringProperty  emailProperty()    { return email; }
    public StringProperty  usernameProperty() { return username; }
    public StringProperty  passwordProperty() { return password; }
    public StringProperty  phoneProperty()    { return phone; }
    public StringProperty  currencyProperty() { return currency; }

    // ── Getters & Setters ────────────────────────────────────────────

    public int    getUserId()   { return userId.get(); }
    public void   setUserId(int v)   { userId.set(v); }

    public String getFullName() { return fullName.get(); }
    public void   setFullName(String v) { fullName.set(v); }

    public String getEmail()    { return email.get(); }
    public void   setEmail(String v)    { email.set(v); }

    public String getUsername() { return username.get(); }
    public void   setUsername(String v) { username.set(v); }

    public String getPassword() { return password.get(); }
    public void   setPassword(String v) { password.set(v); }

    public String getPhone()    { return phone.get(); }
    public void   setPhone(String v)    { phone.set(v); }

    public String getCurrency() { return currency.get(); }
    public void   setCurrency(String v) { currency.set(v); }

    public byte[] getProfilePic()      { return profilePic; }
    public void   setProfilePic(byte[] v) { this.profilePic = v; }

    @Override
    public String toString() {
        return "User{id=" + getUserId() + ", username='" + getUsername() + "'}";
    }
}
