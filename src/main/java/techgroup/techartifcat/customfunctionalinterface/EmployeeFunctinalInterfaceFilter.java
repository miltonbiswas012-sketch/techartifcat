package techgroup.techartifcat.customfunctionalinterface;

import java.util.List;
import java.util.function.Predicate;

@FunctionalInterface
interface EmployeeFilter {
    List<Employee> filterEmployees(List<Employee> employees, Predicate<Employee> predicate);
}
