import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

/**
 * Formula 1 Championship Simulator: menu, race simulation, standings and title odds.
 */
public class Main {
    static ArrayList<Team> teams = new ArrayList<Team>();
    static Scanner scanner = new Scanner(System.in);
    static Random random = new Random();
    static int[] POINTS = {25, 18, 15, 12, 10, 8, 6, 4, 2, 1};
    static int RACES_PER_SEASON = 24;
    static int raceNumber = 0;
    static int ODDS_SEASONS = 1000;

    public static void main(String[] args) {
        setUpGrid();
        System.out.println("=== FORMULA 1 CHAMPIONSHIP SIMULATOR ===");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. View teams");
            System.out.println("2. Create your own team");
            System.out.println("3. Simulate one race");
            System.out.println("4. Simulate a full season");
            System.out.println("5. Driver standings");
            System.out.println("6. Team standings");
            System.out.println("7. Championship odds (" + ODDS_SEASONS + " simulated seasons)");
            System.out.println("8. Quit");
            int choice = readNumber("Choose: ", 1, 8);

            if (choice == 1) viewTeams();
            else if (choice == 2) createTeam();
            else if (choice == 3) simulateRace();
            else if (choice == 4) simulateSeason();
            else if (choice == 5) driverStandings();
            else if (choice == 6) teamStandings();
            else if (choice == 7) championshipOdds(null);
            else running = false;
        }
        System.out.println("Thanks for playing!");
    }

    /**
     * The 2025 F1 grid. Mid-season swaps: Tsunoda replaced Lawson at Red Bull after
     * round 2, and Colapinto replaced Doohan at Alpine after round 6.
     * Car stats and skill ratings are my own estimates, not official numbers.
     */
    static void setUpGrid() {
        teams.add(new Team("McLaren", new Car(95, 97, 92), new Driver("Lando Norris", 92), new Driver("Oscar Piastri", 91)));
        teams.add(new Team("Ferrari", new Car(96, 91, 90), new Driver("Charles Leclerc", 92), new Driver("Lewis Hamilton", 90)));
        teams.add(new Team("Red Bull", new Car(94, 90, 91), new Driver("Max Verstappen", 97), new Driver("Yuki Tsunoda", 82)));
        teams.add(new Team("Mercedes", new Car(94, 90, 92), new Driver("George Russell", 90), new Driver("Kimi Antonelli", 83)));
        teams.add(new Team("Williams", new Car(89, 84, 88), new Driver("Carlos Sainz", 87), new Driver("Alex Albon", 85)));
        teams.add(new Team("Aston Martin", new Car(86, 84, 88), new Driver("Fernando Alonso", 88), new Driver("Lance Stroll", 78)));
        teams.add(new Team("Racing Bulls", new Car(88, 84, 87), new Driver("Isack Hadjar", 83), new Driver("Liam Lawson", 80)));
        teams.add(new Team("Haas", new Car(86, 82, 86), new Driver("Esteban Ocon", 83), new Driver("Oliver Bearman", 82)));
        teams.add(new Team("Sauber", new Car(82, 81, 85), new Driver("Nico Hulkenberg", 84), new Driver("Gabriel Bortoleto", 81)));
        teams.add(new Team("Alpine", new Car(84, 81, 84), new Driver("Pierre Gasly", 84), new Driver("Franco Colapinto", 78)));
    }

    static void viewTeams() {
        for (Team t : teams) {
            System.out.println(t.getName() + " | Car: " + t.getCar());
            System.out.println("   " + t.getDriver1().getName() + " (skill " + t.getDriver1().getSkill() + ")");
            System.out.println("   " + t.getDriver2().getName() + " (skill " + t.getDriver2().getSkill() + ")");
        }
    }

    /**
     * Lets the user build their own team from scratch and adds it to the grid.
     */
    static void createTeam() {
        String teamName = readText("Team name: ");

        System.out.println("Car stats (1-100):");
        int speed = readNumber("  Top speed: ", 1, 100);
        int handling = readNumber("  Handling: ", 1, 100);
        int reliability = readNumber("  Reliability: ", 1, 100);
        Car car = new Car(speed, handling, reliability);

        String name1 = readText("Driver 1 name: ");
        int skill1 = readNumber("Driver 1 skill (1-100): ", 1, 100);
        String name2 = readText("Driver 2 name: ");
        int skill2 = readNumber("Driver 2 skill (1-100): ", 1, 100);

        Team team = new Team(teamName, car, new Driver(name1, skill1), new Driver(name2, skill2));
        teams.add(team);
        System.out.println(teamName + " has joined the grid! Car rating: " + car.getRating());

        // Evaluate the new team right away by simulating many seasons.
        System.out.println();
        System.out.println("Evaluating " + teamName + "...");
        championshipOdds(team);
    }

    /** Menu option 3: runs one race and prints the full results. */
    static void simulateRace() {
        raceNumber++;
        System.out.println("--- Race " + raceNumber + " ---");
        runRace(true);
    }

    /**
     * Runs one race and gives out points. Returns the winner.
     * If printResults is true, prints the whole finishing order.
     */
    static Driver runRace(boolean printResults) {
        ArrayList<Driver> drivers = new ArrayList<Driver>();
        ArrayList<Double> scores = new ArrayList<Double>();

        // 1. Give every driver a performance score: 60% car, 40% driver, plus luck.
        for (Team t : teams) {
            double carRating = t.getCar().getRating();
            drivers.add(t.getDriver1());
            scores.add(carRating * 0.6 + t.getDriver1().getSkill() * 0.4 + random.nextInt(15));
            drivers.add(t.getDriver2());
            scores.add(carRating * 0.6 + t.getDriver2().getSkill() * 0.4 + random.nextInt(15));
        }

        // 2. Sort from highest score to lowest (selection sort).
        //    When two scores swap places, their drivers swap too, so they stay matched.
        for (int i = 0; i < scores.size() - 1; i++) {
            int best = i;
            for (int j = i + 1; j < scores.size(); j++) {
                if (scores.get(j) > scores.get(best)) {
                    best = j;
                }
            }
            double tempScore = scores.get(i);
            scores.set(i, scores.get(best));
            scores.set(best, tempScore);

            Driver tempDriver = drivers.get(i);
            drivers.set(i, drivers.get(best));
            drivers.set(best, tempDriver);
        }

        // 3. Give points to the top 10 and a win to first place.
        for (int i = 0; i < drivers.size(); i++) {
            int pointsEarned = 0;
            if (i < POINTS.length) {
                pointsEarned = POINTS[i];
            }
            drivers.get(i).addPoints(pointsEarned);
            if (printResults) {
                System.out.println("P" + (i + 1) + "  " + drivers.get(i).getName() + "  +" + pointsEarned);
            }
        }
        drivers.get(0).addWin();
        return drivers.get(0);
    }

    /** Clears all points and runs a full season, printing each race winner. */
    static void simulateSeason() {
        for (Team t : teams) {
            t.getDriver1().resetStats();
            t.getDriver2().resetStats();
        }
        raceNumber = 0;

        for (int race = 1; race <= RACES_PER_SEASON; race++) {
            raceNumber++;
            Driver winner = runRace(false);
            System.out.println("Race " + race + " winner: " + winner.getName());
        }

        ArrayList<Driver> standings = sortedDrivers();
        System.out.println();
        System.out.println("WORLD CHAMPION: " + standings.get(0).getName()
                + " with " + standings.get(0).getPoints() + " points!");
    }

    /** Returns every driver on the grid (not sorted). */
    static ArrayList<Driver> allDrivers() {
        ArrayList<Driver> drivers = new ArrayList<Driver>();
        for (Team t : teams) {
            drivers.add(t.getDriver1());
            drivers.add(t.getDriver2());
        }
        return drivers;
    }

    /** Returns every driver, sorted by points from highest to lowest. */
    static ArrayList<Driver> sortedDrivers() {
        ArrayList<Driver> drivers = allDrivers();
        for (int i = 0; i < drivers.size() - 1; i++) {
            int best = i;
            for (int j = i + 1; j < drivers.size(); j++) {
                if (drivers.get(j).getPoints() > drivers.get(best).getPoints()) {
                    best = j;
                }
            }
            Driver temp = drivers.get(i);
            drivers.set(i, drivers.get(best));
            drivers.set(best, temp);
        }
        return drivers;
    }

    static void driverStandings() {
        System.out.println("DRIVER STANDINGS");
        ArrayList<Driver> standings = sortedDrivers();
        for (int i = 0; i < standings.size(); i++) {
            Driver d = standings.get(i);
            System.out.println((i + 1) + ". " + d.getName() + " - " + d.getPoints() + " pts, " + d.getWins() + " wins");
        }
    }

    static void teamStandings() {
        System.out.println("TEAM STANDINGS");
        ArrayList<Team> sorted = new ArrayList<Team>(teams);
        for (int i = 0; i < sorted.size() - 1; i++) {
            int best = i;
            for (int j = i + 1; j < sorted.size(); j++) {
                if (sorted.get(j).getTeamPoints() > sorted.get(best).getTeamPoints()) {
                    best = j;
                }
            }
            Team temp = sorted.get(i);
            sorted.set(i, sorted.get(best));
            sorted.set(best, temp);
        }
        // Total points scored by everyone, so we can show each team's share.
        int totalPoints = 0;
        for (Team t : teams) {
            totalPoints += t.getTeamPoints();
        }

        for (int i = 0; i < sorted.size(); i++) {
            Team t = sorted.get(i);
            double share = 0;
            if (totalPoints > 0) {
                share = 100.0 * t.getTeamPoints() / totalPoints;
            }
            System.out.printf("%d. %s - %d pts (%.1f%% of all points)%n", i + 1, t.getName(), t.getTeamPoints(), share);
        }
    }

    /**
     * Estimates championship chances by simulating many full seasons and counting
     * how often each driver and team finishes first. Title chance = titles / seasons.
     * If yourTeam isn't null, also reports that team's chance and average finishing position.
     * The real standings are saved before and put back after, so nothing is lost.
     */
    static void championshipOdds(Team yourTeam) {
        ArrayList<Driver> drivers = allDrivers();

        // 1. Save everyone's current points and wins.
        int[] savedPoints = new int[drivers.size()];
        int[] savedWins = new int[drivers.size()];
        for (int i = 0; i < drivers.size(); i++) {
            savedPoints[i] = drivers.get(i).getPoints();
            savedWins[i] = drivers.get(i).getWins();
        }

        int[] driverTitles = new int[drivers.size()];
        int[] teamTitles = new int[teams.size()];
        int yourTeamPositionTotal = 0;

        // 2. Simulate many seasons and count who wins each one.
        for (int season = 0; season < ODDS_SEASONS; season++) {
            for (Driver d : drivers) {
                d.resetStats();
            }
            for (int race = 0; race < RACES_PER_SEASON; race++) {
                runRace(false);
            }

            int bestDriver = 0;
            for (int i = 1; i < drivers.size(); i++) {
                if (drivers.get(i).getPoints() > drivers.get(bestDriver).getPoints()) {
                    bestDriver = i;
                }
            }
            driverTitles[bestDriver]++;

            int bestTeam = 0;
            for (int i = 1; i < teams.size(); i++) {
                if (teams.get(i).getTeamPoints() > teams.get(bestTeam).getTeamPoints()) {
                    bestTeam = i;
                }
            }
            teamTitles[bestTeam]++;

            // Your team's finishing position = 1 + number of teams that scored more.
            if (yourTeam != null) {
                int position = 1;
                for (Team t : teams) {
                    if (t.getTeamPoints() > yourTeam.getTeamPoints()) {
                        position++;
                    }
                }
                yourTeamPositionTotal += position;
            }
        }

        // 3. Put the real standings back.
        for (int i = 0; i < drivers.size(); i++) {
            drivers.get(i).restoreStats(savedPoints[i], savedWins[i]);
        }

        // Remember your team's title count now, because printing below clears the counts.
        int yourTeamTitles = 0;
        if (yourTeam != null) {
            yourTeamTitles = teamTitles[teams.indexOf(yourTeam)];
        }

        // 4. Print the results, biggest chance first.
        System.out.println("DRIVERS' TITLE ODDS (" + ODDS_SEASONS + " seasons)");
        while (true) {
            int best = -1;
            for (int i = 0; i < driverTitles.length; i++) {
                if (driverTitles[i] > 0 && (best == -1 || driverTitles[i] > driverTitles[best])) {
                    best = i;
                }
            }
            if (best == -1) break;
            System.out.printf("  %-20s %5.1f%%%n", drivers.get(best).getName(), 100.0 * driverTitles[best] / ODDS_SEASONS);
            driverTitles[best] = 0; // so it isn't printed again
        }

        System.out.println("TEAMS' TITLE ODDS");
        while (true) {
            int best = -1;
            for (int i = 0; i < teamTitles.length; i++) {
                if (teamTitles[i] > 0 && (best == -1 || teamTitles[i] > teamTitles[best])) {
                    best = i;
                }
            }
            if (best == -1) break;
            System.out.printf("  %-20s %5.1f%%%n", teams.get(best).getName(), 100.0 * teamTitles[best] / ODDS_SEASONS);
            teamTitles[best] = 0;
        }
        System.out.println("(Anyone not listed never won the title in these simulations.)");

        if (yourTeam != null) {
            System.out.println();
            System.out.println("YOUR TEAM: " + yourTeam.getName());
            System.out.printf("  Constructors' title chance: %.1f%%%n", 100.0 * yourTeamTitles / ODDS_SEASONS);
            System.out.printf("  Average finishing position: %.1f out of %d teams%n",
                    (double) yourTeamPositionTotal / ODDS_SEASONS, teams.size());
        }
    }

    // ----- Input helpers -----

    /** Keeps asking until the user types a whole number between min and max. */
    static int readNumber(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int n = Integer.parseInt(line);
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException e) {
                // not a number, ask again
            }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }

    /** Keeps asking until the user types something. */
    static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) return line;
        }
    }
}
