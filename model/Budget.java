package model;

import javafx.beans.property.*;

/**
 * Model class representing a Budget record.
 */
public class Budget {

    private final IntegerProperty budgetId  = new SimpleIntegerProperty();
    private final IntegerProperty userId    = new SimpleIntegerProperty();
    private final StringProperty  category  = new SimpleStringProperty();
    private final DoubleProperty  amount    = new SimpleDoubleProperty();
    private final IntegerProperty month     = new SimpleIntegerProperty();
    private final IntegerProperty year      = new SimpleIntegerProperty();

    // Transient – calculated at runtime (not stored in DB)
    private double spent      = 0.0;
    private double remaining  = 0.0;

    // ── Constructors ─────────────────────────────────────────────────

    public Budget() {}

    public Budget(int userId, String category, double amount, int month, int year) {
        setUserId(userId);
        setCategory(category);
        setAmount(amount);
        setMonth(month);
        setYear(year);
    }

    // ── JavaFX Properties ────────────────────────────────────────────

    public IntegerProperty budgetIdProperty() { return budgetId; }
    public IntegerProperty userIdProperty()   { return userId; }
    public StringProperty  categoryProperty() { return category; }
    public DoubleProperty  amountProperty()   { return amount; }
    public IntegerProperty monthProperty()    { return month; }
    public IntegerProperty yearProperty()     { return year; }

    // ── Getters & Setters ────────────────────────────────────────────

    public int    getBudgetId()  { return budgetId.get(); }
    public void   setBudgetId(int v)  { budgetId.set(v); }

    public int    getUserId()    { return userId.get(); }
    public void   setUserId(int v)    { userId.set(v); }

    public String getCategory()  { return category.get(); }
    public void   setCategory(String v) { category.set(v); }

    public double getAmount()    { return amount.get(); }
    public void   setAmount(double v)   { amount.set(v); }

    public int    getMonth()     { return month.get(); }
    public void   setMonth(int v)     { month.set(v); }

    public int    getYear()      { return year.get(); }
    public void   setYear(int v)      { year.set(v); }

    public double getSpent()     { return spent; }
    public void   setSpent(double v)  { this.spent = v; updateRemaining(); }

    public double getRemaining() { return remaining; }

    /** Recalculates remaining budget. */
    private void updateRemaining() {
        this.remaining = getAmount() - spent;
    }

    /** Returns true if spending has exceeded budget. */
    public boolean isOverBudget() { return spent > getAmount(); }

    @Override
    public String toString() {
        return "Budget{id=" + getBudgetId() + ", category='" + getCategory()
                + "', amount=" + getAmount() + ", " + getMonth() + "/" + getYear() + "}";
    }
}
