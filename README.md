# ПР14. Автоматические тесты, Maven и проверка граничных условий

Студент: Ахметгалиев Арслан Альбертович, группа ЭФБО-17-25. Вариант 2.

Сервис `BonusCalculator` рассчитывает премию сотрудника: `B = S · (K + R + Y)`.
Исходные дефекты (молчаливый `return 0`, потеря границы KPI 80.00, нет проверки рейтинга и стажа)
воспроизведены тестами и исправлены. Вариант 2: надбавка за стаж 0.02 при `years > 10`,
метод-проверка `addSeniorBonusTest(int years)`.

## Запуск тестов (Maven)

```bash
mvn test
```

Нужны JDK 17+ и Maven. Результаты: `target/surefire-reports`. В `BonusCalculatorTest` – 27 запусков
(22 тестовых метода, три из них параметризованные).

## Быстрая проверка без Maven (SelfCheck, 24 проверки)

```bash
./run_selfcheck.sh                 # Linux / macOS
run_selfcheck.bat                  # Windows
./run_selfcheck.sh --csv           # data-driven режим, файл data/sample.csv
./run_selfcheck.sh --interactive   # путь к CSV вводится через System.in
```

## Структура

```
pom.xml
src/main/java/ru/edu/pr11/   EmployeePerformance, BonusCalculator, SelfCheck
src/test/java/ru/edu/pr11/   BonusCalculatorTest
data/sample.csv              salary;kpi;rating;years;expected
diagrams/                    activity.dot/.png, class.dot/.png
DECISIONS.md                 описание варианта и ответы на вопросы
REPORT.docx                  отчёт
```

Отчёт: см. `REPORT.docx` в корне репозитория.

Репозиторий: https://github.com/arslan16298-netizen/pr14-akhmetgaliev-aa
