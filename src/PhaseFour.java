import java.util.ArrayList;

/**
 * PHASE 4 of LeMon: Labyrinth Explorers Monsters.
 *
 * The last gate, a huge chest, and a mandatory mimic battle. Winning drops an
 * Ancient Scroll; what Susie does with it decides the ending:
 *
 *   Leave it -> True Ending
 *   Bring it -> Ending 3: Susie?
 *
 * Story text follows Downloads\Polished.docx. Author-only notes and flow notes
 * are excluded; a leading dash in the document becomes a separate GUI textbox.
 * The fight uses the existing Battle, Player, LeMon, and item classes; this
 * class only tells the story, like PhaseTwo. Battle stats and checkpoints are
 * unchanged.
 */
public class PhaseFour {

    /** Play the last room from the gate to one of the two endings. */
    public static void play() {
        play(new Player("Susie"));
    }

    /** Play with an existing Susie, so a full run keeps one bag across phases. */
    public static void play(Player susie) {
        titleScreen();
        arrive(susie);
        chest(susie);
        lastChoice(susie);

        Console.pause();
    }

    // ---------- the beginning ----------
    private static void titleScreen() {
        Console.banner(
                "LeMon: Labyrinth Explorers Monsters",
                "",
                "Phase 4 - The Last Room",
                "An ending");
    }

    private static void arrive(Player susie) {
        Console.scene("The Second Floor - The Last Gate");
        Console.narrateBlack("She finally reached a gate,and unlike the first one "
                + "it's not locked, its normal size, she can easily open it.");

        Console.action("*she opens the gate");
        Console.say("SUSIE", "happy", "-T-this is it! AND A HUGE CHEST");
        Console.say("SUSIE", "happy", "-Did we make it to the last room?");
        Console.say("MYA", "-MYA MYA MYAA");
        Console.say("SUSIE", "happy", "-hmm hmmmm!!");
        Console.say("SUSIE", "happy", "-lets go open this chest, hopefully its not a mimic eheh");

        susie.addItem(Items.friendshipCookie());
        Console.message("Susie picks up a Friendship Cookie (Restores 700 HP).");

        boolean freshRun = susie.getParty().isEmpty();
        if (freshRun) {
            susie.addLeMon(LeMon.mya());
            susie.addItem(new HealingItem("Coffee", 20));
            susie.addItem(new HealingItem("Coffee", 20));
        }
        Console.message(freshRun ? "Mya is ready. Susie has two Coffees." : "Mya is ready.");
        Console.message(susie.reachCheckpoint("The Last Room"));
        Console.pause();
    }

    // ---------- the chest ----------
    private static void chest(Player susie) {
        Console.scene("The Last Room - The Chest");
        Console.narrate("The chest stands in the middle of the room, far too grand for a place like this.");

        boolean won = false;
        while (!won) {
            Battle battle = new Battle(susie, LeMon.mimic(),
                    new KeyItem("Ancient Scroll", "A scroll dropped by the mimic", "ancient_scroll"));
            won = runBattle(susie, battle);

            if (won) {
                susie.addItem(Items.mimicsPotion());
                Console.message("The mimic spits out Mimic's Treasure Potion (Restores 1000 HP).");
            } else {
                Console.say("SUSIE", "scared", "-That could happen if its a mimic");
                Console.say("SUSIE", "happy",
                        "hmm, but well anyways, IF ITS only a mimic eheh. IMMA OPEN THIS CHEST");
                Console.message("Susie wakes up at " + susie.getLocation() + ".");
                Console.pause();
            }
        }

        Console.scene("The Last Room - After the Fight");
        afterTheFight();
    }

    private static void afterTheFight() {
        Console.say("SUSIE", "tired", "-huff pufffff, hahhhhhhhhh.");
        Console.say("SUSIE", "tired",
                "-thats tiring, i didnt expect it to be a mimic, but oh well it dropped a scroll");
        Console.say("SUSIE", "tired", "-maybe this scroll is some kind of ancient blueprint");
        Console.say("SUSIE", "tired",
                "-or or or, a map to an even better labyrinth than this creepy pasta");
        Console.say("SUSIE", "tired", "-or maybe a magic scroll that summons riches");
        Console.say("SUSIE", "tired",
                "-bwuahahahahaha i  will be rich as hell, ill finally able to buy that one is to one ratio of my favorite character figurine eheh.");

        Console.action("*susie then opens the scroll.");
        Console.narrate("The finest treasure was never our gold, but the companions who walked beside us. So it is written, so it is sealed.");

        Console.say("SUSIE", "angry", "-HUHHHHHHHHHHHHHHHHHH?!");
        Console.say("SUSIE", "angry", "-FRIENDSSSSSSSSSSSS?!");
        Console.say("SUSIE", "angry", "- I DID THIS ALONE!!!!");
        Console.say("SUSIE", "angry", "-THIS IS AN OUTRAGEOUS");
        Console.say("SUSIE", "angry", "-THE HELL AM I SUPPOSED TO DO WITH THIS?");
        Console.say("SUSIE", "angry", "-TH-THIS IS BARELY WORTH ANYTHING");
        Console.say("SUSIE", "angry", "-ITS JUST A PAPER.");
        Console.say("SUSIE", "angry", "-SIGH, SHOULD I BRING THIS SCROLL OR JUST LEAVE IT HERE?");
    }

    // ---------- the last decision ----------
    private static void lastChoice(Player susie) {
        int pick = Console.choose("What does Susie do with the scroll?", "Leave it", "Bring it");
        if (pick == 1) {
            trueEndingEpilogue();
            Console.banner("True Ending", "FIN~~");
        } else {
            darkEnding(susie);
            Console.banner("Ending 3: Susie?", "Fin~~", "Try again");
        }
    }

