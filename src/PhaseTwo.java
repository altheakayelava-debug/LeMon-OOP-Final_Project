import java.util.ArrayList;

/**
 * PHASE 2 of LeMon: Labyrinth Explorers Monsters.
 *
 * The first floor of the labyrinth, from Downloads\Polished.docx. Susie enters
 * with her partner LeMon, Mya, survives a tutorial battle, finds a stone gate
 * that needs a crown-shaped key, goes down the left path, defeats the floor
 * guardian, takes its crown, opens the gate, and meets the crazy man below.
 *
 * Source lines are doc-literal. A leading dash in the document becomes a
 * separate GUI textbox; the console backend keeps same-speaker lines grouped.
 * Author-only notes and flow notes are not shown. The three-room, Coffee/search,
 * and talk/walk-past scaffolding is deliberately kept.
 *
 * Every rule (damage, items, checkpoints, type chart) comes from the classes
 * that were already in the project. This class only tells the story and asks
 * the player what to do.
 */
public class PhaseTwo {

    /** Play the first floor from the entrance to the Phase 3 hook. */
    public static void play() {
        play(new Player("Susie"));
    }

    /** Play with an existing Susie, so a full run keeps one bag across phases. */
    public static void play(Player susie) {
        titleScreen();
        outside(susie);
        firstCorridor(susie);
        theGate(susie);
        leftPath(susie);
        ghoul(susie);
        guardian(susie);
        crownGate(susie);
        crazyMan(susie);
        ending();

        Console.pause();
    }

    // ---------- the beginning ----------
    private static void titleScreen() {
        Console.banner(
                "LeMon: Labyrinth Explorers Monsters",
                "",
                "Phase 2 - The First Floor",
                "A console adventure");
    }

    private static void outside(Player susie) {
        Console.scene("Outside the Labyrinth");

        susie.addLeMon(LeMon.mya());
        susie.move("Outside the Labyrinth");
        Console.message("Mya joined the party! (LIGHT, 1000 HP)");
        susie.addItem(Items.lemonCandy());
        Console.message("Susie checks her bag: one Lemon Candy (Restores 120 HP).");

        Console.narrateBlack("Susie was standing outside the labyrinth, admiring its "
                + "beauty, it wasn't tall, but it was huge. She's talking to her "
                + "partner, a LEMon.");
        Console.say("SUSIE", "happy", "-So that's how I got myself in this trouble, partner.");
        Console.say("MYA", "-Mya");
        Console.say("SUSIE", "happy", "-This labyrinth is HUGE, like REALLY HUGE");
        Console.say("SUSIE", "happy",
                "-Im scared though, people died here, and I'm here alone with my LEMon");
        Console.say("MYA", "-MYAAAA!");
        Console.say("SUSIE", "happy",
                "-You are right partner, I have you so I don't need to be scared of these labyrinths.");
        Console.say("SUSIE", "happy", "-I know I could always count on you!");
        Console.say("MYA", "-MYA MYA MYAAAA!!");
        Console.say("SUSIE", "Scared", "-O K A Y !");
        Console.say("SUSIE", "Scared", "-Let's go partner, let's explore this labyrinth!");

        Console.action("*Susie then proceeds to enter the labyrinth, while "
                + "walking a monster suddenly appears and attacks susie");

        Console.message(susie.reachCheckpoint("Labyrinth Entrance"));
        Console.pause();
    }

    // ---------- the tutorial battle ----------
    private static void firstCorridor(Player susie) {
        Console.scene("Labyrinth Entrance - First Corridor");

        Console.narrate(Console.p(
                "This is a LeMon battle. Choose Fight to attack, or Bag to use an item.",
                "Types matter: LIGHT beats DARK and UNDEAD, DARK beats LIGHT, "
                        + "and ROCK resists everything."));
        Console.message("Susie checks her pack. There is one Coffee inside.");
        susie.addItem(new HealingItem("Coffee", 20));

        boolean won = false;
        while (!won) {
            Battle battle = new Battle(susie, LeMon.bat(), Items.lemonTea());
            won = runBattle(susie, battle);

            if (!won) {
                Console.message("Susie wakes up at " + susie.getLocation() + ". Mya is okay.");
                Console.pause();
            }
        }

        Console.say("SUSIE", "happy", "-seems like we still have it eh partner?");
        Console.say("MYA", "-MYA MYA!");
        Console.pause();
    }

