/**
 * PHASE 1 of LeMon: Labyrinth Explorers Monsters.
 *
 * This phase is dialogue only: no movement, no battles, no LeMon yet.
 * Susie is invited by Hans, the CEO of Gearson, to explore a newly
 * discovered labyrinth. At the end the player makes ONE choice:
 *
 *   1. Who wouldn't  -> Hans gives her the coordinates (Phase 2 hook)
 *   2. Hell nah      -> ENDING 1, the secret ending
 *
 * Story text follows Downloads\Polished.docx. Author-only notes and formatting
 * notes are not shown. A leading dash in the document becomes a separate GUI
 * textbox; the console backend keeps same-speaker lines grouped.
 */

public class PhaseOne {

    /**
     * Play the whole phase from the title screen to its ending.
     * Returns true when Susie accepts the invitation, so Phase 2 can follow.
     */
    public static boolean play() {
        return play(new Player("Susie"));
    }

    /**
     * Play the phase with a Susie that already exists, so a full run can keep
     * the same bag from Phase 1 into Phase 2.
     */
    public static boolean play(Player susie) {
        titleScreen();
        prologue(susie);
        frontGate(susie);
        theStairs(susie);
        topFloor(susie);
        hansOffice(susie);
        boolean accepted = lastQuestion(susie);

        Console.pause();
        return accepted;
    }

    // ---------- the beginning ----------
    private static void titleScreen() {
        Console.banner("LEMon: Labyrinth Explorers Monsters", "Phase 1:");
        Console.pause();
    }

    private static void prologue(Player susie) {
        susie.move("Gearson - The City");
        Console.scene(susie.getLocation());
        Console.narrateBlack("Susie was invited by a renowned company to explore a "
                + "newly discovered labyrinth. She then proceeds to go into the "
                + "company as she is interested in exploring the said labyrinth.");
    }

    // ---------- the guard ----------
    private static void frontGate(Player susie) {
        susie.move("Gearson Company - Front Gate");
        Console.scene(susie.getLocation());
        Console.say("GUARD",
                "HALT! Who are you? And what are your business in Gearson?");
        Console.say("SUSIE", "Happy",
                "-Oh, Hello there, I was invited here by the CEO.");
        Console.say("SUSIE", "Happy",
                "-Here is the letter I received from him.");
        Console.narrateBlack("Susie then proceeds to hand over the letter to the guard.");
        Console.say("GUARD", "-Hmm, it has the official seal of the company.");
        Console.say("GUARD", "-Okay you may go.");
        Console.say("SUSIE", "Happy", "Thankie.");
    }

    // ---------- the stairs ----------
    private static void theStairs(Player susie) {
        susie.move("Gearson Company - The Stairs");
        Console.scene(susie.getLocation());
        Console.narrateBlack("Susie then proceeds to enter the building, as she is "
                + "walking up the stairs she suddenly has a thought about the CEO.");
        Console.say("SUSIE", "Poker",
                "For some reason, every CEO I know in the world has their office "
                        + "at the very top of the building. Maybe because they are at "
                        + "the top of the food chain or maybe it's because they LOVE "
                        + "to look down on people, either way I don't really care as "
                        + "all people are equal in death.");
        Console.say("SUSIE", "Neutral",
                "-Thinking about this, this is supposed to be a renowned company right?");
        Console.say("SUSIE", "Neutral", "-Where are the employees?");
        Console.say("SUSIE", "Neutral", "-Why is this place so lonely or something?");
        Console.say("SUSIE", "Neutral", "-Is this a graveyard?");
        Console.narrateBlack("After climbing the stairs for a while, she's finally "
                + "at the top floor of the building where a fancy big door greeted her.");
    }

    // ---------- the huge door ----------
    private static void topFloor(Player susie) {
        susie.move("Gearson Company - Top Floor");
        Console.scene(susie.getLocation());
        Console.say("SUSIE", "Shocked", "W O A H, this door is huge!");
        Console.action("*A maid suddenly open the door up startling the already "
                + "panicked Susie");
        Console.say("MAID",
                "Hello there Madam Susie, Hans is expecting you. Please enter the room.");
        Console.say("SUSIE", "Flustered", "O-okay");
        Console.action("*Susie then entered the room");
    }

