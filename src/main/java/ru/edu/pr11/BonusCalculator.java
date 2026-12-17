package ru.edu.pr11;

/**
 * Расчёт премии: B = S * (K + R + Y).
 * Вариант 2: надбавка за стаж 0.02 начисляется при years > 10.
 */
public class BonusCalculator {

    static final double KPI_BOUNDARY = 80;      // R3: 80.00 входит в повышенный диапазон
    static final int SENIORITY_YEARS = 10;      // вариант 2, часть А: было 5, стало 10

    public double calculate(EmployeePerformance p) {
        validate(p);                                            // R2 (дефекты 1, 3, 4 + kpi)

        double rate = p.kpiPercent() >= KPI_BOUNDARY ? 0.15 : 0.05;   // R3 (дефект 2): >= вместо >

        if (p.rating() == 5) rate += 0.05;
        if (p.years() > SENIORITY_YEARS) rate += 0.02;

        return p.salary() * rate;
    }

    private static void validate(EmployeePerformance p) {
        if (p.salary() < 0 || Double.isNaN(p.salary()))
            throw new IllegalArgumentException("R2: salary must be >= 0");
        if (Double.isNaN(p.kpiPercent()) || p.kpiPercent() < 0 || p.kpiPercent() > 100)
            throw new IllegalArgumentException("R2: kpi must be in [0, 100]");
        if (p.rating() < 1 || p.rating() > 5)
            throw new IllegalArgumentException("R2: rating must be in [1, 5]");
        if (p.years() < 0)
            throw new IllegalArgumentException("R2: years must be >= 0");
    }
}