    // ---------- the gate ----------
    private static void theGate(Player susie) {
        Console.scene("The Labyrinth - The Fork");
        Console.narrateBlack("As she goes deeper into the labyrinth, she notices a locked "
                + "door and blood trail that goes deeper into it, she also notices "
                + "a left path that she can take.");

        Console.say("SUSIE", "scared", "-A gate huh, and a BLOOD TRAIL?!");
        Console.say("SUSIE", "scared", "-So this is where those explorers died?");
        Console.say("SUSIE", "scared",
                "-No it cant be, its only blood, they must be deeper or at least some "
                        + "of them are deeper, are they alive?");
        Console.say("SUSIE", "scared",
                "-No that can't be possible the monster could have dragged them deeper, "
                        + "and how did those monsters open this gate anyway?");
        Console.say("SUSIE", "scared", "-Allso, where are the bodies Hans mentioned?");
        Console.say("SUSIE", "scared",
                "-Did they become a monster here inside the labyrinth? No. the "
                        + "cartographers sees them, they must have already buried them outside");

        Console.action("*a rustle and it startled Susie");
        Console.say("SUSIE", "Scared", "-AHHHHH!");
        Console.say("SUSIE", "Scared", "-Whew, it's just my partner.");
        Console.say("MYA", "-Myaa");
        Console.say("SUSIE", "happy", "-Its okay partner, I should stop overthinking, let's examine this gate.");

        Console.action("*Susie then examined the gate.");
        Console.narrate("The gate is made of stones, susie then sees not a keyhole "
                + "but a peculiar space that resembles a crown.");
        Console.say("SUSIE", "happy",
                "-I see, all I just need to do is find a crown looking thing and put "
                        + "it here? That's simple enough, I think.");
        Console.say("SUSIE", "happy", "-Maybe I should keep going deeper in this floor,");

        boolean leaving = false;
        while (!leaving) {
            int pick = Console.choose("What does Susie do?",
                    "Head down the left path",
                    "Try to force the gate open");

            if (pick == 1) {
                leaving = true;
            } else {
                Console.action("Susie pushes against the gate. It does not move.");
                Console.say("SUSIE", "poker", "Yeah. I need that crown thing.");
            }
        }

        Console.pause();
    }

    // ---------- the left path: three rooms ----------
    private static void leftPath(Player susie) {
        Console.scene("The Left Path - Bloodied Hall");
        Console.narrate("The blood trail runs along the floor here, thin and old. "
                + "Whatever made it did not stop walking.");
        susie.addItem(Items.caveMushroom());
        Console.message("Susie picks up a Cave Mushroom (Restores 120 HP).");
        int pick = Console.choose("What does Susie do?",
                "Search the room",
                "Keep moving");
        if (pick == 1) {
            Console.action("Susie checks behind a fallen stone.");
            susie.addItem(new HealingItem("Coffee", 20));
            Console.message("Susie found a Coffee (Restores 20 HP).");
        }

        Console.scene("The Left Path - Echoing Passage");
        Console.narrate("Every step comes back twice. The walls are covered in scratches, "
                + "like something counted the days down here.");
        pick = Console.choose("What does Susie do?",
                "Search the room",
                "Keep moving");
        if (pick == 1) {
            Console.narrate("Susie finds only dust and old claw marks. Nothing useful.");
        }

        Console.scene("The Left Path - Worm Nest");
        Console.narrate("A damp shape shifts under the fallen rocks. Something small "
                + "and hungry is coiled there, waiting for anyone who searches.");
        pick = Console.choose("What does Susie do?",
                "Search the room",
                "Keep moving");
        if (pick == 1) {
            wormEncounter(susie);
        }

        Console.scene("The Left Path - Guardian's Antechamber");
        Console.narrate(Console.p(
                "The passage ends at a round stone door carved with a crown.",
                "Something heavy breathes on the other side."));
        Console.message(susie.reachCheckpoint("Guardian's Antechamber"));
        Console.say("SUSIE", "scared", "Okay. Crown first, then gate. I can do this.");
        Console.pause();
    }

