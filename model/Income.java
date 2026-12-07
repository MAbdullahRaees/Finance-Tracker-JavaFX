package model;

import javafx.beans.property.*;
import java.time.LocalDate;

/**
 * Model class representing an Income record.
 */
public class Income {

    private final IntegerProperty  incomeId    = new SimpleIntegerProperty();
    private final IntegerProperty  userId      = new SimpleIntegerProperty();
    private final DoubleProperty   amount      = new SimpleDoubleProperty();
    private final StringProperty   source      = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> incomeDate = new SimpleObjectProperty<>();
    private final StringProperty   description = new SimpleStringProperty();

    // ── Constructors ─────────────────────────────────────────────────

    public Income() {}

    public Income(int userId, double amount, String source,
                  LocalDate incomeDate, String description) {
        setUserId(userId);
        setAmount(amount);
        setSource(source);
        setIncomeDate(incomeDate);
        setDescription(description);
    }

    // ── JavaFX Properties ────────────────────────────────────────────

    public IntegerProperty  incomeIdProperty()   { return incomeId; }
    public IntegerProperty  userIdProperty()     { return userId; }
    public DoubleProperty   amountProperty()     { return amount; }
    public StringProperty   sourceProperty()     { return source; }
    public ObjectProperty<LocalDate> incomeDateProperty() { return incomeDate; }
    public StringProperty   descriptionProperty(){ return description; }

    // ── Getters & Setters ────────────────────────────────────────────

    public int    getIncomeId()   { return incomeId.get(); }
    public void   setIncomeId(int v)    { incomeId.set(v); }

    public int    getUserId()     { return userId.get(); }
    public void   setUserId(int v)      { userId.set(v); }

    public double getAmount()     { return amount.get(); }
    public void   setAmount(double v)   { amount.set(v); }

    public String getSource()     { return source.get(); }
    public void   setSource(String v)   { source.set(v); }

    public LocalDate getIncomeDate()    { return incomeDate.get(); }
    public void      setIncomeDate(LocalDate v) { incomeDate.set(v); }

    public String getDescription() { return description.get(); }
    public void   setDescription(String v) { description.set(v); }

    @Override
    public String toString() {
        return "Income{id=" + getIncomeId() + ", amount=" + getAmount()
                + ", source='" + getSource() + "'}";
    }
}
