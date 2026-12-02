/**
 * PHASE 3 of LeMon: Labyrinth Explorers Monsters.
 *
 * The second floor of the labyrinth. Susie reaches a crossroads and must pick
 * GO LEFT or GO RIGHT four times in a row:
 *
 *   LLLL -> Ending 2 - The Yellow King
 *   RRRR -> Phase 4
 *   anything mixed -> Susie notices the place is not Euclidean and tries again.
 *
 * Story text follows Downloads\Polished.docx. Dialogue only: every line goes
 * through Console, like Phase 1. Author-only notes and flow notes are excluded.
 */
public class PhaseThree {

    /**
     * Play the crossroads until Susie reaches one of the two endings.
     * Returns true for RRRR, so the caller can continue into Phase 4.
     * Returns false for LLLL, which ends the run.
     */
    public static boolean play() {
        Player susie = new Player("Susie");
        titleScreen();
        crossroadsIntro(susie);

        while (true) {
            String route = crossroads(susie);
            if (route == null) {
                continue;                       // mixed path: back to the first crossroad
            }
            if (route.equals("LLLL")) {
                kingEnding();
                Console.pause();
                return false;                   // Yellow King: stop, back to the menu
            }
            Console.pause();
            return true;                        // RRRR: Phase 4 can follow
        }
    }

    private static void titleScreen() {
        Console.banner(
                "LeMon: Labyrinth Explorers Monsters",
                "",
                "Phase 3 - The Second Floor",
                "The crossroads");
    }

    /** The first arrival at the crossroad. Not replayed after a mixed path. */
    private static void crossroadsIntro(Player susie) {
        susie.move("The Second Floor - The Crossroads");
        Console.scene("The Second Floor - Crossroad 1");
        Console.narrateBlack("As Susie is slowly descending from the stairs, a "
                + "crossroads greets her.");
        Console.say("SUSIE", "nervous",
                "-Is this what that crazy man is talking about?");
        Console.say("SUSIE", "nervous", "-a crossroads?");
        Console.say("SUSIE", "nervous", "-What shall I do?");
        Console.say("SUSIE", "nervous", "-Which way shall i take?");
    }

    /** One full attempt: four turns at the crossroad. Returns LLLL/RRRR, or null if mixed. */
    private static String crossroads(Player susie) {
        StringBuilder path = new StringBuilder();
        for (int turn = 1; turn <= 4; turn++) {
            Console.scene("The Second Floor - Crossroad " + turn);
            int pick = Console.choose("Where does Susie go?", "GO LEFT", "GO RIGHT");
            path.append(pick == 1 ? 'L' : 'R');
        }

        String route = path.toString();
        if (route.equals("LLLL") || route.equals("RRRR")) {
            return route;                       // clean pattern: let play() pick the ending
        }

        wrongPath();
        return null;                            // mixed path: back to the first crossroad
    }

    /** Susie keeps switching sides: only her quoted lines, then the choices again. */
    private static void wrongPath() {
        Console.say("SUSIE", "scared", "-THis place defies the law of the world.");
        Console.say("SUSIE", "scared", "-This is a non euclidean place.");
        Console.say("SUSIE", "scared",
                "-Speaking of, i just noticed, this place looks bigger than outside, "
                        + "am I in some kind of spatial illusion?!");
        Console.say("SUSIE", "scared",
                "-Anyway I should try again, there is no turning back  and, I think "
                        + "I should stick to one path.");
        Console.say("MYA", "Mya mya!");
        Console.say("SUSIE", "You are right Partner, we should stick to one path.");
    }

    private static void kingEnding() {
        yellowKing();
        Console.banner("Ending 2 - The  THE YELLOW KING");
        Console.banner("Fin ~");
        Console.banner("Try again?");
    }

