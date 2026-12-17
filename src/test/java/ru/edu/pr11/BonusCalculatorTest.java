package ru.edu.pr11;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты как исполняемая спецификация правил R1-R5 (вариант 2: надбавка за стаж при years > 10).
 * R4: каждый тест сам создаёт BonusCalculator и EmployeePerformance, общего состояния нет.
 */
class BonusCalculatorTest {

    private static final double EPS = 0.01;

    // ---------- R1: состав премии ----------
    @Test
    void basicBonusCalculation() {                                   // умение 1
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 80, 4, 2);

        double actual = calc.calculate(p);

        assertEquals(15000, actual, EPS);
    }

    @Test
    void rateCompositionTest() {                                     // R1, умение 2 (вариант 2: years=11)
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 80, 5, 11);

        assertEquals(22000, calc.calculate(p), EPS);                 // 0.15 + 0.05 + 0.02
    }

    @Test
    void ratingFiveAddsBonus() {                                     // умения 3 и 14: три связанных утверждения
        BonusCalculator calc = new BonusCalculator();
        double four = calc.calculate(new EmployeePerformance(100000, 80, 4, 2));
        double five = calc.calculate(new EmployeePerformance(100000, 80, 5, 2));

        assertEquals(15000, four, EPS);
        assertEquals(20000, five, EPS);
        assertEquals(5000, five - four, EPS);
    }

    @Test
    void seniorityBonusOnlyAfterTenYears() {                         // умение 4 в версии варианта 2
        BonusCalculator calc = new BonusCalculator();
        double ten = calc.calculate(new EmployeePerformance(100000, 80, 4, 10));
        double eleven = calc.calculate(new EmployeePerformance(100000, 80, 4, 11));

        assertEquals(15000, ten, EPS);
        assertEquals(17000, eleven, EPS);
        assertEquals(2000, eleven - ten, EPS);
    }

    // ---------- R3: граница KPI ----------
    @Test
    void boundaryAtEightyPercent() {
        BonusCalculator calc = new BonusCalculator();

        assertEquals(5000, calc.calculate(new EmployeePerformance(100000, 79.99, 4, 2)), EPS);
        assertEquals(15000, calc.calculate(new EmployeePerformance(100000, 80.00, 4, 2)), EPS);
    }

    @ParameterizedTest
    @CsvSource({
            "100000, 79.99, 4, 2, 5000",
            "100000, 80.00, 4, 2, 15000",
            "100000, 80.01, 4, 2, 15000",
            "100000, 100.00, 4, 2, 15000"
    })
    void kpiBoundaryParameterized(double salary, double kpi, int rating, int years, double expected) {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(salary, kpi, rating, years);

        assertEquals(expected, calc.calculate(p), EPS);
    }

    // ---------- R2: некорректные данные (по одному дефекту - один тест, R5) ----------
    @Test
    void negativeSalaryMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(-1, 80, 4, 2);

        assertThrows(IllegalArgumentException.class, () -> calc.calculate(p));
    }

    @Test
    void negativeKpiMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, -1, 4, 2);

        assertThrows(IllegalArgumentException.class, () -> calc.calculate(p));
    }

    @Test
    void kpiAboveHundredMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 100.01, 4, 2);

        assertThrows(IllegalArgumentException.class, () -> calc.calculate(p));
    }

    @ParameterizedTest
    @CsvSource({"-1", "101"})
    void invalidKpiParameterized(double kpi) {                       // умение 7
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, kpi, 4, 2);

        assertThrows(IllegalArgumentException.class, () -> calc.calculate(p));
    }

    @ParameterizedTest
    @CsvSource({"0", "6"})
    void invalidRatingParameterized(int rating) {                    // умение 8
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 80, rating, 2);

        assertThrows(IllegalArgumentException.class, () -> calc.calculate(p));
    }

    @Test
    void negativeYearsMustBeRejected() {                             // умение 9 (часть 1)
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 80, 4, -1);

        assertThrows(IllegalArgumentException.class, () -> calc.calculate(p));
    }

    @Test
    void zeroYearsIsAllowed() {                                      // умение 9 (часть 2)
        BonusCalculator calc = new BonusCalculator();

        assertEquals(15000, calc.calculate(new EmployeePerformance(100000, 80, 4, 0)), EPS);
    }

    @Test
    void thrownExceptionIsReturned() {                               // умение 11
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, -1, 4, 2);

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> calc.calculate(p));

        assertNotNull(ex);
    }

    // ---------- допустимые граничные значения (умение 10) ----------
    @Test
    void zeroSalaryGivesZeroBonus() {
        BonusCalculator calc = new BonusCalculator();

        assertEquals(0, calc.calculate(new EmployeePerformance(0, 80, 4, 2)), EPS);
    }

    @Test
    void kpiZeroAndHundredAreAllowed() {
        BonusCalculator calc = new BonusCalculator();

        assertEquals(5000, calc.calculate(new EmployeePerformance(100000, 0, 4, 2)), EPS);
        assertEquals(15000, calc.calculate(new EmployeePerformance(100000, 100, 4, 2)), EPS);
    }

    @Test
    void ratingOneAndFiveAreAllowed() {
        BonusCalculator calc = new BonusCalculator();

        assertEquals(15000, calc.calculate(new EmployeePerformance(100000, 80, 1, 2)), EPS);
        assertEquals(20000, calc.calculate(new EmployeePerformance(100000, 80, 5, 2)), EPS);
    }

    // ---------- вариант 2: часть А и часть Б ----------
    @Test
    void seniorityBoundaryTenYearsNoBonus() {                        // часть А
        BonusCalculator calc = new BonusCalculator();

        assertEquals(15000, calc.calculate(new EmployeePerformance(100000, 80, 4, 10)), EPS);
    }

    @Test
    void seniorityBoundaryElevenYearsBonus() {                       // часть А
        BonusCalculator calc = new BonusCalculator();

        assertEquals(17000, calc.calculate(new EmployeePerformance(100000, 80, 4, 11)), EPS);
    }

    @Test
    void addSeniorBonusTestFalseUpToTen() {                          // часть Б
        assertFalse(SelfCheck.addSeniorBonusTest(0));
        assertFalse(SelfCheck.addSeniorBonusTest(10));
    }

    @Test
    void addSeniorBonusTestTrueAfterTen() {                          // часть Б
        assertTrue(SelfCheck.addSeniorBonusTest(11));
        assertTrue(SelfCheck.addSeniorBonusTest(30));
    }

    // ---------- R4: независимость ----------
    @Test
    void testOrderIndependenceTest() {
        BonusCalculator first = new BonusCalculator();
        BonusCalculator second = new BonusCalculator();

        double a = first.calculate(new EmployeePerformance(100000, 80, 4, 2));
        double b = second.calculate(new EmployeePerformance(100000, 80, 4, 2));

        assertEquals(a, b, EPS);
        assertEquals(15000, a, EPS);
    }
}