    /** Optional encounter: searching the worm nest wakes a Worm. */
    private static void wormEncounter(Player susie) {
        Console.action("Susie lifts a fallen stone. A Worm lashes out!");
        boolean won = false;
        while (!won) {
            Battle battle = new Battle(susie, LeMon.worm(),
                    new HealingItem("Coffee", 20));
            won = runBattle(susie, battle);
            if (!won) {
                Console.message("Susie wakes up at " + susie.getLocation() + ". Mya is okay.");
                Console.pause();
            }
        }
        Console.say("SUSIE", "happy", "-That was disgusting, but we won.");
        Console.pause();
    }

    /** Mandatory encounter: a Ghoul blocks the way to the guardian. */
    private static void ghoul(Player susie) {
        Console.scene("The Left Path - Ghoul Tunnel");
        Console.narrate("The tunnel narrows. An undead Ghoul drags itself into the "
                + "passage, blocking the way to the boss room.");
        Console.say("SUSIE", "scared", "-Okay... one more. I can do this.");

        boolean won = false;
        while (!won) {
            Battle battle = new Battle(susie, LeMon.ghoul(), Items.ghoulsHerb());
            won = runBattle(susie, battle);
            if (!won) {
                Console.message("Susie wakes up at " + susie.getLocation() + ". Mya is okay.");
                Console.pause();
            }
        }
        Console.say("SUSIE", "tired", "-Ugh. That one smelled like a dead explorer.");
        Console.pause();
    }

    // ---------- the guardian ----------
    private static void guardian(Player susie) {
        Console.narrate("Susie then arrives at the boss room");
        boolean won = false;

        while (!won) {
            Console.scene("The Guardian's Chamber");
            Console.narrate(Console.p(
                    "The chamber opens into a perfect circle. In the center stands a massive "
                            + "stone guardian. A crown is embedded in its chest.",
                    "Above it, a long stalactite hangs from the ceiling."));

            boolean resolved = false;
            while (!resolved) {
                int pick = Console.choose("What does Susie do?",
                        "Study the guardian",
                        "Walk up and fight it",
                        "Throw a stone at the stalactite");

                if (pick == 1) {
                    Console.narrate("The guardian is built like a wall. Its arms are longer "
                            + "than Susie is tall. The crown sits in a crack in its chest.");
                    Console.say("SUSIE", "scared", "-Is that the guardian of this floor?");
                    Console.say("SUSIE", "scared",
                            "-Looks like it, it also has the crown thingie that can be putted in the gate");
                    Console.say("SUSIE", "scared", "-I must defeat it, but it looks strong.");
                } else if (pick == 2) {
                    Console.say("SUSIE", "scared",
                            "The guardian looks strong, I can't take it head on, but maybe, "
                                    + "that stalactite may injure the guardian");
                } else {
                    Console.action("*susie then sees a stalactite perfectly above of the guardian");
                    Console.say("SUSIE", "scared",
                            "-Maybe JUST maybe, that stalactite may do some damage to the guardian");
                    Console.action("Susie picks up a loose stone and throws it at the ceiling.");
                    Console.narrate("The stalactite cracks, groans, and falls. The guardian "
                            + "takes the hit, and the whole chamber shakes.");

                    LeMon guardian = LeMon.guardian();

                    Battle battle = new Battle(susie, guardian,
                            new KeyItem("Crown", "Fits the crown-shaped slot in the stone gate", "crown"));
                    won = runBattle(susie, battle);
                    resolved = true;

                    if (won) {
                        susie.addItem(Items.guardiansCrumb());
                        Console.message("The guardian crumbles. Susie picks up Guardian's Crumb "
                                + "(Restores 500 HP).");
                    } else {
                        Console.say("SUSIE", "nervous",
                                "I'm really good at simulating fights in my head, and that "
                                        + "could happen if im not careful");
                        Console.message("Susie wakes up at " + susie.getLocation() + ".");
                        Console.narrate("The guardian waits in the dark, exactly where it was.");
                        Console.pause();
                    }
                }
            }
        }

        Console.say("SUSIE", "tired", "-Huff puff, haahhhhhh!");
        Console.say("SUSIE", "tired", "-Tough fight partner!");
        Console.say("MYA", "-MYA MYA MYA!");
        Console.narrateBlack("Susie then proceeds to pick up the crown thing");
        Console.pause();
    }

