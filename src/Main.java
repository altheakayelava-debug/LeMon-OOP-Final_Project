/**
 * Starts the program.
 * A small console menu: play a phase, play both, run the tests, or exit.
 * Use --gui for the windowed title screen; console is the default.
 */
public class Main {
    public static void main(String[] args) {
        for (String arg : args) {
            if ("--gui".equalsIgnoreCase(arg)) {
                Console.enableGui();
            } else if ("--console".equalsIgnoreCase(arg)) {
                Console.useConsole();
            }
        }

        boolean running = true;
        while (running) {
            Console.banner(
                    "LeMon: Labyrinth Explorers Monsters",
                    "Main Menu");

            int choice = Console.mainMenu("What do you want to do?",
                    "Play Phase 1 - The Invitation",
                    "Play Phase 2 - The First Floor",
                    "Play both phases",
                    "Run the tests",
                    "Exit",
                    "Play Phase 3 - The Crossroads",
                    "Play Phase 4 - The Last Room",
                    "Play all four phases");

            if (choice == 1) {
                PhaseOne.play();
            } else if (choice == 2) {
                PhaseTwo.play();
            } else if (choice == 3) {
                Player susie = new Player("Susie");
                boolean accepted = PhaseOne.play(susie);
                if (accepted) {
                    PhaseTwo.play(susie);
                }
            } else if (choice == 4) {
                Tests.runAll();
                Console.pause();
            } else if (choice == 6) {
                PhaseThree.play();
            } else if (choice == 7) {
                PhaseFour.play();
            } else if (choice == 8) {
                Player susie = new Player("Susie");
                boolean accepted = PhaseOne.play(susie);
                if (accepted) {
                    PhaseTwo.play(susie);
                    boolean goToPhaseFour = PhaseThree.play();
                    if (goToPhaseFour) {
                        PhaseFour.play(susie);  // RRRR only; LLLL stops at the King
                    }
                }
            } else {
                running = false;
            }
        }

        Console.thanks();
        Console.close();
    }
}