    /** The True Ending epilogue: out of the labyrinth, back to Gearson. */
    private static void trueEndingEpilogue() {
        Console.action("*Susie leaves the scroll at the labyrinth and then walks out of the gate");

        Console.say("SUSIE", "shocked", "-wait, I'm already outside?");
        Console.say("SUSIE", "shocked", "-that umm, something.");
        Console.say("SUSIE", "shocked", "-what the hell is this anyway?");
        Console.say("SUSIE", "shocked", "-this is not normal");
        Console.say("SUSIE", "shocked", "-this is not a ‘labyrinth’");
        Console.say("SUSIE", "shocked", "-it feels unreal yet it is real");
        Console.say("SUSIE", "shocked", "-this is like an unfiction story i read the other day.");
        Console.say("SUSIE", "shocked", "-but this? This is real.");

        Console.say("MYA", "-mya?");
        Console.say("SUSIE", "tired", "-I'm fine partner, I already explored that much in a day.");
        Console.say("SUSIE", "tired", "-Im satisfied with all that");
        Console.say("SUSIE", "tired", "-Let's go home partner!");
        Console.say("MYA", "MYA MYA MYA!");

        Console.scene("Gearson Company - Report");
        Console.narrateBlack("-The duo finally leaves the labyrinth, they proceeded to go home and hit  the sack");
        Console.narrateBlack("-Susie finally earned a well deserved rest");
        Console.narrateBlack("-After resting, she goes back to gearson company to report the unnatural occurrences she found inside the labyrinth to hans.");
        Console.narrateBlack("-hans is impressed that susie is able to gather that much information within the month.");
        Console.narrateBlack("-susie then realizes that she's in that labyrinth for a month. Even though she only spent barely 4 hours inside it.");
        Console.narrateHighlighted("-Let’s finish this little silly adventure of us, eh?");
    }

    /** The ending 3 branch: a yellow gate, a false Susie, and the king set free. */
    private static void darkEnding(Player susie) {
        Console.scene("The Last Room - The Yellow Gate");
        Console.action("*Susie hides the scroll in her backpack, and the moment she turns back, the gate turns bright yellow.");
        Console.say("SUSIE", "scared", "-Holy-");
        Console.say("SUSIE", "scared", "-Im not hallucinating, am I?");
        Console.say("SUSIE", "scared", "-The gate turned yellow?");
        Console.say("SUSIE", "scared", "-But… I have to get out, and there is no other gate here");
        Console.say("SUSIE", "scared", "- I have no choice but to use that gate");

        boolean tapped = false;
        while (!tapped) {
            int pick = Console.choose("What does Susie do?",
                    "Touch the yellow gate",
                    "Wait here");
            if (pick == 1) {
                tapped = true;
            } else {
                Console.narrate("The gate keeps glowing. There is nowhere else to go.");
            }
        }

        Console.scene("The Last Room - The Replica");
        Console.narrateBlack("What greets her isn't the second floor nor the outside world, but a replica of the last room she explored, and standing there is herself and her lemon.");

        Console.say("SUSIE?", "-Khoor Ph.");
        Console.say("SUSIE", "scared", "-thats… me.");
        Console.say("SUSIE", "scared", "-Why are there two of me?");
        Console.say("SUSIE", "scared", "-WHY IS THERE A TWO OF ME?!");
        Console.say("SUSIE", "scared", "-WHO ARE YOU?!");
        Console.say("SUSIE?", "-Lp brx, wkh ehwwhu brx.");
        Console.say("SUSIE", "scared", "-You are not me.");
        Console.say("SUSIE", "scared", "-who ARE you?");
        Console.say("SUSIE?", "-L wrog brx, L'p BRX.");
        Console.say("SUSIE?", "-Dqg wkhuhv rqob rqh ri xv. Dqg wkdw'oo eh PH.");
        Console.action("*susie? Suddenly fights susie, this is an unwinnable battle.");

        Battle battle = new Battle(susie, LeMon.susieQuestion(), null);
        runBattle(susie, battle);

        Console.say("SUSIE?", "happy", "-Hm, this feels much better.");
        Console.say("SUSIE", "neutral", "-What did you do?");
        Console.say("SUSIE?", "happy", "-Hm? I just do what needed to be done");
        Console.say("SUSIE?", "happy",
                "-This world only needs one of us, and sadly, I'm the chosen one. I MADE sure I'm the chosen one.");

        Console.narrateBlack("-Susie’s consciousness is slowly fading, and she's herself walking to a gate that just appeared");
        Console.narrateBlack("-She looks beside her partner's dead body, she didn't know someone could kill him.");
        Console.narrateBlack("-And as the fake susie approach the gate");
        Console.narrateBlack("-Susie suddenly shouts with all her strength");
        Console.say("SUSIE", "angry", "-IM GONNA KILL YOU!");
        Console.say("SUSIE", "angry", "-IM GONNA KILL brx!");
        Console.say("SUSIE", "angry", "-I'm gonna nloo brx!");
        Console.say("SUSIE", "angry", "-I’m jrqqd nloo brx!");
        Console.say("SUSIE", "angry", "-L’p muttg qorr eua!");

        Console.narrateBlack("-This wasn't the ending the maker of the labyrinth hoped. It hoped to at least make Susie the vessel of its mind, but it didn't go according to plan, it had to improvise and this is the end. It killed Susie.");
        Console.narrateBlack("-The king is free.");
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

    /** The drawn bag always shows the eight catalog rows; Coffee stays console-only. */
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
