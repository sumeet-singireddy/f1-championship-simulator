/**
 * A Formula 1 car. Each stat is from 1 to 100.
 */
public class Car {
    private int topSpeed;
    private int handling;
    private int reliability;

    public Car(int topSpeed, int handling, int reliability) {
        this.topSpeed = topSpeed;
        this.handling = handling;
        this.reliability = reliability;
    }

    /**
     * Returns one number for how good this car is overall (a weighted average).
     * Speed and handling count 40% each, reliability counts 20%.
     * The weights add up to 1.0, so the rating stays on the same 1-100 scale.
     */
    public double getRating() {
        return topSpeed * 0.4 + handling * 0.4 + reliability * 0.2;
    }

    public int getTopSpeed() { return topSpeed; }
    public int getHandling() { return handling; }
    public int getReliability() { return reliability; }

    public String toString() {
        return "Speed " + topSpeed + ", Handling " + handling + ", Reliability " + reliability;
    }
}
