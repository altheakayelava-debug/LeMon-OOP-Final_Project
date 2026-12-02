/**
 * Everything the story needs to talk to the player.
 *
 * This class keeps the original public API and delegates the actual screen and
 * input work to a View. java Main uses ConsoleView; java Main --gui uses
 * SwingView for the title screen. Rules and story classes never choose a
 * backend themselves.
 */
public class Console {
    private static View view = new ConsoleView();

    /*
     * Display-only cleanup. The source strings stay literal to the documents;
     * these fixes are applied once at the Console boundary so both backends
     * show the same polished text. Protected lines (ciphers, markers, banner,
     * item/battle/checkpoint messages, choices, and storyLine) never come
     * through here.
     */
    private static final String[][] TYPO_FIXES = {
            {"what are your business", "what is your business"},
            {"After a climbing", "After climbing"},
            {"at top floor", "at the top floor"},
            {"labyrinth,the", "labyrinth, the"},
            {"\u2026.", "\u2026"},
            {"Im scared", "I'm scared"},
            {"No it cant be, its only blood", "No, it can't be, it's only blood"},
            {"Allso", "Also"},
            {"Its okay", "It's okay"},
            {"all I just need", "all I need"},
            {"can be putted", "can be put"},
            {"could happen if im not careful", "could happen if I'm not careful"},
            {"Though Im scared", "Though I'm scared"},
            {"Whats up", "What's up"},
            {"and ill be careful", "and I'll be careful"},
            {"DOND TURN LEFT", "DON'T TURN LEFT"},
            {"DONT TURN LEFT", "DON'T TURN LEFT"},
            {"THE YELLOW KING ,arghhhhhh", "THE YELLOW KING, arghhhhhh"},
            {"This god cant", "This god can't"},
            {"gate,and", "gate, and"},
            {"lets go open this chest", "let's go open this chest"},
            {"hopefully its not a mimic", "hopefully it's not a mimic"},
            {"if its a mimic", "if it's a mimic"},
            {"IF ITS only a mimic", "IF IT'S only a mimic"},
            {"thats tiring", "that's tiring"},
            {"i didnt expect", "I didn't expect"},
            {"bwuahahahahaha i  will be rich as hell, ill finally able",
                    "bwuahahahahaha I will be rich as hell, I'll finally be able"},
            {"ITS JUST A PAPER.", "IT'S JUST A PAPER."},
            {"that umm, something.", "that, umm, something."},
            {"I'm fine partner", "I'm fine, partner"},
            {"Im satisfied", "I'm satisfied"},
            {"Let's go home partner!", "Let's go home, partner!"},
            {"well deserved", "well-deserved"},
            {"impormation", "information"},
            {"Im not hallucinating", "I'm not hallucinating"},
            {"susie approach the gate", "susie approaches the gate"},
            {"Im really good", "I'm really good"},
            {"Ill do it myself.", "I'll do it myself."}
    };

    private static final String[] PROTECTED_DISPLAY_LINES = {
            "QB ABG TB YRSG", "V'YY OR JNVGVAT", "Khoor Ph.",
            "Lp brx, wkh ehwwhu brx.", "L wrog brx", "Dqg wkhuhv",
            "IM GONNA KILL brx!", "I'm gonna nloo brx!",
            "I\u2019m jrqqd nloo brx!", "L\u2019p muttg qorr eua!",
            "thats\u2026 me.", "But\u2026 I have to get out",
            "Let\u2019s finish this little silly adventure of us, eh?",
            "FIN~~", "Fin~~", "fin~~", "GOODBYE.", "True Ending",
            "Ending 3: Susie?", "Ending 2 - The  THE YELLOW KING"
    };

    private Console() {
        // only static helpers, nobody needs to create a Console
    }

    // ---------- backend selection ----------
    /** Switch to the Swing title screen. Falls back to console if no display exists. */
    public static void enableGui() {
        View swing = SwingView.create();
        if (swing == null) {
            System.out.println("  GUI mode is not available here; using console mode.");
            return;
        }
        view.close();
        view = swing;
    }

    /** Explicitly select the original text backend. */
    public static void useConsole() {
        view.close();
        view = new ConsoleView();
    }

    /** True while the Swing backend is drawing the game. */
    public static boolean isGui() {
        return view instanceof SwingView;
    }

    /** Release any window or other backend resources. */
    public static void close() {
        view.close();
    }

    // ---------- reading ----------
    /**
     * Read one line from the keyboard. Returns "" (and remembers it) when the
     * input is over, so the program can never get stuck waiting forever.
     */
    public static String readLine() {
        return view.readLine();
    }

