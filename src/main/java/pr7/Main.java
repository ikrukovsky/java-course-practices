package pr7;

import java.util.ArrayList;
import java.util.List;

/** Демонстрация работы обобщённых классов и методов. */
public class Main {
  public static void main(String[] args) {
    demonstratePatientQueue();
    demonstrateStringQueue();
    demonstrateGenericMethods();
  }

  private static void demonstratePatientQueue() {
    System.out.println("=== Очередь пациентов ===");
    Queue<Patient> patients = new Queue<>();
    patients.enqueue(new Patient("Анна", 101));
    patients.enqueue(new Patient("Борис", 102));
    patients.enqueue(new Patient("Виктория", 103));

    System.out.println("Очередь: " + patients);
    System.out.println("Следующий пациент: " + patients.peek());
    System.out.println("Принят пациент: " + patients.dequeue());
    System.out.println("Осталось в очереди: " + patients.size());
  }

  private static void demonstrateStringQueue() {
    System.out.println();
    System.out.println("=== Очередь строк ===");
    Queue<String> departments = new Queue<>();
    departments.enqueue("Терапевт");
    departments.enqueue("Кардиолог");

    System.out.println("Очередь кабинетов: " + departments);
    System.out.println("Первый кабинет: " + departments.dequeue());
    System.out.println("Осталось: " + departments);
  }

  private static void demonstrateGenericMethods() {
    System.out.println();
    System.out.println("=== Обобщённые методы ===");

    List<Patient> patientList =
        List.of(new Patient("Анна", 101), new Patient("Борис", 102), new Patient("Виктория", 103));
    Patient searchPatient = new Patient("Борис", 102);
    System.out.println(
        "Индекс пациента Борис: " + GenericUtils.indexOf(patientList, searchPatient));
    System.out.println(
        "Индекс отсутствующего пациента: "
            + GenericUtils.indexOf(patientList, new Patient("Глеб", 104)));

    Pair<Integer, String> appointment = Pair.of(102, "Кардиолог");
    System.out.println("Пара (номер талона, кабинет): " + appointment);

    List<Integer> numbers = List.of(1, 2, 3);
    List<Number> copiedNumbers = new ArrayList<>();
    GenericUtils.copy(numbers, copiedNumbers);
    System.out.println("Копирование с PECS: " + copiedNumbers);
  }
}
