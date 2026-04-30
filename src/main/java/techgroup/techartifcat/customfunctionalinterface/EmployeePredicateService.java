package techgroup.techartifcat.customfunctionalinterface;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@Service
public class EmployeePredicateService {

    public void filterEmployeesByName() {

        List<Employee> employees = new ArrayList<>();

        employees.add(new Employee(101, "Rahul Biswas", 50000));
        employees.add(new Employee(102, "Amit Sharma", 45000));
        employees.add(new Employee(103, "Sourav Biswas", 60000));
        employees.add(new Employee(104, "Priya Das", 55000));
        employees.add(new Employee(105, "Anup Biswas", 70000));

        EmployeeFilter employeeFilter = (employeeList, predicate) -> {
            List<Employee> filteredEmployees = new ArrayList<>();

            for (Employee employee : employeeList) {
                if (predicate.test(employee)) {
                    filteredEmployees.add(employee);
                }
            }

            return filteredEmployees;
        };

        Predicate<Employee> nameContainsBiswas = employee -> employee.getName().contains("Biswas");

        List<Employee> result = employeeFilter.filterEmployees(employees, nameContainsBiswas);

        System.out.println("Employees whose name contains Biswas:");

        for (Employee employee : result) {
            System.out.println(employee);
        }
    }
}