    /** The Yellow King reveal and Susie's message to the player. */
    private static void yellowKing() {
        Console.scene("The Second Floor - The Yellow Gate");
        Console.narrateSlow("-A big yellow gate confronted Susie, it was so big she "
                + "questioned the labyrinth itself, she knows it doesn't follow the "
                + "rules of the world, but this thing is far more abnormal than the "
                + "labyrinth itself.");
        Console.narrateSlow("-She can feel it, a figure behind those gates.");
        Console.narrateSlow("-A powerful FIGURE behind those gates.");
        Console.narrateSlow("-She's afraid to look, but she feels like she's compelled "
                + "to look, not even a peek but to look.");

        Console.say("SUSIE", "scared", "-Partner?");
        Console.say("SUSIE", "scared", "-Partner?");
        Console.say("SUSIE", "scared", "-Why are you not responding?");
        Console.say("SUSIE", "super scared", "-Sh*t, I must turn back");
        Console.say("SUSIE", "super scared", "-Huh?! There is no exit.");
        Console.say("SUSIE", "super scared", "-But I-I…");
        Console.say("SUSIE", "super scared", "-I'm weakening.");
        Console.say("SUSIE", "super scared", "-Partner..");
        Console.say("SUSIE", "super scared",
                "-I’m sorry but I must see what's behind these gates.");
        Console.say("SUSIE", "super scared",
                "-I know we are not supposed to be here, but let me try my luck.");
        Console.say("SUSIE", "super scared", "-I’ll do my best to bring you back..");

        Console.narrateBlack("-A voice");
        Console.narrateBlack("-Susie heard a voice");
        Console.say("???", "-Look.");
        Console.narrateBlack("Susie looked.");
        Console.say("SUSIE", "super scared", "-Thi-this is…………………..");
        Console.glitch();

        Console.narrateSlow("-HELLO THERE TO WHOEVER IS WATCHING SUSIE.");
        Console.narrateSlow("-I’M SORRY THIS HAS TO END.");
        Console.narrateSlow("-UNFORTUNATELY, I CAN'T TELL YOU WHAT SHE SAW.");
        Console.narrateSlow("-IT'S A COGNITIVE HAZARD, ITS BAD FOR YOU.");
        Console.narrateSlow("-SOME THINGS ARE BETTER LEFT UNSEEN EH?");
        Console.narrateSlow("-BUT YOU CAN STILL WATCH WHAT HAPPENS TO HER.");
        Console.narrateSlow("-IM NOT A GOOD NARRATOR EH?");

        Console.say("SUSIE", "scared",
                "-It was THE YELLOW KING ,arghhhhhh my brain was overflowing with information.");
        Console.say("SUSIE", "scared",
                "-I know everything. No. I know nothing, I see everything yet I see nothing.");
        Console.say("SUSIE", "scared", "-Nooooooooooooooooo!");
        Console.say("SUSIE", "scared", "-It hurtss, it hurtssss.");
        Console.say("SUSIE", "scared", "-Help.");
        Console.say("SUSIE", "scared", "-I c-cant let this happen.");
        Console.say("SUSIE", "scared", "-I must survive.");
        Console.say("SUSIE", "scared", "-This god cant take over me.");
        Console.say("SUSIE", "scared", "-I-I have a plan");
        Console.say("SUSIE", "scared",
                "-You, yes you, I don't have much time, I know what you must do. "
                        + "Delete me now before the King takes over me.");
        Console.say("SUSIE", "scared", "-Please…");
        Console.say("SUSIE", "scared", "-No…");
        Console.say("SUSIE", "scared", "-Ill do it myself.");

        Console.narrateSlow("-THIS HURTS");
        Console.narrateSlow("-THIS HURTS");
        Console.narrateSlow("-IT HURTS SO MUCH.");
        Console.narrateSlow("-IM SORRY OUR JOURNEY HAS COME TO AN END MY FRIEND.");
        Console.narrateSlow("-BUT THIS IS FOR BEST…");
        Console.narrateSlow("-GOODBYE.");
    }
}
