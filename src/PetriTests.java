public class PetriTests {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("PASS  " + name); }
        else           { failed++; System.out.println("FAIL  " + name); }
    }

    public static void main(String[] args) {
        // ---------- normal cases ----------
        Microbe a = new Microbe("Alpha", "E.coli", 70, 2.0);
        check("normal: constructor keeps valid values",
                a.getName().equals("Alpha") && a.getSpecies().equals("E.coli")
                && a.getEnergy() == 70 && a.getSize() == 2.0
                && a.getGeneration() == 1 && a.isAlive());

        Microbe b = new Microbe("Beta", "E.coli");
        check("normal: short constructor gives energy 50 and size 1.0",
                b.getEnergy() == 50 && b.getSize() == 1.0);

        check("normal: eat(10) adds 10 energy", b.eat(10) && b.getEnergy() == 60);

        Microbe c = new Microbe("Gamma", "B.subtilis", 50, 1.5);
        check("normal: metabolism of size 1.5 is 5", c.metabolism() == 5);
        c.live();
        check("normal: live() takes metabolism from energy", c.getEnergy() == 45 && c.isAlive());

        Microbe p = new Microbe("Mom", "E.coli", 90, 1.0);
        Microbe d = p.divide();
        check("normal: divide() halves parent energy and makes a daughter",
                d != null && p.getEnergy() == 45 && d.getEnergy() == 45
                && d.getName().equals("Mom-g2") && d.getGeneration() == 2
                && d.getSpecies().equals("E.coli") && d.getSize() == 1.0);

        PetriDish dish = new PetriDish("Test dish", 5);
        dish.add(new Microbe("One", "E.coli", 85, 1.0));
        dish.add(new Microbe("Two", "E.coli", 40, 1.0));
        check("normal: add() puts microbes in the dish", dish.getCount() == 2 && dish.get(1).getName().equals("Two"));
        check("normal: tick() returns number of daughters added", dish.tick() == 1 && dish.getCount() == 3 && dish.getTickNumber() == 1);
        check("normal: strongest() finds the most energy", dish.strongest().getName().equals("One"));

        // ---------- boundary cases ----------
        Microbe zero = new Microbe("Zero", "E.coli", 0, 1.0);
        check("boundary: energy 0 is valid and microbe is alive", zero.getEnergy() == 0 && zero.isAlive());
        zero.live();
        check("boundary: energy 0 microbe dies on first live()", !zero.isAlive() && zero.getEnergy() == 0);

        Microbe edges = new Microbe("Edge", "E.coli", 100, 10.0);
        check("boundary: energy 100 and size 10.0 are kept", edges.getEnergy() == 100 && edges.getSize() == 10.0);
        check("boundary: setSize(0.5) is accepted", edges.setSize(0.5) && edges.getSize() == 0.5);

        Microbe full = new Microbe("Full", "E.coli", 90, 1.0);
        check("boundary: eat() never goes above 100", full.eat(10) && full.getEnergy() == 100);
        Microbe huge = new Microbe("Huge", "E.coli", 50, 1.0);
        check("boundary: eat(Integer.MAX_VALUE) gives 100, no overflow",
                huge.eat(Integer.MAX_VALUE) && huge.getEnergy() == 100);

        check("boundary: canDivide() is true at energy 80", new Microbe("E80", "E.coli", 80, 1.0).canDivide());
        check("boundary: canDivide() is false at energy 79", !new Microbe("E79", "E.coli", 79, 1.0).canDivide());

        PetriDish small = new PetriDish("Small", 1);
        check("boundary: capacity 1 dish is full after one add",
                small.add(new Microbe("A", "E.coli")) && !small.add(new Microbe("B", "E.coli")) && small.getCount() == 1);
        check("boundary: get(count) and get(-1) return null", small.get(1) == null && small.get(-1) == null);

        PetriDish tie = new PetriDish("Tie", 3);
        tie.add(new Microbe("First", "E.coli", 60, 1.0));
        tie.add(new Microbe("Second", "E.coli", 60, 1.0));
        check("boundary: strongest() returns the first one on a tie", tie.strongest().getName().equals("First"));

        // ---------- invalid cases ----------
        Microbe bad = new Microbe("", "E.coli", 500, -3);
        check("invalid: blank name, energy 500, size -3 are replaced",
                bad.getName().equals("microbe") && bad.getEnergy() == 50 && bad.getSize() == 1.0);

        Microbe nulls = new Microbe(null, "   ", -1, Double.NaN);
        check("invalid: null name, blank species, energy -1, NaN size are replaced",
                nulls.getName().equals("microbe") && nulls.getSpecies().equals("unknown")
                && nulls.getEnergy() == 50 && nulls.getSize() == 1.0);

        Microbe keep = new Microbe("Keep", "E.coli", 50, 2.0);
        check("invalid: setName(\"  \") and setName(null) return false and change nothing",
                !keep.setName("  ") && !keep.setName(null) && keep.getName().equals("Keep"));
        check("invalid: setSize(NaN) and setSize(11) return false and change nothing",
                !keep.setSize(Double.NaN) && !keep.setSize(11) && keep.getSize() == 2.0);
        check("invalid: eat(0) and eat(-5) return false", !keep.eat(0) && !keep.eat(-5) && keep.getEnergy() == 50);
        check("invalid: a dead microbe cannot eat", !zero.eat(20) && zero.getEnergy() == 0);
        check("invalid: divide() returns null when it cannot divide", keep.divide() == null && keep.getEnergy() == 50);

        PetriDish wrong = new PetriDish("  ", 0);
        check("invalid: blank label -> \"dish\", capacity 0 -> 10",
                wrong.getLabel().equals("dish") && wrong.getCapacity() == 10);
        check("invalid: capacity 101 -> 10", new PetriDish("Big", 101).getCapacity() == 10);
        check("invalid: add(null) returns false", !wrong.add(null) && wrong.getCount() == 0);
        check("invalid: empty dish has no strongest and average 0.0",
                wrong.strongest() == null && wrong.averageEnergy() == 0.0);

        // ---------- removeDead ----------
        PetriDish mixed = new PetriDish("Mixed", 4);
        Microbe dead1 = new Microbe("Dead1", "E.coli", 0, 1.0);
        dead1.live();
        mixed.add(dead1);
        mixed.add(new Microbe("Live1", "E.coli", 40, 1.0));
        mixed.add(new Microbe("Live2", "E.coli", 60, 1.0));
        check("normal: averageEnergy() counts only living microbes", mixed.averageEnergy() == 50.0);
        check("normal: removeDead() removes 1 and keeps order",
                mixed.removeDead() == 1 && mixed.getCount() == 2
                && mixed.get(0).getName().equals("Live1") && mixed.get(1).getName().equals("Live2")
                && mixed.get(2) == null);

        System.out.println();
        System.out.println("passed: " + passed + ", failed: " + failed);
    }
}
