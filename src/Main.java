public class Main {
    public static void main(String[] args) {
        PetriDish dish = new PetriDish("Lab dish A", 12);

        // 5 microbes of 3 species, one is named after me
        dish.add(new Microbe("Mariyam", "E.coli", 85, 1.0));
        dish.add(new Microbe("Spark", "E.coli", 70, 1.5));
        dish.add(new Microbe("Bolt", "B.subtilis", 60, 2.0));
        dish.add(new Microbe("Moss", "B.subtilis", 30, 8.0));
        dish.add(new Microbe("Rex", "S.aureus", 50, 2.5));

        // a microbe with invalid values: the constructor replaces them
        Microbe invalid = new Microbe("", "E.coli", 500, -3);
        System.out.println("Invalid input fixed: " + invalid);
        System.out.println();

        System.out.println("Start:");
        dish.printReport();
        System.out.println();

        for (int t = 1; t <= 8; t++) {
            // feed on odd ticks
            if (t % 2 == 1) {
                dish.feedAll(25);
                System.out.println("Fed everyone with 25");
            }

            int born = dish.tick();
            System.out.println("Tick " + dish.getTickNumber() + ": " + born + " daughter(s) added");
            dish.printReport();

            int removed = dish.removeDead();
            System.out.println("Removed dead: " + removed);
            System.out.println();
        }

        System.out.println("Final dish: " + dish);
        System.out.println("Strongest: " + dish.strongest());
        System.out.println("Average energy: " + String.format("%.1f", dish.averageEnergy()));
        Microbe m1 = new Microbe("Test1", "E.coli", 50, 1.5);
System.out.println("Metabolism (size 1.5): " + m1.metabolism());

Microbe m2 = new Microbe("Test2", "E.coli", 50, 0.5);
System.out.println("Metabolism (size 0.5): " + m2.metabolism());

    }
}