    // ---------- back to the gate ----------
    private static void crownGate(Player susie) {
        Console.scene("The Labyrinth - The Fork");
        Console.say("SUSIE", "poker", "-I shall go back to the gate");
        Console.action("*Back at the gate");
        Console.narrate("Susie returns to the stone gate. The crown fits the slot perfectly.");

        Console.say("SUSIE", "happy", "-I can finally go down in this thing");
        Console.say("SUSIE", "happy", "-Though Im scared, there is blood, and that guardian is scary too");
        Console.say("SUSIE", "happy", "-What more abomination will I discover in this labyrinth?");

        Console.action("Susie places the crown in the slot. The gate grinds open, and a "
                + "stairway sinks into the dark.");
        Console.pause();
    }

    // ---------- the crazy man ----------
    private static void crazyMan(Player susie) {
        Console.scene("Below the Gate - The Stairwell");
        Console.narrate("At the bottom of the stairs, a man sits against the wall. "
                + "He is laughing to himself.");

        boolean talked = false;
        boolean grabbed = false;
        while (!talked) {
            int pick = Console.choose("What does Susie do?",
                    "Talk to the man",
                    "Walk past him");

            if (pick == 1) {
                talked = true;
            } else if (!grabbed) {
                grabbed = true;
                Console.action("Susie tries to walk past. The man grabs her sleeve.");
                Console.say("CRAZY MAN", "LISTEN TO ME, GIRL!");
            } else {
                Console.action("The man does not let go. He is stronger than he looks.");
            }
        }

        Console.say("CRAZY MAN", "-AT THE CROSSROAD, DONT TURN LEFT!");
        Console.say("CRAZY MAN", "-AT THE CROSSROAD, DOND TURN LEFT!");
        Console.say("CRAZY MAN", "-LISTEN TO ME GIRL, DO NOT TURN LEFT AT THE CROSS ROAD!");
        Console.say("CRAZY MAN",
                "-NO MATTER WHAT YOU DO, DONT TURN LEFT, IF YOU DO, YOU STILL HAVE A CHANCE TO GO RIGHT!");
        Console.say("CRAZY MAN",
                "-DO NOT TURN LEFT AT EVERY CROSSROAD! THI-THIS LABYRINTH IS FAKE, ITS- ALL OF THIS IS AN ILLUSION OF THE KING!");
        Console.say("CRAZY MAN", "-QB ABG TB YRSG");
        Console.say("CRAZY MAN", "-V'YY OR JNVGVAT SBE LBH ORUVAQ GUR TNGRF.");
        Console.say("CRAZY MAN", "-KEH HEH HEH HEH HEH HEH HEH HAHAHAHAH");
        Console.narrateBlack("After this, the man disappeared and went to the right path.");

        Console.say("SUSIE", "scared", "-Whats up with this man? He's crazy.");
        Console.say("SUSIE", "scared", "-I should probably go down now, and ill be careful");
        Console.narrate("Susie takes one last look at the laughing man, then walks deeper "
                + "into the dark.");
    }

    private static void ending() {
        Console.banner(
                "PHASE 2 COMPLETE",
                "\"The First Floor\"",
                "",
                "Next up: Phase 3 - The Crossroads",
                "(menu option 6, or play all four with option 8)");
    }

    // ---------- the battle screen ----------
    /** Play one battle to the end. Returns true when Susie wins. */
    private static boolean runBattle(Player susie, Battle battle) {
        Console.battleStart(battle);
        try {
            printAll(battle.startBattle());

            while (!battle.isOver()) {
                if (battle.needsSwitch()) {
                    Console.message("Susie must choose another LeMon!");
                    int pick = choosePartyMember(susie, "Who steps up?");
                    if (pick < 0) {
                        break;
                    }
                    printAll(battle.switchLeMon(pick));
                    continue;
                }

                showBattle(battle);
                int choice = Console.choose("What will Susie do?", "Fight", "Bag");

                ArrayList<String> log = null;
                if (choice == 1) {
                    int move = chooseMove(battle.getPlayerLeMon());
                    if (move >= 0) {
                        log = battle.useMove(move);
                    }
                } else {
                    log = useBagInBattle(susie, battle);
                }

                if (log != null) {
                    printAll(log);
                }
            }

            return battle.getState() == Battle.State.WON;
        } finally {
            Console.battleEnd();
        }
    }

