package ru.edu.pr11;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Самостоятельная проверка без JUnit.
 *   java ru.edu.pr11.SelfCheck               - 18 базовых + проверки варианта 2
 *   java ru.edu.pr11.SelfCheck --csv [файл]  - data-driven режим (по умолчанию data/sample.csv)
 *   java ru.edu.pr11.SelfCheck --interactive - путь к файлу вводится через System.in
 */
public class SelfCheck {

    private static final double EPS = 0.01;
    private static int pass = 0;
    private static int fail = 0;

    // ---------- Вариант 2, часть Б ----------
    /** Начислена ли надбавка за стаж: сравниваем премию при заданном стаже с премией при стаже 0. */
    public static boolean addSeniorBonusTest(int years) {
        BonusCalculator calc = new BonusCalculator();
        double base = calc.calculate(new EmployeePerformance(100000, 80, 4, 0));
        double with = calc.calculate(new EmployeePerformance(100000, 80, 4, years));
        return Math.abs((with - base) - 2000.0) < EPS;   // 100000 * 0.02
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && args[0].equals("--csv")) {
            Path file = Path.of(args.length > 1 ? args[1] : "data/sample.csv");
            System.exit(processFile(file) ? 0 : 1);
        }
        if (args.length > 0 && args[0].equals("--interactive")) {
            System.exit(interactive() ? 0 : 1);
        }
        runUnitChecks();
        System.out.println("-----");
        System.out.println("Итого: PASS " + pass + ", FAIL " + fail);
        System.exit(fail == 0 ? 0 : 1);
    }

    // ---------- Unit-проверки ----------
    private static void runUnitChecks() {
        BonusCalculator calc = new BonusCalculator();

        // 1. record
        EmployeePerformance e = new EmployeePerformance(100000, 80, 4, 2);
        check(1, "EmployeePerformance: accessor-методы", e.salary() == 100000 && e.kpiPercent() == 80
                && e.rating() == 4 && e.years() == 2);
        // 2-7. расчёт
        check(2, "типовой случай 100000/80/4/2 = 15000", near(calc.calculate(e), 15000));
        check(3, "kpi=79.99 -> 5000 (базовый 0.05)",
                near(calc.calculate(new EmployeePerformance(100000, 79.99, 4, 2)), 5000));
        check(4, "kpi=80.00 -> 15000 (R3, граница входит)",
                near(calc.calculate(new EmployeePerformance(100000, 80.00, 4, 2)), 15000));
        check(5, "rating=5 -> 20000 (надбавка 0.05)",
                near(calc.calculate(new EmployeePerformance(100000, 80, 5, 2)), 20000));
        check(6, "years=6 -> 15000 (вариант 2: надбавка только при years > 10)",
                near(calc.calculate(new EmployeePerformance(100000, 80, 4, 6)), 15000));
        check(7, "полный набор kpi=80, rating=5, years=6 -> 20000",
                near(calc.calculate(new EmployeePerformance(100000, 80, 5, 6)), 20000));
        // 8-12. R2
        check(8, "salary=-1 -> IllegalArgumentException",
                throwsIae(new EmployeePerformance(-1, 80, 4, 2)));
        check(9, "kpi=-1 -> IllegalArgumentException",
                throwsIae(new EmployeePerformance(100000, -1, 4, 2)));
        check(10, "rating=0 -> IllegalArgumentException",
                throwsIae(new EmployeePerformance(100000, 80, 0, 2)));
        check(11, "rating=6 -> IllegalArgumentException",
                throwsIae(new EmployeePerformance(100000, 80, 6, 2)));
        check(12, "years=-1 -> IllegalArgumentException",
                throwsIae(new EmployeePerformance(100000, 80, 4, -1)));
        // 13. salary=0
        check(13, "salary=0 -> 0.0 (не ошибка)",
                near(calc.calculate(new EmployeePerformance(0, 80, 4, 2)), 0));
        // 14. R4 независимость: порядок вызовов не влияет, у каждого свой объект
        double r1 = new BonusCalculator().calculate(new EmployeePerformance(100000, 80, 4, 2));
        double r2 = new BonusCalculator().calculate(new EmployeePerformance(100000, 79.99, 4, 2));
        double r3 = new BonusCalculator().calculate(new EmployeePerformance(100000, 80, 4, 2));
        check(14, "R4: повторный расчёт даёт тот же результат независимо от порядка",
                near(r1, r3) && near(r2, 5000));
        // 15. R5: четыре самостоятельных дефекта воспроизводятся отдельными случаями
        boolean d1 = throwsIae(new EmployeePerformance(-1, 80, 4, 2));          // дефект 1: молча 0
        boolean d2 = near(calc.calculate(new EmployeePerformance(100000, 80, 4, 2)), 15000); // дефект 2: >
        boolean d3 = throwsIae(new EmployeePerformance(100000, 80, 6, 2));      // дефект 3: rating
        boolean d4 = throwsIae(new EmployeePerformance(100000, 80, 4, -1));     // дефект 4: years
        check(15, "R5: дефекты 1-4 проверяются каждый отдельным случаем", d1 && d2 && d3 && d4);
        // 16. параметризованная граница KPI
        double[][] table = {{0, 5000}, {79.99, 5000}, {80.00, 15000}, {80.01, 15000}, {100, 15000}};
        boolean ok16 = true;
        for (double[] row : table)
            ok16 &= near(calc.calculate(new EmployeePerformance(100000, row[0], 4, 2)), row[1]);
        check(16, "таблица границ KPI 0/79.99/80/80.01/100", ok16);
        // 17. assertThrows-аналог
        check(17, "kpi=101 -> исключение (верхняя граница диапазона)",
                throwsIae(new EmployeePerformance(100000, 101, 4, 2)));
        // 18. R1 композиция
        check(18, "R1: 0.15 + 0.05 + 0.02 -> 22000 (years=11)",
                near(calc.calculate(new EmployeePerformance(100000, 80, 5, 11)), 22000));

        // ---- Вариант 2, часть А (граница стажа 10/11) ----
        check(19, "А1: years=10 -> 15000 (граница, надбавки нет)",
                near(calc.calculate(new EmployeePerformance(100000, 80, 4, 10)), 15000));
        check(20, "А2: years=11 -> 17000 (надбавка 0.02)",
                near(calc.calculate(new EmployeePerformance(100000, 80, 4, 11)), 17000));
        // ---- Вариант 2, часть Б (addSeniorBonusTest) ----
        check(21, "Б1: addSeniorBonusTest(10) == false", !addSeniorBonusTest(10));
        check(22, "Б2: addSeniorBonusTest(11) == true", addSeniorBonusTest(11));
        check(23, "Б3: addSeniorBonusTest(0) == false", !addSeniorBonusTest(0));
        check(24, "Б4: addSeniorBonusTest(25) == true", addSeniorBonusTest(25));
    }

    // ---------- data-driven режим ----------
    static boolean processFile(Path file) throws IOException {
        if (!Files.isRegularFile(file)) {
            System.out.println("Файл не найден: " + file);
            return false;
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        BonusCalculator calc = new BonusCalculator();
        int ok = 0, bad = 0, format = 0;
        for (int i = 0; i < lines.size(); i++) {
            String raw = lines.get(i);
            int hash = raw.indexOf('#');
            String line = (hash >= 0 ? raw.substring(0, hash) : raw).trim();
            if (line.isEmpty()) continue;
            if (i == 0 && line.startsWith("salary")) continue;      // заголовок
            String[] f = line.split(";", -1);
            String where = "строка " + (i + 1) + ": " + line;
            if (f.length != 4 && f.length != 5) {
                System.out.println("ERR  " + where + " -> неверное число полей (" + f.length + ")");
                format++;
                continue;
            }
            String result;
            try {
                EmployeePerformance p = new EmployeePerformance(Double.parseDouble(f[0].trim()),
                        Double.parseDouble(f[1].trim()), Integer.parseInt(f[2].trim()),
                        Integer.parseInt(f[3].trim()));
                result = String.valueOf(calc.calculate(p));
            } catch (NumberFormatException ex) {
                System.out.println("ERR  " + where + " -> не число: " + ex.getMessage());
                format++;
                continue;
            } catch (IllegalArgumentException ex) {
                result = "FAIL";                                        // R2: отклонено, а не 0
            }
            if (f.length == 4) {
                System.out.println("INFO " + where + " -> " + result);
                continue;
            }
            String expected = f[4].trim();
            boolean same = expected.equals("FAIL") ? result.equals("FAIL")
                    : !result.equals("FAIL") && Math.abs(Double.parseDouble(result) - Double.parseDouble(expected)) < EPS;
            System.out.println((same ? "PASS " : "FAIL ") + where + " -> " + result + " (ожидалось " + expected + ")");
            if (same) ok++; else bad++;
        }
        System.out.println("-----");
        System.out.println("Итого: PASS " + ok + ", FAIL " + bad + ", ошибок формата " + format);
        return bad == 0 && format == 0;
    }

    // ---------- интерактивный режим ----------
    static boolean interactive() throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        System.out.print("Введите путь к CSV-файлу (Enter = data/sample.csv): ");
        System.out.flush();
        String s = in.readLine();
        String path = (s == null || s.isBlank()) ? "data/sample.csv" : s.trim();
        return processFile(Path.of(path));
    }

    // ---------- вспомогательные ----------
    private static boolean near(double a, double b) { return Math.abs(a - b) < EPS; }

    private static boolean throwsIae(EmployeePerformance p) {
        try {
            new BonusCalculator().calculate(p);
            return false;
        } catch (IllegalArgumentException ex) {
            return true;
        }
    }

    private static void check(int n, String name, boolean ok) {
        if (ok) pass++; else fail++;
        System.out.printf("%s #%02d %s%n", ok ? "PASS" : "FAIL", n, name);
    }
}
