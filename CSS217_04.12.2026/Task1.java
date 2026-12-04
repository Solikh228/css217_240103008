interface Beverage {
    String getDescription();
    double getCost();
}

class HouseBlend implements Beverage {
    public String getDescription() { return "House Blend Coffee"; }
    public double getCost() { return 2.50; }
}

class DarkRoast implements Beverage {
    public String getDescription() { return "Dark Roast Coffee"; }
    public double getCost() { return 2.80; }
}

abstract class CondimentDecorator implements Beverage {
    protected Beverage beverage;

    public CondimentDecorator(Beverage beverage) {
        this.beverage = beverage;
    }
}

class SteamedMilk extends CondimentDecorator {
    public SteamedMilk(Beverage beverage) { super(beverage); }
    public String getDescription() { return beverage.getDescription() + ", Steamed Milk"; }
    public double getCost() { return beverage.getCost() + 0.50; }
}

class CaramelDrizzle extends CondimentDecorator {
    public CaramelDrizzle(Beverage beverage) { super(beverage); }
    public String getDescription() { return beverage.getDescription() + ", Caramel Drizzle"; }
    public double getCost() { return beverage.getCost() + 0.75; }
}

class WhippedCream extends CondimentDecorator {
    public WhippedCream(Beverage beverage) { super(beverage); }
    public String getDescription() { return beverage.getDescription() + ", Whipped Cream"; }
    public double getCost() { return beverage.getCost() + 0.60; }
}

public class Task01 {
    public static void main(String[] args) {
        Beverage order = new DarkRoast();
        order = new SteamedMilk(order);
        order = new CaramelDrizzle(order);
        order = new WhippedCream(order);

        System.out.println(order.getDescription() + " -> $" + String.format("%.2f", order.getCost()));
    }
}