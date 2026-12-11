package pr8;

/** Запись о ремонте оборудования. */
public class Repair {
    private final int id;
    private final String model;
    private final double cost;
    private final boolean done;

    public Repair(int id, String model, double cost, boolean done) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID должен быть положительным");
        }
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Модель не должна быть пустой");
        }
        if (!Double.isFinite(cost) || cost < 0) {
            throw new IllegalArgumentException("Стоимость должна быть неотрицательной");
        }
        this.id = id;
        this.model = model;
        this.cost = cost;
        this.done = done;
    }

    public int getId() {
        return id;
    }

    public String getModel() {
        return model;
    }

    public double getCost() {
        return cost;
    }

    public boolean isDone() {
        return done;
    }

    @Override
    public String toString() {
        return "Repair{id=" + id + ", model='" + model + "', cost=" + cost
                + ", done=" + done + '}';
    }
}
