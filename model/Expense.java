package model;

import javafx.beans.property.*;
import java.time.LocalDate;

/**
 * Model class representing an Expense record.
 */
public class Expense {

    // Valid categories (mirrored from DB ENUM)
    public static final String[] CATEGORIES = {
        "Food", "Transport", "Bills", "Shopping",
        "Education", "Health", "Entertainment", "Other"
    };

    private final IntegerProperty  expenseId   = new SimpleIntegerProperty();
    private final IntegerProperty  userId      = new SimpleIntegerProperty();
    private final DoubleProperty   amount      = new SimpleDoubleProperty();
    private final StringProperty   category    = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> expenseDate = new SimpleObjectProperty<>();
    private final StringProperty   description = new SimpleStringProperty();

    // ── Constructors ─────────────────────────────────────────────────

    public Expense() {}

    public Expense(int userId, double amount, String category,
                   LocalDate expenseDate, String description) {
        setUserId(userId);
        setAmount(amount);
        setCategory(category);
        setExpenseDate(expenseDate);
        setDescription(description);
    }

    // ── JavaFX Properties ────────────────────────────────────────────

    public IntegerProperty  expenseIdProperty()  { return expenseId; }
    public IntegerProperty  userIdProperty()     { return userId; }
    public DoubleProperty   amountProperty()     { return amount; }
    public StringProperty   categoryProperty()   { return category; }
    public ObjectProperty<LocalDate> expenseDateProperty() { return expenseDate; }
    public StringProperty   descriptionProperty(){ return description; }

    // ── Getters & Setters ────────────────────────────────────────────

    public int    getExpenseId()  { return expenseId.get(); }
    public void   setExpenseId(int v)   { expenseId.set(v); }

    public int    getUserId()     { return userId.get(); }
    public void   setUserId(int v)      { userId.set(v); }

    public double getAmount()     { return amount.get(); }
    public void   setAmount(double v)   { amount.set(v); }

    public String getCategory()   { return category.get(); }
    public void   setCategory(String v) { category.set(v); }

    public LocalDate getExpenseDate()   { return expenseDate.get(); }
    public void      setExpenseDate(LocalDate v) { expenseDate.set(v); }

    public String getDescription() { return description.get(); }
    public void   setDescription(String v) { description.set(v); }

    @Override
    public String toString() {
        return "Expense{id=" + getExpenseId() + ", amount=" + getAmount()
                + ", category='" + getCategory() + "'}";
    }
}
