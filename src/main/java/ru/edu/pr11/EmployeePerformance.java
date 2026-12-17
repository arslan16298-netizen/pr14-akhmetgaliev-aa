package ru.edu.pr11;

/** Неизменяемые показатели сотрудника (record). */
public record EmployeePerformance(double salary, double kpiPercent,
                                  int rating, int years) {}
