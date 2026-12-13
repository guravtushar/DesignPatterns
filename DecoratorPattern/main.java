/*
The Decorator Pattern in LLD is used when you want to dynamically add responsibilities/features to an object without modifying its orginal class
*/

package DecoratorPattern;

// Component
interface Coffee {
    double getCost();
    String getDescription();
}

// Concrete Component
class SimpleCoffee implements Coffee {
    @Override
    public double getCost() {
        return 100;
    }

    @Override
    public String getDescription() {
        return "Simple Coffee";
    }
}

// Concrete Decorator
class MilkDecorator implements Coffee {

    private Coffee coffee;

    public MilkDecorator(Coffee coffee) {
        this.coffee = coffee;
    }

    @Override
    public double getCost() {
        return coffee.getCost() + 20;
    }

    @Override
    public String getDescription() {
        return coffee.getDescription() + ", Milk";
    }
}

// Concrete Decorator
class SugarDecorator implements Coffee {

    private Coffee coffee;

    public SugarDecorator(Coffee coffee) {
        this.coffee = coffee;
    }

    @Override
    public double getCost() {
        return coffee.getCost() + 10;
    }

    @Override
    public String getDescription() {
        return coffee.getDescription() + ", Sugar";
    }
}

// Concrete Decorator
class WhippedCreamDecorator implements Coffee {

    private Coffee coffee;

    public WhippedCreamDecorator(Coffee coffee) {
        this.coffee = coffee;
    }

    @Override
    public double getCost() {
        return coffee.getCost() + 30;
    }

    @Override
    public String getDescription() {
        return coffee.getDescription() + ", Whipped Cream";
    }
}

// Main
public class main {
    public static void main(String[] args) {

        // Basic Coffee
        Coffee coffee = new SimpleCoffee();
        System.out.println(coffee.getDescription() + " = Rs." + coffee.getCost());

        // Add Milk
        coffee = new MilkDecorator(coffee);
        System.out.println(coffee.getDescription() + " = Rs." + coffee.getCost());

        // Add Sugar
        coffee = new SugarDecorator(coffee);
        System.out.println(coffee.getDescription() + " = Rs." + coffee.getCost());

        // Add Whipped Cream
        coffee = new WhippedCreamDecorator(coffee);
        System.out.println(coffee.getDescription() + " = Rs." + coffee.getCost());
    }
}