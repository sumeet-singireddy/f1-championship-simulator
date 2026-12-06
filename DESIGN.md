# How the F1 Championship Simulator Came Together

This doc explains where the idea came from, how I planned the program, and why it works the way it does.

## The idea

I needed a project for my advanced computer science class in high school, and Formula 1 was what I was into. I was also playing F1 24 at the time, which gave me a lot of the inspiration: building a team, choosing drivers, and running a season.

The goal was a terminal game that plays out a Formula 1 season and lets you put a team you designed yourself up against the real grid.

## Timeline

- **May 2025:** I built the first version in high school, in Java with `Scanner` for input. It had championships: you chose a car and two drivers for your team and raced them in a text-based game.
- **2025–2026:** The original files were lost.
- **December 2026:** I rebuilt it at the same scope, cleaned up the code, updated it to the 2025 grid, and published it here.

## Planning: turning F1 into code

I started by listing the "things" in an F1 season (the nouns) and what happens to them (the verbs).

| Real world | In the code |
|---|---|
| A car (speed, handling, reliability) | `Car` class |
| A driver (name, skill, points, wins) | `Driver` class |
| A team (a car and two drivers) | `Team` class: it *has a* `Car` and *has two* `Driver`s |
| A race, a season, the standings | Methods in `Main`: `runRace()`, `simulateSeason()`, `driverStandings()` |

```
Team
 ├── Car      (topSpeed, handling, reliability)
 ├── Driver 1 (name, skill, points, wins)
 └── Driver 2 (name, skill, points, wins)
```

## How a race works

1. **Score every driver:**
   `score = car rating × 0.6 + driver skill × 0.4 + random luck (0–14)`
2. **Sort** the drivers from highest score to lowest.
3. **Award points** to the top 10: 25, 18, 15, 12, 10, 8, 6, 4, 2, 1 (the real F1 system).
4. **Give a win** to first place.

A season is that race run 24 times, once for each round of the real 2025 calendar.

## How the championship odds work

One season is just one possible outcome; luck can hand the title to someone who usually wouldn't win it. To estimate *chances*, the game:

1. **Saves** everyone's current points and wins.
2. **Simulates 1,000 full seasons**, and after each one records which driver and which team won.
3. **Turns counts into percentages:** title chance = titles won ÷ 1,000.
4. **Restores** the saved standings, so checking the odds never wipes your real season.

When you create a custom team, the game runs this automatically to evaluate it: your team's title chance and its average finishing position across all 1,000 seasons. Team standings also show each team's share of all points scored.

This is called a **Monte Carlo simulation**: instead of working out the probability with a formula, you run the random experiment many times and count the results.

## Design decisions

**1. The car rating is a weighted average (40% speed, 40% handling, 20% reliability).**
Speed and handling decide lap time, so they count most. The weights add up to 1.0, which keeps the rating on the same 1–100 scale as the stats.

**2. The car counts for 60% of a race score and the driver for 40%.**
In real F1 the car matters more than the driver: a great driver in a slow car rarely wins. The weighting reflects that, but driver skill still separates teammates in the same car.

**3. Random luck from 0 to 14.**
Without luck, every race would finish in the same order. The range is big enough that midfield drivers sometimes score points or a podium, but small enough that the fastest cars still win most races.

**4. Team points are calculated, not stored.**
`getTeamPoints()` adds up the two drivers' points every time it's called. If the team kept its own total, a single missed update would put the constructors' standings out of sync with the drivers'. This way there's only one source of truth.

**5. Selection sort with two lists kept in step.**
Drivers and their scores are kept in two parallel `ArrayList`s. Whenever two scores swap places during the sort, their drivers swap too, so each score stays matched to the right driver.

**6. More seasons means steadier odds.**
With 10 simulated seasons, the percentages jump around every time you run them. With 1,000, they barely change between runs, and it still finishes in about a second.

**7. Safe input.**
Every input is read with `nextLine()` and turned into a number with `Integer.parseInt`, inside a `try/catch`. That avoids the common `Scanner` bug where `nextInt()` leaves a newline behind, and it means typing letters asks again instead of crashing the program.

## Challenges

The biggest bug in the original was with car breakdowns. The game was supposed to have a *chance* of a car breaking down, but the code wasn't working right, and sometimes the car broke down every single time you used it. Looking back, the likely cause was the probability check. A random event like that should only happen when a random number falls in a small range (for example, "break down if a random number from 0 to 99 is below 5"). If the comparison or the range is wrong, the condition can end up true almost every time.

When I rebuilt the game, I left breakdowns out at first so I could get the core race and championship logic right. Adding them back properly, with the chance based on the car's reliability rating, is on the list below.

## Known limitations

- Custom teams have no stat budget, so a 100/100/100 car wins almost every race.
- Reliability only affects the car rating; cars never break down (DNF). The original had breakdowns, but they were buggy (see Challenges).
- The parallel lists work, but a `RaceResult` class or a `Comparator` would be cleaner.
- Most of the logic is `static` in `Main`. A separate `Championship` class would organize it better.
- There are no automated tests yet.

## Future ideas

- A stat budget for custom teams
- Bring back breakdowns (DNFs), done right this time: the chance depends on reliability
- Track types (power tracks vs. twisty tracks)
- Saving and loading a season