    private static void showBattle(Battle battle) {
        LeMon mine = battle.getPlayerLeMon();
        LeMon wild = battle.getOpponentLeMon();
        Console.rule('-');
        Console.write("BATTLE - turn " + battle.getTurn());
        Console.write("YOU   " + mine.getName() + " (" + mine.getType() + ")  " + hpBar(mine));
        Console.write("WILD  " + wild.getName() + " (" + wild.getType() + ")  " + hpBar(wild));
        Console.rule('-');
    }

    private static int chooseMove(LeMon lemon) {
        ArrayList<Move> moves = lemon.getMoves();
        if (moves.isEmpty()) {
            Console.message(lemon.getName() + " has no moves!");
            return -1;
        }

        ArrayList<String> labels = new ArrayList<>();
        for (Move move : moves) {
            if (move instanceof HealMove) {
                labels.add(move.getName() + " (" + move.getType() + ", heals " + move.getPower() + ")");
            } else {
                labels.add(move.getName() + " (" + move.getType() + ", power " + move.getPower() + ")");
            }
        }
        labels.add("Back to Fight / Bag");

        int pick = Console.choose("Which move?", labels.toArray(new String[0]));
        if (pick == labels.size()) {
            return -1;                       // changed their mind: no turn is used
        }
        return pick - 1;
    }

    private static ArrayList<String> useBagInBattle(Player susie, Battle battle) {
        if (Console.isGui()) {
            return useBagInBattleGui(susie, battle);
        }
        ArrayList<Item> bag = susie.getBag();
        if (bag.isEmpty()) {
            Console.message("The bag is empty.");
            return null;
        }

        ArrayList<String> labels = new ArrayList<>();
        for (Item item : bag) {
            labels.add(item.getName() + " - " + item.getDescription());
        }
        labels.add("Back to Fight / Bag");

        int pick = Console.choose("Use which item?", labels.toArray(new String[0]));
        if (pick == labels.size()) {
            return null;                     // changed their mind: no turn is used
        }
        return battle.useItem(pick - 1);
    }

    /**
     * The drawn bag always shows the eight catalog rows, dimming the ones Susie
     * does not own. Coffee stays console-only, so it is not a row here.
     */
    private static ArrayList<String> useBagInBattleGui(Player susie, Battle battle) {
        while (true) {
            ArrayList<String> labels = new ArrayList<>();
            for (String name : Items.NAMES) {
                labels.add(name);
            }
            labels.add("Back to Fight / Bag");

            int pick = Console.choose("Use which item?", labels.toArray(new String[0]));
            if (pick < 1 || pick > Items.NAMES.length) {
                return null;                 // changed their mind: no turn is used
            }

            String name = Items.NAMES[pick - 1];
            int bagIndex = Items.bagIndex(susie, name);
            if (bagIndex < 0) {
                Console.choose(Items.MISSING, "OK");
                continue;
            }
            return battle.useItem(bagIndex);
        }
    }

    private static int choosePartyMember(Player susie, String question) {
        ArrayList<LeMon> party = susie.getParty();
        ArrayList<String> labels = new ArrayList<>();
        ArrayList<Integer> slots = new ArrayList<>();

        for (int i = 0; i < party.size(); i++) {
            LeMon lemon = party.get(i);
            if (lemon.isFainted()) {
                continue;
            }
            labels.add(lemon.getName() + " (" + lemon.getType() + ")  " + hpBar(lemon));
            slots.add(i);
        }

        if (labels.isEmpty()) {
            return -1;
        }
        int pick = Console.choose(question, labels.toArray(new String[0])) - 1;
        return slots.get(pick);
    }

    // ---------- small helpers ----------
    private static void printAll(ArrayList<String> log) {
        for (String line : log) {
            Console.message(line);
        }
    }

    private static String hpBar(LeMon lemon) {
        int width = 10;
        int filled = 0;
        if (lemon.getMaxHp() > 0) {
            filled = (int) Math.round(width * (double) lemon.getHp() / lemon.getMaxHp());
        }
        String bar = "";
        for (int i = 0; i < width; i++) {
            bar += (i < filled) ? "#" : ".";
        }
        return "[" + bar + "] " + lemon.getHp() + "/" + lemon.getMaxHp();
    }
}
