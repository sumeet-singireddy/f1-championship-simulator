/**
 * A driver with a skill rating (1-100) and their championship points.
 */
public class Driver {
    private String name;
    private int skill;
    private int points;
    private int wins;

    public Driver(String name, int skill) {
        this.name = name;
        this.skill = skill;
        this.points = 0;
        this.wins = 0;
    }

    public void addPoints(int p) {
        points += p;
    }

    public void addWin() {
        wins++;
    }

    public void resetStats() {
        points = 0;
        wins = 0;
    }

    /** Puts back saved stats (used after the odds simulation so real standings aren't lost). */
    public void restoreStats(int savedPoints, int savedWins) {
        points = savedPoints;
        wins = savedWins;
    }

    public String getName() { return name; }
    public int getSkill() { return skill; }
    public int getPoints() { return points; }
    public int getWins() { return wins; }
}
