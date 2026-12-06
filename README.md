# F1 Championship Simulator

A game where you simulate a whole Formula 1 season from the terminal, build your own team, and find out if it could actually beat McLaren or Red Bull.

I first made this in high school (May 2025) as my project for advanced computer science. I was really into F1 and playing F1 24 at the time, so that's where the idea came from. I lost the original files, so in December 2026 I rebuilt it and finally put it on GitHub.

## What you can do

- Look at the full 2025 grid (10 teams, 20 drivers)
- Make your own team: pick the car's stats and your two drivers
- Simulate one race or the whole 24-race season
- Check the driver and team standings
- See everyone's title odds. The game plays out 1,000 seasons and counts who wins

When you make a custom team, the game automatically tells you its chances of winning the title and where it usually finishes.

## Sample run

One race:

```
--- Race 1 ---
P1  Charles Leclerc  +25
P2  Lando Norris  +18
P3  Fernando Alonso  +15
P4  Alex Albon  +12
P5  Yuki Tsunoda  +10
P6  Isack Hadjar  +8
P7  Max Verstappen  +6
P8  Oscar Piastri  +4
P9  Carlos Sainz  +2
P10  Gabriel Bortoleto  +1
...
```

Title odds (option 7):

```
DRIVERS' TITLE ODDS (1000 seasons)
  Lando Norris          42.6%
  Max Verstappen        32.6%
  Oscar Piastri         21.1%
  Charles Leclerc        2.9%
  Lewis Hamilton         0.4%
  George Russell         0.4%
TEAMS' TITLE ODDS
  McLaren               95.4%
  Ferrari                4.2%
  Red Bull               0.4%
```

Every run is different because of the random luck factor.

## How races work

Every driver gets a score: 60% from the car, 40% from the driver's skill, plus some random luck. Highest score wins. Points go 25, 18, 15, 12, 10, 8, 6, 4, 2, 1, the same as real F1.

The car counts for more than the driver because that's how F1 actually is. Put Verstappen in an Alpine and he's not winning the championship.

If you want the full breakdown of how I planned it and why I made certain choices, check out [DESIGN.md](DESIGN.md).

## Running it

You need Java installed. Open `src/Main.java` in VS Code and hit **Run**, or from a terminal:

```bash
javac -d out src/*.java
java -cp out Main
```

## Note

The car and driver ratings are my own opinions, not official numbers. Feel free to argue with me about them.

## License

MIT. See [LICENSE](LICENSE).
