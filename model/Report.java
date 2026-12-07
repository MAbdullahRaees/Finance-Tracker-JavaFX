package model;

/**
 * Model class representing a Report summary entry.
 * Used for dashboard charts and the Reports module.
 */
public class Report {

    private String label;       // e.g. "January", "2024-01-05", "Food"
    private double totalIncome;
    private double totalExpense;
    private double netSavings;

    // ── Constructor ──────────────────────────────────────────────────

    public Report() {}

    public Report(String label, double totalIncome, double totalExpense) {
        this.label        = label;
        this.totalIncome  = totalIncome;
        this.totalExpense = totalExpense;
        this.netSavings   = totalIncome - totalExpense;
    }

    // ── Getters & Setters ────────────────────────────────────────────

    public String getLabel()        { return label; }
    public void   setLabel(String v)       { this.label = v; }

    public double getTotalIncome()  { return totalIncome; }
    public void   setTotalIncome(double v) { this.totalIncome = v; recalc(); }

    public double getTotalExpense() { return totalExpense; }
    public void   setTotalExpense(double v){ this.totalExpense = v; recalc(); }

    public double getNetSavings()   { return netSavings; }

    private void recalc() { this.netSavings = totalIncome - totalExpense; }

    @Override
    public String toString() {
        return "Report{label='" + label + "', income=" + totalIncome
                + ", expense=" + totalExpense + ", savings=" + netSavings + "}";
    }
}
