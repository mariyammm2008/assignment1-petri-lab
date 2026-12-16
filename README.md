# assignment1-petri-lab

**OOP (Java) · Assignment 1: Petri Lab — Grow Your First Colony**
Student: Khalifa Mariyam

## About

Two classes simulate a small colony of microbes:

- **`Microbe`** eats, burns energy, divides and dies.
- **`PetriDish`** keeps microbes in an array (`Microbe[]`, no `ArrayList`) and moves time forward one tick at a time.

All fields are `private`. Every constructor and setter checks its input, so invalid values never get into an object: they are replaced or rejected exactly as the specification says. Blank strings are checked with `isBlank()`, and ranges are checked as `x >= min && x <= max`, which also rejects `Double.NaN`.

## How to compile and run

Java 17 or newer. From the project folder:

```bash
javac -d out src/*.java
java -cp out Main
java -cp out PetriTests
```

## Project structure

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
├── README.md
└── .gitignore
```

## Class diagram

![Class diagram](docs/classes.png)

## Some decisions

- **`eat(food)`** compares `food` with `100 - energy` instead of checking `energy + food > 100`. With a huge `food` (for example `Integer.MAX_VALUE`) the sum would overflow and become negative.
- **`divide()`** makes the daughter with the normal constructor and then sets her `generation` directly. This is allowed because private fields are visible inside the same class, and the class has no extra setters.
- **`tick()`** saves `before = count` first, so daughters born in this tick do not live or divide until the next tick. If the dish is full, the daughter is lost, but the parent has already given half of its energy.
- **`strongest()`** uses `>` (not `>=`), so on a tie the first microbe stays the strongest.
- **`removeDead()`** moves living microbes to the left with two indexes (read and write), keeps their order, and sets the freed cells to `null`.

## Main

`Main` creates a dish with 5 microbes of 3 species (E.coli, B.subtilis, S.aureus); one of them is named after me (`Mariyam`). It also creates and prints one microbe with invalid values: `new Microbe("", "E.coli", 500, -3)` becomes `microbe`, energy 50, size 1.0.

Then it runs 8 ticks, feeds the microbes on odd ticks and calls `printReport()` and `removeDead()` after every tick. The output shows divisions (for example `Mariyam-g2` on tick 1) and a death (`Moss` on tick 4, because its big size burns 24 energy per tick). At the end it prints the dish, the strongest microbe and the average energy.

## PetriTests

`PetriTests` uses the `check(name, condition)` helper and has 33 checks:

- **normal** cases: constructors, `eat`, `metabolism`, `live`, `divide`, `add`, `tick`, `strongest`, `averageEnergy`, `removeDead`;
- **boundary** cases: energy 0 and 100, size 0.5 and 10.0, eating up to exactly 100, `Integer.MAX_VALUE` food, `canDivide` at 80 and 79, a dish with capacity 1, `get(count)` and `get(-1)`, a tie in `strongest`;
- **invalid** cases: blank and `null` strings, energy 500 and -1, size -3 and `NaN`, wrong setters, `eat(0)` and `eat(-5)`, a dead microbe eating, `divide()` when it can't, capacity 0 and 101, `add(null)`, an empty dish.

Result: `passed: 33, failed: 0`.
