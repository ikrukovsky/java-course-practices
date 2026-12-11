package pr7;

/** Модель пациента больницы. */
public class Patient {
  private final String name;
  private final int ticketNumber;

  public Patient(String name, int ticketNumber) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Имя пациента не должно быть пустым.");
    }
    if (ticketNumber <= 0) {
      throw new IllegalArgumentException("Номер талона должен быть положительным.");
    }
    this.name = name;
    this.ticketNumber = ticketNumber;
  }

  public String getName() {
    return name;
  }

  public int getTicketNumber() {
    return ticketNumber;
  }

  @Override
  public String toString() {
    return name + " (талон №" + ticketNumber + ")";
  }

  @Override
  public boolean equals(Object object) {
    if (this == object) {
      return true;
    }
    if (!(object instanceof Patient patient)) {
      return false;
    }
    return ticketNumber == patient.ticketNumber && name.equals(patient.name);
  }

  @Override
  public int hashCode() {
    return 31 * name.hashCode() + ticketNumber;
  }
}
