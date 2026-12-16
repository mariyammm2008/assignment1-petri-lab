# assignment1-petri-lab

**Assignment 1: Petri Lab — Grow Your First Colony**
Student: Khalifa Mariyam | Course: OOP (Java) | Source files: `src/Microbe.java`, `src/PetriDish.java`, `src/Main.java`, `src/PetriTests.java`

## A. Project Overview

This program is a small simulation of a colony of microbes in a Petri dish. A `Microbe` can eat, burn energy every tick, divide into two when it has enough energy, and die when its energy reaches 0. A `PetriDish` keeps the microbes in an array and moves time forward one tick at a time: first every microbe lives, then the strong ones divide and their daughters are added to the dish. `Main` runs a colony for 8 ticks and prints a report after each tick, and `PetriTests` checks that every rule of the specification works.

**What I implemented:**

- Class `Microbe` with private fields, two constructors, getters, `setName`, `setSize`, `eat`, `metabolism`, `live`, `canDivide`, `divide` and `toString`.
- Class `PetriDish` that stores microbes in a `Microbe[]` array (no `ArrayList`) with `add`, `get`, `feedAll`, `tick`, `countAlive`, `strongest`, `averageEnergy`, `removeDead`, `printReport` and `toString`.
- Validation of all input: invalid values are replaced or rejected exactly as the rules say. Blank strings are checked with `isBlank()`, and ranges are checked as `x >= min && x <= max`, which also rejects `Double.NaN`.
- `Main` with 5 microbes of 3 species (one is named after me, `Mariyam`), one microbe with invalid values, 8 ticks with a division and a death, and `removeDead()` after every tick.
- `PetriTests` with 33 checks: normal, boundary and invalid cases. All of them pass.

## B. Environment and Program Structure

**Environment**

- Language: Java 17 or newer
- Compiler: `javac`
- No packages, no libraries, no inheritance, no exceptions

**How to compile and run** (from the project folder):

```bash
javac -d out src/*.java
java -cp out Main
java -cp out PetriTests
```

**Files**

| File | What it is for |
|------|----------------|
| `src/Microbe.java` | One microbe: its data and what it can do |
| `src/PetriDish.java` | The dish: an array of microbes and the tick logic |
| `src/Main.java` | Runs the simulation and prints the reports |
| `src/PetriTests.java` | Checks every rule with the `check(name, condition)` helper |
| `docs/classes.png` | UML class diagram |
| `docs/screenshots/` | Screenshots of the output |

**Repository structure**

```
assignment1-petri-lab/
├── src/
│   ├── Microbe.java
│   ├── PetriDish.java
│   ├── Main.java
│   └── PetriTests.java
├── docs/
│   ├── classes.png
│   └── screenshots/
│       ├── main_output.png
│       └── tests_passed.png
├── README.md
└── .gitignore
```

## C. Class Design

**Microbe**

| Field | Rule |
|-------|------|
| `private String name` | Null or blank → `"microbe"` |
| `private final String species` | Null or blank → `"unknown"` |
| `private int energy` | Always 0–100. In the constructor, outside 0–100 → 50 |
| `private double size` | Always 0.5–10.0. In the constructor, outside 0.5–10.0 → 1.0 |
| `private int generation` | 1 for a new microbe |
| `private boolean alive` | `true` for a new microbe |

**PetriDish**

| Field | Rule |
|-------|------|
| `private final String label` | Null or blank → `"dish"` |
| `private final Microbe[] slots` | `new Microbe[capacity]`, capacity outside 1–100 → 10 |
| `private int count` | The first `count` cells hold microbes, the rest are `null` |
| `private int tickNumber` | Starts at 0 |

**Class diagram.** A dish holds microbes (aggregation from `PetriDish` to `Microbe`, 0..capacity).

![Class diagram](docs/classes.png)

**Some details of the code:**

- `eat(food)` compares `food` with `100 - energy` instead of checking `energy + food > 100`. For a huge `food`, like `Integer.MAX_VALUE`, the sum would overflow and become negative.
- `divide()` creates the daughter with the normal constructor and then writes `daughter.generation = generation + 1`. Code inside a class can use the private fields of any object of that class.
- `strongest()` uses `>` and not `>=`, so on a tie the first microbe stays the strongest.
- `removeDead()` moves living microbes to the left with two indexes (read and write), keeps their order, and puts `null` in the freed cells.

## D. Screenshots

**Main output.** Tick 1 shows a division (`Mariyam-g2`, `Spark-g2`), tick 4 shows a death (`Moss`, then `Removed dead: 1`). The end shows the dish, the strongest microbe and the average energy.

![Main output](docs/screenshots/main_output.png)

**All tests passing.** `passed: 33, failed: 0`.

![Tests passed](docs/screenshots/tests_passed.png)

## E. Questions

**Why is there no setter for `species`, `energy` and `generation`?**

- `species` is `final`: a microbe can't turn into another species, so it is set once in the constructor.
- `energy` should change only through what the microbe does: `eat()`, `live()` and `divide()`. These methods keep the rules: energy stays in 0–100, and at 0 the microbe dies. A `setEnergy()` would let any code break this, for example give energy to a dead microbe or set it to 500.
- `generation` is decided only at birth: 1 for a new microbe, parent + 1 for a daughter. If it could be changed later, the family history would not be true anymore.

So the data is protected: it changes only through methods that check the rules.

**Why does `tick()` save `before`, even though a daughter (energy ≤ 50) could not divide in its first tick anyway?**

Because only the microbes that were in the dish at the start of the tick should take part in it. Daughters land in the cells from `before` onwards, so they live and divide only from the next tick. If the loop used `count`, it would grow while new daughters are added, and the loop would also go over the new daughters. Right now this gives the same result only by coincidence of the numbers (a daughter has at most 50 energy and needs 80 to divide). If a rule changed, for example the divide limit or the daughter's energy, the code would quietly break. With `before`, the number of steps is fixed at the start, and the code does exactly what the rule says without depending on that coincidence.

**One bug I met and how I fixed it**

In the first version of `Main` nobody died. I fed the microbes with 25 every second tick, and that was enough for all of them, even for `Moss`, which had size 4.0 (metabolism 12). But the output must show at least one death. To fix it, I made `Moss` bigger: size 8.0, so `(int) Math.ceil(8.0 * 3) = 24` energy per tick, with a start energy of 30. Now it burns more than it eats and dies on tick 4, while the small microbes survive. This matches the hint that big microbes starve first.
