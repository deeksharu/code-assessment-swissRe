import java.io.*;
import java.util.*;

class Employee {

    int id;
    String firstName;
    String lastName;
    double salary;
    Integer managerId;

    public Employee(int id,String firstName,String lastName,double salary,Integer managerId){
        this.id=id;
        this.firstName=firstName;
        this.lastName=lastName;
        this.salary=salary;
        this.managerId=managerId;
    }
}

public class Main {

    public static void main(String[] args) throws Exception {

        Map<Integer,Employee> employees = new HashMap<>();
        Map<Integer,List<Employee>> managerMap = new HashMap<>();

        BufferedReader br = new BufferedReader(new FileReader("employees.csv"));
        String line = br.readLine(); // skip header

        while((line = br.readLine()) != null){

            String[] data = line.split(",");

            int id = Integer.parseInt(data[0]);
            String first = data[1];
            String last = data[2];
            double salary = Double.parseDouble(data[3]);
            Integer managerId = data.length>4 && !data[4].isEmpty() ? Integer.parseInt(data[4]) : null;

            Employee e = new Employee(id,first,last,salary,managerId);
            employees.put(id,e);

            if(managerId != null){
                managerMap.computeIfAbsent(managerId,k->new ArrayList<>()).add(e);
            }
        }

        br.close();

        boolean managerMoreFound = false;
boolean managerLessFound = false;

// Check manager salary
for(Integer managerId : managerMap.keySet()){

    Employee manager = employees.get(managerId);
    List<Employee> subs = managerMap.get(managerId);

    double avg = subs.stream()
            .mapToDouble(s->s.salary)
            .average()
            .orElse(0);

    double min = avg * 1.2;
    double max = avg * 1.5;

    if(manager.salary < min){
        System.out.println(manager.firstName + 
        " earns LESS by " + (min - manager.salary));
        managerLessFound = true;
    }

    if(manager.salary > max){
        System.out.println(manager.firstName + 
        " earns MORE by " + (manager.salary - max));
        managerMoreFound = true;
    }
}

// Print only once
if(!managerLessFound){
    System.out.println("No managers earn less than they should.");
}

if(!managerMoreFound){
    System.out.println("No managers earn more than they should.");
}
        // Check reporting line length
        boolean longReportingFound = false;

        for(Employee e : employees.values()){

            int level=0;
            Integer managerId = e.managerId;

            while(managerId != null){
                level++;
                managerId = employees.get(managerId).managerId;
            }

            if(level > 4){
                System.out.println(e.firstName+" reporting line too long by "+(level-4));
                        longReportingFound = true;

            }
        }
        if(!longReportingFound){
    System.out.println("No employees have a reporting line that is too long.");
}

    }
}