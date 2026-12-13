package LLDExamples.ParkingLot.model;

/** Immutable. Behaviour never differed between Car/Bike/Truck, so a type field is enough. */
public final class Vehicle {
    private final String number;
    private final VehicleType type;

    public Vehicle(String number, VehicleType type) {
        this.number = number;
        this.type = type;
    }

    public String getNumber() { return number; }
    public VehicleType getType() { return type; }

    @Override
    public String toString() { return type + "(" + number + ")"; }
}