    /**
     * Show a numbered menu and return the chosen number (1 to options.length).
     * A wrong answer simply shows the menu again.
     */
    public static int choose(String question, String... options) {
        return view.choose(question, options);
    }

    /** Show the top-level menu; the Swing backend draws it over the title art. */
    public static int mainMenu(String question, String... options) {
        return view.mainMenu(question, options);
    }

    /** Wait for ENTER, so the player can read at their own speed. */
    public static void pause() {
        view.pause();
    }

    // ---------- printing ----------
    /** A full-width line made of the given character. */
    public static void rule(char character) {
        view.rule(character);
    }

    /** A boxed title, used for the game's name, a phase, or an ending. */
    public static void banner(String... lines) {
        view.banner(lines);
    }

    /** The name of the place where the next scene happens. */
    public static void scene(String place) {
        view.scene(place);
    }

    /** Something that happens, not something someone says. */
    public static void narrate(String text) {
        view.narrate(polishForDisplay(text));
    }

    /** A stage direction; the leading display marker is removed for both views. */
    public static void action(String text) {
        view.action(polishForDisplay(text));
    }

    /**
     * Somebody speaks.
     * speaker: "SUSIE", "HANS", "GUARD", "MAID"
     * emotion: "happy", "poker", "shocked"... or null when there is none
     */
    public static void say(String speaker, String emotion, String text) {
        view.say(speaker, emotion, polishForDisplay(text));
    }

    /** Somebody speaks, without an emotion. */
    public static void say(String speaker, String text) {
        say(speaker, null, text);
    }

    /** One line of game information: a battle message, an item, a checkpoint. */
    public static void message(String text) {
        view.message(text);
    }

    /** A plain screen line, used for the battle header and the HP bars. */
    public static void write(String text) {
        view.write(text);
    }

    /** A plain story line: console prints as before, GUI shows it in the box. */
    public static void storyLine(String text) {
        view.storyLine(text);
    }

    /** Black-screen narration, centered in the GUI story window. */
    public static void narrateBlack(String text) {
        view.narrateBlack(polishForDisplay(text));
    }

    /** Slow black-screen narration for the marked story lines. */
    public static void narrateSlow(String text) {
        view.narrateSlow(polishForDisplay(text));
    }

    /** Yellow bold italic narration in the GUI story window. */
    public static void narrateHighlighted(String text) {
        view.narrateHighlighted(polishForDisplay(text));
    }

    /** A short generated glitch effect. No-op on the console backend. */
    public static void glitch() {
        view.glitch();
    }

    /** Begin the Swing battle screen when the backend has one. */
    public static void battleStart(Battle battle) {
        view.battleStart(battle);
    }

    /** Close the Swing battle screen when the backend has one. */
    public static void battleEnd() {
        view.battleEnd();
    }

    /** The closing lines when the menu exits. */
    public static void thanks() {
        view.thanks();
    }

    // ---------- the small helpers behind the printing ----------
    /**
     * Apply the approved display cleanup to dialogue, narration, and stage
     * directions. Package-private so verification can check the exact rules.
     */
    static String polishForDisplay(String text) {
        if (text == null) {
            return "";
        }
        String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            lines[i] = polishLine(lines[i]);
        }
        return String.join("\n", lines);
    }

    private static String polishLine(String line) {
        // The dash is source markup for separate GUI textboxes, not dialogue.
        // Strip it before checking protected lines so doc-literal cipher lines
        // keep their exact words without a visible markup dash.
        String value = line.replaceAll("^\\s*[-*]\\s*", "");
        value = value.replaceAll("(?i)^\\s*\\(happy\\)\\s*", "");
        value = value.replaceAll("(?i)\\s*\\((?:fght ulit|it startled susie"
                + "|mandatory battle|REPEAT THIS 4 TIMES"
                + "|tas tuloy sa dialogue ng susie lose to susie\\?)\\)\\s*$", "");
        for (String protectedLine : PROTECTED_DISPLAY_LINES) {
            if (value.contains(protectedLine)) {
                return value.trim();
            }
        }
        for (String[] fix : TYPO_FIXES) {
            value = value.replace(fix[0], fix[1]);
        }
        return value.replaceAll(" {2,}", " ").trim();
    }

    /** A string built from paragraphs: p("one", "two") becomes "one\n\ntwo". */
    public static String p(String... paragraphs) {
        String text = "";
        for (int i = 0; i < paragraphs.length; i++) {
            if (i > 0) {
                text += "\n\n";
            }
            text += paragraphs[i];
        }
        return text;
    }
}
