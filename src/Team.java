/**
 * A team has a name, one car, and two drivers.
 */
public class Team {
    private String name;
    private Car car;
    private Driver driver1;
    private Driver driver2;

    public Team(String name, Car car, Driver driver1, Driver driver2) {
        this.name = name;
        this.car = car;
        this.driver1 = driver1;
        this.driver2 = driver2;
    }

    /**
     * Returns the team's total points: both drivers' points added together.
     * Calculated fresh every time, so it can never get out of sync with the drivers.
     */
    public int getTeamPoints() {
        return driver1.getPoints() + driver2.getPoints();
    }

    public String getName() { return name; }
    public Car getCar() { return car; }
    public Driver getDriver1() { return driver1; }
    public Driver getDriver2() { return driver2; }
}