    // ---------- the CEO ----------
    private static void hansOffice(Player susie) {
        susie.move("Gearson Company - Hans's Office");
        Console.scene(susie.getLocation());
        Console.say("SUSIE", "happy",
                "Good day Mister Hans! My name is Susie, the explorer you invited.");
        Console.action("*Nods");
        Console.say("SUSIE", "Angry",
                "JUST A NOD? SERIOUSLY? WHY SOME CEOs ARE LIKE THIS?");
        Console.say("SUSIE", "Neutral", "-I-if I may ask? When was the labyrinth discovered?");
        Console.say("HANS", "neutral",
                "It was only discovered last month by a bunch of explorers like you.");
        Console.say("SUSIE", "neutral",
                "I-I see, well why did you invite me if a bunch of explorers is "
                        + "already ahead of me?");
        Console.say("HANS", "neutral", "-As you can see, all of them died.");
        Console.say("HANS", "neutral",
                "-After they report the appearance of the labyrinth in the Council, "
                        + "they immediately rush to explore the labyrinth because "
                        + "obviously, they want to take the riches of the labyrinth.");
        Console.say("HANS", "neutral",
                "-But, after the council sent a few cartographers to map out the "
                        + "labyrinth, they discovered some of the bodies of the "
                        + "explorers who reported to the council.");
        Console.say("HANS", "neutral",
                "-But still, the labyrinth may hold riches and wonders, and that's "
                        + "why I invited you.");
        Console.say("HANS", "neutral",
                "-I wanna explore this labyrinth, but I'm not an explorer. I'm just "
                        + "a humble CEO of a tech company.");
        Console.say("SUSIE", "Shocked", "-Information overload…. Ahhhh my head is overheating");
        Console.say("SUSIE", "Shocked", "-I see, well that sounds dangerous and exciting eh?");
        Console.say("SUSIE", "Shocked", "-What about the bodies?");
        Console.say("SUSIE", "Shocked", "-Did they recover some of it?");
        Console.say("HANS", "Neutral",
                "-No, they just buried some of it. As for the other bodies, we can't "
                        + "disclose information to the public.");
        Console.say("HANS", "neutral",
                "-So Susie, knowing all that, let me ask you again, do you really wanna "
                        + "explore this labyrinth after learning that people died in "
                        + "there, hm?");
    }

    // ---------- the choice ----------
    /** The choice. Returns true when she accepts, false for the secret ending. */
    private static boolean lastQuestion(Player susie) {
        int pick = Console.choose("", "Who wouldn't", "Hell nah");

        if (pick == 1) {
            susie.addItem(Items.gearsonBandage());
            Console.message("The maid hands Susie a Gearson Bandage (Restores 50 HP).");
            Console.say("HANS", "neutral",
                    "-Great, here are the coordinates of the labyrinth. "
                            + "The transportations I hired for you is ready, you can go anytime.");
            Console.say("HANS", "neutral", "-I wish you a great exploring.");
            Console.banner("PHASE 1 COMPLETE");
            return true;
        }

        Console.say("HANS", "disappointed",
                "-I see, well that is such a shame. I never thought that you would "
                        + "pass on my invitation.");
        Console.say("HANS", "disappointed", "-Well…. Thank you for showing up.");
        Console.say("SUSIE", "Neutral", "-Thank you too.");
        Console.say("SUSIE", "Neutral", "-I feel like that labyrinth isn't for me.");
        Console.say("SUSIE", "Neutral", "-My life is at stake after all.");
        Console.say("HANS", "disappointed",
                "-Well, Thank you again Susie, the maid will guide you to the exit.");
        Console.say("SUSIE", "Happy", "-Owkiee.");
        Console.narrateBlack("A minute passed while Susie was walking down the stairs. "
                + "The maid asked her a question.");
        Console.say("MAID", "-Madam Susie, are you really about your decision?");
        Console.say("SUSIE", "neutral", "-Yes.");
        Console.narrateBlack("Susie then makes her way to the exit with the guide of "
                + "the maid. After she make it a little bit far from the front of the "
                + "company, she suddenly feels an eerie feeling.");
        Console.say("SUSIE", "Scared",
                "-I swear to everything I love, I feel suspicious in that labyrinth. "
                        + "I'm scared if  I go..");
        Console.say("SUSIE", "Scared", "-I-I will…");
        Console.say("SUSIE", "Scared", "-Die….");
        Console.say("SUSIE", "Scared", "-Maybe it's a girl's instinct, eh?");
        Console.say("SUSIE", "Scared",
                "-For some reason, maybe it's a divine or maybe a 3d dimensional "
                        + "being intervention that saves susie from a danger.");
        Console.say("SUSIE", "Scared",
                "-A new SAFE labyrinth appeared and she got invited again as one of "
                        + "the vanguard that will explore it.");
        Console.say("SUSIE", "Scared",
                "-She then proceeds to explore the new labyrinth and there she meets "
                        + "the love of her life, a fellow explorer and a cartographer.");
        Console.say("SUSIE", "Scared",
                "-She then has 2 sons and 1 daughter and dies happily with her "
                        + "husband, children, and grandchildren beside her death bed.");
        Console.banner("A not so nice adventure eh?");
        Console.banner("Fin ~");
        Console.banner("SECRET ENDING 1");
        Console.banner("Ending 1 - Decline Hans Offer");
        Console.banner("Try Again?");
        return false;
    }
}
